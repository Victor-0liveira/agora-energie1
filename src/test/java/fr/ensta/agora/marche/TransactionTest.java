package fr.ensta.agora.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests de la classe Transaction. */
class TransactionTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime MIDI = LocalDateTime.of(2026, 12, 28, 12, 0);

    private final MembreFictif vendeur = new MembreFictif("vendeur", 0);
    private final MembreFictif acheteur = new MembreFictif("acheteur", 100);

    private Transaction nouvelle() {
        return new Transaction(MIDI, vendeur, acheteur, 8, 0.15);
    }

    @Test
    void uneNouvelleTransactionEstProposee() {
        Transaction t = nouvelle();

        assertEquals(StatutTransaction.PROPOSEE, t.getStatut());
        assertEquals(MIDI, t.getHorodatage());
        assertSame(vendeur, t.getVendeur());
        assertSame(acheteur, t.getAcheteur());
        assertEquals(8, t.getQuantite(), DELTA);
        assertEquals(0.15, t.getPrixUnitaire(), DELTA);
    }

    @Test
    void leMontantEstLaQuantiteFoisLePrix() {
        assertEquals(1.2, nouvelle().getMontant(), DELTA);
    }

    @Test
    void chaqueTransactionAUnIdentifiantDifferent() {
        assertNotEquals(nouvelle().getId(), nouvelle().getId());
    }

    @Test
    void leCycleNormalVaJusquALExecution() {
        Transaction t = nouvelle();

        t.accepter();
        assertEquals(StatutTransaction.ACCEPTEE, t.getStatut());
        t.executer();
        assertEquals(StatutTransaction.EXECUTEE, t.getStatut());
    }

    @Test
    void uneTransactionPeutEtreAnnuleeAvantExecution() {
        Transaction t = nouvelle();

        t.annuler();

        assertEquals(StatutTransaction.ANNULEE, t.getStatut());
    }

    @Test
    void uneTransactionPeutEtreRejeteeParLeReseau() {
        Transaction t = nouvelle();
        t.accepter();

        t.rejeterParReseau();

        assertEquals(StatutTransaction.REJETEE_RESEAU, t.getStatut());
    }

    @Test
    void onNePeutPasExecuterSansAccepter() {
        Transaction t = nouvelle();

        assertThrows(IllegalStateException.class, t::executer);
        assertEquals(StatutTransaction.PROPOSEE, t.getStatut());
    }

    @Test
    void uneTransactionExecuteeNePeutPlusChanger() {
        Transaction t = nouvelle();
        t.accepter();
        t.executer();

        assertThrows(IllegalStateException.class, t::annuler);
        assertThrows(IllegalStateException.class, t::accepter);
        assertThrows(IllegalStateException.class, t::rejeterParReseau);
    }

    @Test
    void lesDonneesInvalidesSontRefusees() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(MIDI, vendeur, vendeur, 8, 0.15));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(MIDI, vendeur, acheteur, 0, 0.15));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(MIDI, vendeur, acheteur, Double.NaN, 0.15));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(MIDI, vendeur, acheteur, 8, -0.15));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(MIDI, vendeur, acheteur, 8, Double.NaN));
    }

    @Test
    void lesParametresNullsSontRefuses() {
        assertThrows(NullPointerException.class,
                () -> new Transaction(null, vendeur, acheteur, 8, 0.15));
        assertThrows(NullPointerException.class,
                () -> new Transaction(MIDI, null, acheteur, 8, 0.15));
        assertThrows(NullPointerException.class,
                () -> new Transaction(MIDI, vendeur, null, 8, 0.15));
    }

    @Test
    void lAffichageContientLesMembresEtLeStatut() {
        Transaction t = nouvelle();

        assertTrue(t.toString().contains("vendeur"));
        assertTrue(t.toString().contains("acheteur"));
        assertTrue(t.toString().contains("PROPOSEE"));
        assertTrue(t.toString().contains(t.getId()));
        assertTrue(t.toString().contains("8,00 kWh"));
    }
}
