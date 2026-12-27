package fr.ensta.agora.marche.tarification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests des trois stratégies de tarification du marché. */
class StrategiesTarificationTest {

    private static final double DELTA = 1e-9;

    private static ContexteTarification contexte(double offre, double demande) {
        return new ContexteTarification(0.10, 0.20, offre, demande);
    }

    // --- Prix fixe communautaire ---

    @Test
    void lePrixFixeIgnoreLeContexte() {
        PrixFixeCommunautaire strategie = new PrixFixeCommunautaire(0.15);

        assertEquals(0.15, strategie.calculerPrixUnitaire(contexte(10, 90)), DELTA);
        assertEquals(0.15, strategie.calculerPrixUnitaire(contexte(90, 10)), DELTA);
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
        TarificationEnchere strategie = new TarificationEnchere();

        assertEquals(0.15, strategie.calculerPrixUnitaire(contexte(50, 50)), DELTA);
    }

    @Test
    void lEnchereAvecPrixIdentiquesDonneCePrix() {
        TarificationEnchere strategie = new TarificationEnchere();
        ContexteTarification c = new ContexteTarification(0.12, 0.12, 50, 50);

        assertEquals(0.12, strategie.calculerPrixUnitaire(c), DELTA);
    }

    // --- Tarification dynamique ---

    @Test
    void lePrixDynamiqueVautLePrixDeBaseALEquilibre() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        assertEquals(0.15, strategie.calculerPrixUnitaire(contexte(50, 50)), DELTA);
    }

    @Test
    void lePrixDynamiqueMonteQuandLaDemandeDepasseLOffre() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        // déséquilibre = (75 - 25) / 100 = 0,5 ; prix = 0,15 * (1 + 0,5 * 0,5)
        assertEquals(0.1875, strategie.calculerPrixUnitaire(contexte(25, 75)), DELTA);
    }

    @Test
    void lePrixDynamiqueBaisseQuandLOffreDepasseLaDemande() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        // déséquilibre = (25 - 75) / 100 = -0,5 ; prix = 0,15 * (1 - 0,25)
        assertEquals(0.1125, strategie.calculerPrixUnitaire(contexte(75, 25)), DELTA);
    }

    @Test
    void lePrixDynamiqueEstBorneParLePlafondEtLePlancher() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.10, 0.20, 2.0);

        assertEquals(0.20, strategie.calculerPrixUnitaire(contexte(0, 100)), DELTA);
        assertEquals(0.10, strategie.calculerPrixUnitaire(contexte(100, 0)), DELTA);
    }

    @Test
    void lePrixDynamiqueVautLePrixDeBaseSurUnMarcheVide() {
        TarificationDynamique strategie = new TarificationDynamique(0.15, 0.05, 0.30, 0.5);

        assertEquals(0.15, strategie.calculerPrixUnitaire(contexte(0, 0)), DELTA);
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

    // --- Polymorphisme ---

    @Test
    void chaqueStrategieAUnNomLisible() {
        StrategieTarification[] strategies = {
            new PrixFixeCommunautaire(0.15),
            new TarificationEnchere(),
            new TarificationDynamique(0.15, 0.05, 0.30, 0.5)
        };

        for (StrategieTarification strategie : strategies) {
            assertFalse(strategie.getNom().isBlank());
        }
    }
}
