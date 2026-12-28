package fr.ensta.agora.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ensta.agora.exception.CapaciteReseauDepasseeException;
import fr.ensta.agora.exception.OffreInvalideException;
import fr.ensta.agora.marche.tarification.PrixFixeCommunautaire;
import fr.ensta.agora.marche.tarification.StrategieTarification;
import fr.ensta.agora.marche.tarification.TarificationEnchere;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests du carnet d'ordres et de l'appariement. */
class MarcheEnergieTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime MIDI = LocalDateTime.of(2026, 12, 28, 12, 0);
    private static final ControleurReseau RESEAU_LIBRE = (vendeur, acheteur, quantite) -> { };

    private MembreFictif alice;
    private MembreFictif bruno;
    private MembreFictif chloe;
    private MarcheEnergie marche;

    @BeforeEach
    void preparer() {
        alice = new MembreFictif("alice", 100);
        bruno = new MembreFictif("bruno", 100);
        chloe = new MembreFictif("chloe", 100);
        marche = new MarcheEnergie(new TarificationEnchere(), RESEAU_LIBRE);
    }

    private Offre vente(MembreFictif auteur, double quantite, double prix)
            throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.VENTE, auteur, quantite, prix, MIDI);
        marche.deposerOffre(offre);
        return offre;
    }

    private Offre achat(MembreFictif auteur, double quantite, double prix)
            throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.ACHAT, auteur, quantite, prix, MIDI);
        marche.deposerOffre(offre);
        return offre;
    }

    // --- Carnet d'ordres ---

    @Test
    void lesOffresDeposeesApparaissentDansLeCarnet() throws OffreInvalideException {
        Offre v = vente(alice, 10, 0.10);
        Offre a = achat(bruno, 4, 0.20);

        assertEquals(List.of(v), marche.getOffresVente());
        assertEquals(List.of(a), marche.getOffresAchat());
        assertEquals(10, marche.getOffreTotale(), DELTA);
        assertEquals(4, marche.getDemandeTotale(), DELTA);
    }

    @Test
    void leCarnetEstTrieParPrix() throws OffreInvalideException {
        Offre venteChere = vente(alice, 5, 0.18);
        Offre venteBonMarche = vente(bruno, 5, 0.09);
        Offre achatBas = achat(chloe, 5, 0.05);
        Offre achatHaut = achat(chloe, 5, 0.07);

        assertEquals(List.of(venteBonMarche, venteChere), marche.getOffresVente());
        assertEquals(List.of(achatHaut, achatBas), marche.getOffresAchat());
    }

    @Test
    void aPrixEgalLOffreLaPlusAncienneEstPrioritaire() throws OffreInvalideException {
        Offre recente = new Offre(TypeOffre.VENTE, alice, 5, 0.10, MIDI.plusHours(1));
        Offre ancienne = new Offre(TypeOffre.VENTE, bruno, 5, 0.10, MIDI);
        marche.deposerOffre(recente);
        marche.deposerOffre(ancienne);

        assertEquals(List.of(ancienne, recente), marche.getOffresVente());
    }

    @Test
    void deposerUneOffreInvalideEstRefuse() throws OffreInvalideException {
        Offre dejaDeposee = vente(alice, 10, 0.10);
        Offre retiree = new Offre(TypeOffre.VENTE, alice, 10, 0.10, MIDI);
        retiree.retirer();

        assertThrows(OffreInvalideException.class, () -> marche.deposerOffre(null));
        assertThrows(OffreInvalideException.class, () -> marche.deposerOffre(dejaDeposee));
        assertThrows(OffreInvalideException.class, () -> marche.deposerOffre(retiree));
    }

    @Test
    void retirerUneOffreLaSortDuCarnet() throws OffreInvalideException {
        Offre v = vente(alice, 10, 0.10);

        marche.retirerOffre(v);

        assertTrue(marche.getOffresVente().isEmpty());
        assertTrue(v.estRetiree());
        assertEquals(0, marche.getOffreTotale(), DELTA);
    }

    @Test
    void retirerUneOffreAbsenteEstRefuse() throws OffreInvalideException {
        Offre jamaisDeposee = new Offre(TypeOffre.ACHAT, alice, 10, 0.10, MIDI);

        assertThrows(OffreInvalideException.class, () -> marche.retirerOffre(jamaisDeposee));
        assertThrows(OffreInvalideException.class, () -> marche.retirerOffre(null));
    }

    @Test
    void onRetrouveUneOffreDuCarnetParSonIdentifiant() throws OffreInvalideException {
        Offre v = vente(alice, 10, 0.10);
        Offre a = achat(bruno, 4, 0.20);

        assertSame(v, marche.trouverOffre(v.getId()).orElseThrow());
        assertSame(a, marche.trouverOffre(a.getId()).orElseThrow());
        assertTrue(marche.trouverOffre("inconnue").isEmpty());
    }

    // --- Appariement ---

    @Test
    void deuxOffresCompatiblesDonnentUneTransactionExecutee() throws OffreInvalideException {
        vente(alice, 10, 0.10);
        achat(bruno, 10, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(1, transactions.size());
        Transaction t = transactions.get(0);
        assertEquals(StatutTransaction.EXECUTEE, t.getStatut());
        assertSame(alice, t.getVendeur());
        assertSame(bruno, t.getAcheteur());
        assertEquals(10, t.getQuantite(), DELTA);
        assertEquals(0.15, t.getPrixUnitaire(), DELTA);
        assertEquals(MIDI, t.getHorodatage());
    }

    @Test
    void lePaiementPasseDeLAcheteurAuVendeur() throws OffreInvalideException {
        vente(alice, 10, 0.10);
        achat(bruno, 10, 0.20);

        marche.apparier(MIDI);

        assertEquals(101.5, alice.getSolde(), DELTA);
        assertEquals(98.5, bruno.getSolde(), DELTA);
    }

    @Test
    void lesOffresEpuiseesQuittentLeCarnet() throws OffreInvalideException {
        vente(alice, 10, 0.10);
        achat(bruno, 10, 0.20);

        marche.apparier(MIDI);

        assertTrue(marche.getOffresVente().isEmpty());
        assertTrue(marche.getOffresAchat().isEmpty());
    }

    @Test
    void unEchangePartielLaisseLeResteDansLeCarnet() throws OffreInvalideException {
        Offre v = vente(alice, 10, 0.10);
        achat(bruno, 4, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(4, transactions.get(0).getQuantite(), DELTA);
        assertEquals(6, v.getQuantiteRestante(), DELTA);
        assertEquals(List.of(v), marche.getOffresVente());
        assertTrue(marche.getOffresAchat().isEmpty());
    }

    @Test
    void unAchatPeutEtreServiParPlusieursVendeursDuMoinsCherAuPlusCher()
            throws OffreInvalideException {
        vente(alice, 3, 0.12);
        vente(chloe, 5, 0.08);
        achat(bruno, 6, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(2, transactions.size());
        assertSame(chloe, transactions.get(0).getVendeur());
        assertEquals(5, transactions.get(0).getQuantite(), DELTA);
        assertSame(alice, transactions.get(1).getVendeur());
        assertEquals(1, transactions.get(1).getQuantite(), DELTA);
    }

    @Test
    void lAcheteurLePlusOffrantEstServiEnPremier() throws OffreInvalideException {
        vente(alice, 5, 0.10);
        achat(bruno, 5, 0.12);
        achat(chloe, 5, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(1, transactions.size());
        assertSame(chloe, transactions.get(0).getAcheteur());
    }

    @Test
    void uneVenteEpuiseeEstIgnoreePourLAcheteurSuivant() throws OffreInvalideException {
        MembreFictif david = new MembreFictif("david", 100);
        vente(alice, 5, 0.08);
        vente(david, 5, 0.10);
        achat(bruno, 5, 0.20);
        achat(chloe, 5, 0.18);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(2, transactions.size());
        assertSame(alice, transactions.get(0).getVendeur());
        assertSame(bruno, transactions.get(0).getAcheteur());
        assertSame(david, transactions.get(1).getVendeur());
        assertSame(chloe, transactions.get(1).getAcheteur());
    }

    @Test
    void aucunEchangeSiLAcheteurProposeMoinsQueLeVendeur() throws OffreInvalideException {
        vente(alice, 10, 0.20);
        achat(bruno, 10, 0.10);

        assertTrue(marche.apparier(MIDI).isEmpty());
        assertEquals(1, marche.getOffresVente().size());
        assertEquals(1, marche.getOffresAchat().size());
    }

    @Test
    void unMembreNEchangePasAvecLuiMeme() throws OffreInvalideException {
        vente(alice, 10, 0.10);
        achat(alice, 10, 0.20);

        assertTrue(marche.apparier(MIDI).isEmpty());
    }

    @Test
    void lePrixFixeEmpecheLEchangeSIlSortDeLaFourchette() throws OffreInvalideException {
        marche.setStrategie(new PrixFixeCommunautaire(0.25));
        vente(alice, 10, 0.10);
        achat(bruno, 10, 0.20);

        assertTrue(marche.apparier(MIDI).isEmpty());

        marche.setStrategie(new PrixFixeCommunautaire(0.05));
        assertTrue(marche.apparier(MIDI).isEmpty());

        marche.setStrategie(new PrixFixeCommunautaire(0.12));
        List<Transaction> transactions = marche.apparier(MIDI);
        assertEquals(0.12, transactions.get(0).getPrixUnitaire(), DELTA);
    }

    // --- Refus réseau et solde ---

    @Test
    void unFluxRefuseParLeReseauDonneUneTransactionRejetee() throws OffreInvalideException {
        ControleurReseau reseauSature = (vendeur, acheteur, quantite) -> {
            throw new CapaciteReseauDepasseeException(quantite, 0);
        };
        marche = new MarcheEnergie(new TarificationEnchere(), reseauSature);
        Offre v = vente(alice, 10, 0.10);
        Offre a = achat(bruno, 10, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(StatutTransaction.REJETEE_RESEAU, transactions.get(0).getStatut());
        assertEquals(100, alice.getSolde(), DELTA);
        assertEquals(100, bruno.getSolde(), DELTA);
        assertEquals(10, v.getQuantiteRestante(), DELTA);
        assertEquals(10, a.getQuantiteRestante(), DELTA);
    }

    @Test
    void apresUnRefusReseauLeMarcheEssaieLeVendeurSuivant() throws OffreInvalideException {
        ControleurReseau aliceIsolee = (vendeur, acheteur, quantite) -> {
            if (vendeur == alice) {
                throw new CapaciteReseauDepasseeException(quantite, 0);
            }
        };
        marche = new MarcheEnergie(new TarificationEnchere(), aliceIsolee);
        vente(alice, 10, 0.08);
        vente(chloe, 10, 0.10);
        achat(bruno, 10, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(2, transactions.size());
        assertEquals(StatutTransaction.REJETEE_RESEAU, transactions.get(0).getStatut());
        assertEquals(StatutTransaction.EXECUTEE, transactions.get(1).getStatut());
        assertSame(chloe, transactions.get(1).getVendeur());
    }

    @Test
    void unAcheteurSansSoldeDonneUneTransactionAnnulee() throws OffreInvalideException {
        MembreFictif pauvre = new MembreFictif("pauvre", 0.50);
        Offre v1 = vente(alice, 10, 0.10);
        vente(chloe, 10, 0.12);
        achat(pauvre, 10, 0.20);

        List<Transaction> transactions = marche.apparier(MIDI);

        assertEquals(1, transactions.size());
        assertEquals(StatutTransaction.ANNULEE, transactions.get(0).getStatut());
        assertEquals(0.50, pauvre.getSolde(), DELTA);
        assertEquals(100, alice.getSolde(), DELTA);
        assertEquals(10, v1.getQuantiteRestante(), DELTA);
    }

    // --- Historique et stratégie ---

    @Test
    void lHistoriqueGardeToutesLesTransactions() throws OffreInvalideException {
        vente(alice, 10, 0.10);
        achat(bruno, 4, 0.20);
        marche.apparier(MIDI);
        achat(chloe, 6, 0.20);
        marche.apparier(MIDI.plusHours(1));

        assertEquals(2, marche.getHistorique().size());
        assertEquals(2, marche.getTransactions(StatutTransaction.EXECUTEE).size());
        assertTrue(marche.getTransactions(StatutTransaction.ANNULEE).isEmpty());
        assertEquals(MIDI.plusHours(1), marche.getHistorique().get(1).getHorodatage());
    }

    @Test
    void lesListesRetourneesNeSontPasModifiables() throws OffreInvalideException {
        vente(alice, 10, 0.10);

        assertThrows(UnsupportedOperationException.class,
                () -> marche.getOffresVente().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> marche.getOffresAchat().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> marche.getHistorique().clear());
    }

    @Test
    void onPeutChangerDeStrategie() {
        StrategieTarification fixe = new PrixFixeCommunautaire(0.15);

        marche.setStrategie(fixe);

        assertSame(fixe, marche.getStrategie());
        assertThrows(NullPointerException.class, () -> marche.setStrategie(null));
    }

    @Test
    void lesParametresNullsSontRefuses() {
        assertThrows(NullPointerException.class,
                () -> new MarcheEnergie(null, RESEAU_LIBRE));
        assertThrows(NullPointerException.class,
                () -> new MarcheEnergie(new TarificationEnchere(), null));
        assertThrows(NullPointerException.class, () -> marche.apparier(null));
        assertFalse(marche.getStrategie() == null);
    }
}
