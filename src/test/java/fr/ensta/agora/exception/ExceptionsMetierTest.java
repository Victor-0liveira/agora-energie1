package fr.ensta.agora.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests des exceptions métier du marché. */
class ExceptionsMetierTest {

    private static final double DELTA = 1e-9;

    @Test
    void offreInvalideConserveLeMotif() {
        OffreInvalideException e = new OffreInvalideException("quantité nulle");

        assertEquals("quantité nulle", e.getMotif());
        assertEquals("Offre invalide : quantité nulle", e.getMessage());
    }

    @Test
    void soldeInsuffisantCalculeLeMontantManquant() {
        SoldeInsuffisantException e = new SoldeInsuffisantException(12.5, 20.0);

        assertEquals(12.5, e.getSoldeDisponible(), DELTA);
        assertEquals(20.0, e.getMontantRequis(), DELTA);
        assertEquals(7.5, e.getMontantManquant(), DELTA);
        assertTrue(e.getMessage().startsWith("Solde insuffisant"));
        assertTrue(e.getMessage().contains("12,50 EUR disponibles"));
    }

    @Test
    void capaciteReseauDepasseeCalculeLeDepassement() {
        CapaciteReseauDepasseeException e = new CapaciteReseauDepasseeException(50.0, 30.0);

        assertEquals(50.0, e.getFluxDemande(), DELTA);
        assertEquals(30.0, e.getCapaciteDisponible(), DELTA);
        assertEquals(20.0, e.getDepassement(), DELTA);
        assertTrue(e.getMessage().startsWith("Capacité réseau dépassée"));
    }

    @Test
    void contratExpireConserveIdentifiantEtDate() {
        LocalDateTime fin = LocalDateTime.of(2026, 12, 31, 23, 59);
        ContratExpireException e = new ContratExpireException("C-42", fin);

        assertEquals("C-42", e.getIdContrat());
        assertEquals(fin, e.getDateExpiration());
        assertTrue(e.getMessage().contains("C-42"));
    }

    @Test
    void toutesLesExceptionsSontDesExceptionsMetier() {
        ExceptionMetier offre = new OffreInvalideException("x");
        ExceptionMetier solde = new SoldeInsuffisantException(0, 1);
        ExceptionMetier reseau = new CapaciteReseauDepasseeException(2, 1);
        ExceptionMetier contrat = new ContratExpireException("C-1", LocalDateTime.MIN);

        assertTrue(offre instanceof Exception);
        assertTrue(solde instanceof Exception);
        assertTrue(reseau instanceof Exception);
        assertTrue(contrat instanceof Exception);
    }
}
