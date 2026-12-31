package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.agoraenergie.modele.membre.MembreCommunaute;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests des trois stratégies de tarification du marché. */
class StrategieTarificationTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime DATE = LocalDateTime.of(2027, 1, 1, 12, 0);

    private final Offre vente = offre(TypeOffre.VENTE, 0.10);
    private final Offre achat = offre(TypeOffre.ACHAT, 0.20);

    private static Offre offre(TypeOffre type, double prix) {
        return new Offre(new MembreCommunaute() { }, type, 10, prix, DATE);
    }

    // --- Prix fixe communautaire ---

    @Test
    void lePrixFixeIgnoreLesOffresEtLeMarche() {
        PrixFixeCommunautaire strategie = new PrixFixeCommunautaire(0.15);

        assertEquals(0.15, strategie.calculerPrix(vente, achat, 0.2), DELTA);
        assertEquals(0.15, strategie.calculerPrix(vente, achat, 5), DELTA);
        assertEquals(0.15, strategie.getPrixKWh(), DELTA);
    }

    @Test
    void lePrixFixeRefuseUnPrixInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new PrixFixeCommunautaire(-0.01));
        assertThrows(IllegalArgumentException.class, () -> new PrixFixeCommunautaire(Double.NaN));
    }

    // --- Enchère ---

    @Test
    void lEnchereDonneLeMilieuDesDeuxPrix() {
        assertEquals(0.15, new Enchere().calculerPrix(vente, achat, 1), DELTA);
    }

    @Test
    void lEnchereAvecPrixIdentiquesDonneCePrix() {
        Offre memePrix = offre(TypeOffre.ACHAT, 0.10);

        assertEquals(0.10, new Enchere().calculerPrix(vente, memePrix, 1), DELTA);
    }

    @Test
    void lEnchereNeDependPasDuRatio() {
        Enchere strategie = new Enchere();

        assertEquals(strategie.calculerPrix(vente, achat, 0.1),
                strategie.calculerPrix(vente, achat, 10), DELTA);
    }

    // --- Tarification dynamique ---

    @Test
    void lePrixDynamiqueVautLePrixDeBaseALEquilibre() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        assertEquals(0.15, strategie.calculerPrix(vente, achat, 1), DELTA);
    }

    @Test
    void lePrixDynamiqueMonteQuandLaDemandeDepasseLOffre() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        // offre 25, demande 75 : ratio 1/3, déséquilibre 0,5 ; prix = 0,15 * 1,25
        assertEquals(0.1875, strategie.calculerPrix(vente, achat, 25.0 / 75.0), DELTA);
    }

    @Test
    void lePrixDynamiqueBaisseQuandLOffreDepasseLaDemande() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        // offre 75, demande 25 : ratio 3, déséquilibre -0,5 ; prix = 0,15 * 0,75
        assertEquals(0.1125, strategie.calculerPrix(vente, achat, 3), DELTA);
    }

    @Test
    void lePrixDynamiqueEstBorneParLePlafondEtLePlancher() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.10, 0.20, 2.0);

        assertEquals(0.20, strategie.calculerPrix(vente, achat, 0), DELTA);
        assertEquals(0.10, strategie.calculerPrix(vente, achat, 100), DELTA);
    }

    @Test
    void lePrixDynamiqueGereUneDemandeNulle() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        // offre sans demande : ratio infini, déséquilibre -1 ; prix = 0,15 * 0,5
        assertEquals(0.075, strategie.calculerPrix(vente, achat, Double.POSITIVE_INFINITY), DELTA);
        // marché vide : 0 / 0, on garde le prix de base
        assertEquals(0.15, strategie.calculerPrix(vente, achat, Double.NaN), DELTA);
    }

    @Test
    void lePrixDynamiqueRefuseUnRatioNegatif() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        assertThrows(IllegalArgumentException.class,
                () -> strategie.calculerPrix(vente, achat, -1));
    }

    @Test
    void laTarificationDynamiqueExposeSesParametres() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        assertEquals(0.15, strategie.getPrixBase(), DELTA);
        assertEquals(0.05, strategie.getPrixPlancher(), DELTA);
        assertEquals(0.30, strategie.getPrixPlafond(), DELTA);
        assertEquals(0.5, strategie.getSensibilite(), DELTA);
    }

    @Test
    void laTarificationDynamiqueRefuseDesParametresIncoherents() {
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.15, 0.20, 0.30, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.35, 0.05, 0.30, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.15, -0.05, 0.30, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.15, 0.05, 0.30, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.15, 0.05, Double.POSITIVE_INFINITY, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(Double.NaN, 0.05, 0.30, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> new TarificationDynamique(0.15, 0.05, 0.30, Double.NaN));
    }

    // --- Avec le marché ---

    @Test
    void leMarcheUtiliseLaStrategieQuOnLuiDonne() throws Exception {
        MembreCommunaute vendeur = new MembreCommunaute() { };
        MembreCommunaute acheteur = new MembreCommunaute() { };
        acheteur.crediter(10);
        MarcheEnergie marche = new MarcheEnergie(new Enchere(),
                new fr.agoraenergie.reseau.ZoneReseau(100));
        marche.proposerOffre(new Offre(vendeur, TypeOffre.VENTE, 10, 0.10, DATE));
        marche.proposerOffre(new Offre(acheteur, TypeOffre.ACHAT, 10, 0.20, DATE));

        Transaction transaction = marche.apparier(DATE).get(0);

        assertEquals(0.15, transaction.getPrixUnitaire(), DELTA);
        assertEquals(StatutTransaction.EXECUTEE, transaction.getStatut());
    }
}
