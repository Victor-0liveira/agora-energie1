package fr.ensta.agora.contrat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ensta.agora.exception.ContratExpireException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests des trois types de contrat et de leurs règles de facturation. */
class ContratsTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime DEBUT = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final LocalDateTime FIN = LocalDateTime.of(2026, 12, 31, 23, 59);
    private static final LocalDateTime PENDANT = LocalDateTime.of(2026, 6, 15, 12, 0);
    private static final LocalDateTime APRES = LocalDateTime.of(2027, 1, 1, 0, 0);

    // --- Règles de facturation ---

    @Test
    void leContratFixeIgnoreLePrixDuMarche() throws ContratExpireException {
        ContratFixe contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertEquals(18.0, contrat.facturer(100, 0.10, PENDANT), DELTA);
        assertEquals(18.0, contrat.facturer(100, 0.30, PENDANT), DELTA);
        assertEquals(0.18, contrat.getPrixKWh(), DELTA);
    }

    @Test
    void leContratVariableAjouteSaMargeAuPrixDuMarche() throws ContratExpireException {
        ContratVariable contrat = new ContratVariable("C-2", DEBUT, FIN, 0.10);

        assertEquals(22.0, contrat.facturer(100, 0.20, PENDANT), DELTA);
        assertEquals(0.10, contrat.getMarge(), DELTA);
    }

    @Test
    void leContratCommunautaireAppliqueRemiseEtContribution() throws ContratExpireException {
        ContratCommunautaire contrat = new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0);

        assertEquals(17.0, contrat.facturer(100, 0.20, PENDANT), DELTA);
        assertEquals(0.25, contrat.getRemise(), DELTA);
        assertEquals(2.0, contrat.getContribution(), DELTA);
    }

    @Test
    void lesTroisContratsDonnentDesFacturesDifferentes() throws ContratExpireException {
        Contrat[] contrats = {
            new ContratFixe("C-1", DEBUT, FIN, 0.18),
            new ContratVariable("C-2", DEBUT, FIN, 0.10),
            new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0)
        };
        double[] attendues = {18.0, 22.0, 17.0};

        for (int i = 0; i < contrats.length; i++) {
            assertEquals(attendues[i], contrats[i].facturer(100, 0.20, PENDANT), DELTA);
            assertFalse(contrats[i].getLibelle().isBlank());
        }
    }

    @Test
    void uneConsommationNulleNeCouteQueLaContribution() throws ContratExpireException {
        assertEquals(0, new ContratFixe("C-1", DEBUT, FIN, 0.18).facturer(0, 0.20, PENDANT), DELTA);
        assertEquals(2.0,
                new ContratCommunautaire("C-3", DEBUT, FIN, 0.25, 2.0).facturer(0, 0.20, PENDANT),
                DELTA);
    }

    // --- Validité ---

    @Test
    void unContratEstValideJusquASaDateDeFinIncluse() throws ContratExpireException {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertFalse(contrat.estExpire(PENDANT));
        assertFalse(contrat.estExpire(FIN));
        assertTrue(contrat.estExpire(APRES));
        assertEquals(1.8, contrat.facturer(10, 0.20, FIN), DELTA);
    }

    @Test
    void facturerAvecUnContratExpireLeveUneExceptionMetier() {
        Contrat contrat = new ContratVariable("C-2", DEBUT, FIN, 0.10);

        ContratExpireException e = assertThrows(ContratExpireException.class,
                () -> contrat.facturer(100, 0.20, APRES));

        assertEquals("C-2", e.getIdContrat());
        assertEquals(FIN, e.getDateExpiration());
    }

    @Test
    void uneQuantiteOuUnPrixDeMarcheInvalideEstRefuse() {
        Contrat contrat = new ContratFixe("C-1", DEBUT, FIN, 0.18);

        assertThrows(IllegalArgumentException.class, () -> contrat.facturer(-1, 0.20, PENDANT));
        assertThrows(IllegalArgumentException.class,
                () -> contrat.facturer(Double.NaN, 0.20, PENDANT));
        assertThrows(IllegalArgumentException.class, () -> contrat.facturer(10, -0.20, PENDANT));
        assertThrows(IllegalArgumentException.class,
                () -> contrat.facturer(10, Double.POSITIVE_INFINITY, PENDANT));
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
