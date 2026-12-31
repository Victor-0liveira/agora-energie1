package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.agoraenergie.exception.AgoraEnergieException;
import fr.agoraenergie.exception.ContratExpireException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests des trois types de contrat et de leurs règles de facturation. */
class ContratTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime DEBUT = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final LocalDateTime FIN = LocalDateTime.of(2026, 12, 31, 23, 59);
    private static final LocalDateTime AVANT = LocalDateTime.of(2025, 12, 31, 23, 59);
    private static final LocalDateTime PENDANT = LocalDateTime.of(2026, 6, 15, 12, 0);
    private static final LocalDateTime APRES = LocalDateTime.of(2027, 1, 1, 0, 0);

    // --- Règles de facturation ---

    @Test
    void leContratFixeIgnoreLePrixDuMarche() {
        ContratFixe contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertEquals(18.0, contrat.calculerFacture(100, 0.10), DELTA);
        assertEquals(18.0, contrat.calculerFacture(100, 0.30), DELTA);
        assertEquals(0.18, contrat.getPrixKWh(), DELTA);
    }

    @Test
    void leContratVariableAjouteSaMargeAuPrixDuMarche() {
        ContratVariable contrat = new ContratVariable("C-2", DEBUT, FIN, 0.10);

        assertEquals(22.0, contrat.calculerFacture(100, 0.20), DELTA);
        assertEquals(0.10, contrat.getMarge(), DELTA);
    }

    @Test
    void leContratCommunautaireAppliqueRemiseEtContribution() {
        ContratCommunautaire contrat = new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0);

        assertEquals(17.0, contrat.calculerFacture(100, 0.20), DELTA);
        assertEquals(0.25, contrat.getRemise(), DELTA);
        assertEquals(2.0, contrat.getContribution(), DELTA);
    }

    @Test
    void lesTroisContratsDonnentDesFacturesDifferentes() {
        Contrat[] contrats = {
            new ContratFixe("C-1", DEBUT, FIN, 0.18),
            new ContratVariable("C-2", DEBUT, FIN, 0.10),
            new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0)
        };
        double[] attendues = {18.0, 22.0, 17.0};

        for (int i = 0; i < contrats.length; i++) {
            assertEquals(attendues[i], contrats[i].calculerFacture(100, 0.20), DELTA);
        }
    }

    @Test
    void uneConsommationNulleNeCouteQueLaContribution() {
        assertEquals(0, new ContratFixe("C-1", DEBUT, FIN, 0.18).calculerFacture(0, 0.20), DELTA);
        assertEquals(0, new ContratVariable("C-2", DEBUT, FIN, 0.10).calculerFacture(0, 0.20),
                DELTA);
        assertEquals(2.0,
                new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0).calculerFacture(0, 0.20),
                DELTA);
    }

    @Test
    void uneQuantiteOuUnPrixDeMarcheInvalideEstRefuse() {
        Contrat[] contrats = {
            new ContratFixe("C-1", DEBUT, FIN, 0.18),
            new ContratVariable("C-2", DEBUT, FIN, 0.10),
            new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0)
        };

        for (Contrat contrat : contrats) {
            assertThrows(IllegalArgumentException.class, () -> contrat.calculerFacture(-1, 0.20));
            assertThrows(IllegalArgumentException.class,
                    () -> contrat.calculerFacture(Double.NaN, 0.20));
            assertThrows(IllegalArgumentException.class, () -> contrat.calculerFacture(10, -0.20));
            assertThrows(IllegalArgumentException.class,
                    () -> contrat.calculerFacture(10, Double.POSITIVE_INFINITY));
        }
    }

    // --- Validité ---

    @Test
    void unContratEstValideEntreSesDeuxDatesBornesComprises() {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertFalse(contrat.estValide(AVANT));
        assertTrue(contrat.estValide(DEBUT));
        assertTrue(contrat.estValide(PENDANT));
        assertTrue(contrat.estValide(FIN));
        assertFalse(contrat.estValide(APRES));
    }

    @Test
    void verifierValiditeNeFaitRienPourUnContratValide() {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertDoesNotThrow(() -> contrat.verifierValidite(PENDANT));
    }

    @Test
    void verifierValiditeLeveUneExceptionMetierPourUnContratExpire() {
        Contrat contrat = new ContratVariable("C-2", DEBUT, FIN, 0.10);

        ContratExpireException e = assertThrows(ContratExpireException.class,
                () -> contrat.verifierValidite(APRES));

        assertEquals("C-2", e.getIdContrat());
        assertEquals(FIN, e.getDateFin());
        assertTrue(e.getMessage().contains("C-2"));
        assertTrue(e instanceof AgoraEnergieException);
    }

    @Test
    void verifierValiditeRefuseAussiUneDateAvantLeDebut() {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertThrows(ContratExpireException.class, () -> contrat.verifierValidite(AVANT));
    }

    @Test
    void unContratConserveSonIdentifiantEtSesDates() {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertEquals("C-1", contrat.getId());
        assertEquals(DEBUT, contrat.getDateDebut());
        assertEquals(FIN, contrat.getDateFin());
    }

    // --- Construction ---

    @Test
    void lesParametresCommunsInvalidesSontRefuses() {
        assertThrows(IllegalArgumentException.class, () -> new ContratFixe(" ", DEBUT, FIN, 0.18));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratFixe("C-1", FIN, DEBUT, 0.18));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratFixe("C-1", DEBUT, DEBUT, 0.18));
        assertThrows(NullPointerException.class, () -> new ContratFixe(null, DEBUT, FIN, 0.18));
        assertThrows(NullPointerException.class, () -> new ContratFixe("C-1", null, FIN, 0.18));
        assertThrows(NullPointerException.class, () -> new ContratFixe("C-1", DEBUT, null, 0.18));
    }

    @Test
    void lesParametresPropresInvalidesSontRefuses() {
        assertThrows(IllegalArgumentException.class,
                () -> new ContratFixe("C-1", DEBUT, FIN, -0.18));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratFixe("C-1", DEBUT, FIN, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratVariable("C-2", DEBUT, FIN, -0.10));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratVariable("C-2", DEBUT, FIN, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratCommunautaire("C-3", DEBUT, FIN, 1.5, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratCommunautaire("C-3", DEBUT, FIN, -0.1, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratCommunautaire("C-3", DEBUT, FIN, Double.NaN, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, -2.0));
        assertThrows(IllegalArgumentException.class,
                () -> new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, Double.NaN));
    }
}
