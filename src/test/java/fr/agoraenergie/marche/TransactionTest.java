package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class TransactionTest {

    private final LocalDateTime date = LocalDateTime.of(2027, 1, 1, 12, 0);
    private final Transaction transaction = new Transaction(null, null, 10.0, 0.20, 0.5, date);

    @Test
    void conserveLesValeursDuConstructeur() {
        assertNull(transaction.getVendeur());
        assertNull(transaction.getAcheteur());
        assertEquals(10.0, transaction.getQuantite());
        assertEquals(0.20, transaction.getPrixUnitaire());
        assertEquals(0.5, transaction.getPertes());
        assertEquals(date, transaction.getHorodatage());
        assertEquals(StatutTransaction.PROPOSEE, transaction.getStatut());
    }

    @Test
    void chaqueTransactionAUnIdentifiantDifferent() {
        Transaction autre = new Transaction(null, null, 10.0, 0.20, 0.5, date);

        assertNotEquals(transaction.getId(), autre.getId());
    }

    @Test
    void calculeLeMontantTotal() {
        assertEquals(2.0, transaction.montantTotal(), 0.0001);
    }

    @Test
    void accepterPuisExecuter() {
        transaction.accepter();
        assertEquals(StatutTransaction.ACCEPTEE, transaction.getStatut());

        transaction.executer();
        assertEquals(StatutTransaction.EXECUTEE, transaction.getStatut());
    }

    @Test
    void annulerUneTransactionProposee() {
        transaction.annuler();

        assertEquals(StatutTransaction.ANNULEE, transaction.getStatut());
    }

    @Test
    void annulerUneTransactionAcceptee() {
        transaction.accepter();
        transaction.annuler();

        assertEquals(StatutTransaction.ANNULEE, transaction.getStatut());
    }

    @Test
    void rejeterUneTransactionProposee() {
        transaction.rejeterReseau();

        assertEquals(StatutTransaction.REJETEE_RESEAU, transaction.getStatut());
    }

    @Test
    void refuseDAccepterDeuxFois() {
        transaction.accepter();

        assertThrows(IllegalStateException.class, () -> transaction.accepter());
    }

    @Test
    void refuseDExecuterSansAcceptation() {
        assertThrows(IllegalStateException.class, () -> transaction.executer());
    }

    @Test
    void refuseDAnnulerApresExecution() {
        transaction.accepter();
        transaction.executer();

        assertThrows(IllegalStateException.class, () -> transaction.annuler());
    }

    @Test
    void refuseDeRejeterApresAcceptation() {
        transaction.accepter();

        assertThrows(IllegalStateException.class, () -> transaction.rejeterReseau());
    }

}
