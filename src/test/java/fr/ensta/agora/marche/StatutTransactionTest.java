package fr.ensta.agora.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests du cycle de vie d'une transaction. */
class StatutTransactionTest {

    @Test
    void lesCinqStatutsDuCahierDesChargesExistent() {
        assertEquals(5, StatutTransaction.values().length);
        assertEquals(StatutTransaction.REJETEE_RESEAU, StatutTransaction.valueOf("REJETEE_RESEAU"));
    }

    @Test
    void seulsLesStatutsTerminauxSontFinaux() {
        assertFalse(StatutTransaction.PROPOSEE.estFinal());
        assertFalse(StatutTransaction.ACCEPTEE.estFinal());
        assertTrue(StatutTransaction.EXECUTEE.estFinal());
        assertTrue(StatutTransaction.ANNULEE.estFinal());
        assertTrue(StatutTransaction.REJETEE_RESEAU.estFinal());
    }

    @Test
    void uneTransactionProposeePeutEtreAccepteeAnnuleeOuRejetee() {
        StatutTransaction s = StatutTransaction.PROPOSEE;

        assertTrue(s.peutPasserA(StatutTransaction.ACCEPTEE));
        assertTrue(s.peutPasserA(StatutTransaction.ANNULEE));
        assertTrue(s.peutPasserA(StatutTransaction.REJETEE_RESEAU));
        assertFalse(s.peutPasserA(StatutTransaction.EXECUTEE));
        assertFalse(s.peutPasserA(StatutTransaction.PROPOSEE));
    }

    @Test
    void uneTransactionAccepteePeutEtreExecuteeAnnuleeOuRejetee() {
        StatutTransaction s = StatutTransaction.ACCEPTEE;

        assertTrue(s.peutPasserA(StatutTransaction.EXECUTEE));
        assertTrue(s.peutPasserA(StatutTransaction.ANNULEE));
        assertTrue(s.peutPasserA(StatutTransaction.REJETEE_RESEAU));
        assertFalse(s.peutPasserA(StatutTransaction.PROPOSEE));
        assertFalse(s.peutPasserA(StatutTransaction.ACCEPTEE));
    }

    @Test
    void unStatutFinalNePeutPlusChanger() {
        for (StatutTransaction suivant : StatutTransaction.values()) {
            assertFalse(StatutTransaction.EXECUTEE.peutPasserA(suivant));
            assertFalse(StatutTransaction.ANNULEE.peutPasserA(suivant));
            assertFalse(StatutTransaction.REJETEE_RESEAU.peutPasserA(suivant));
        }
    }

    @Test
    void laTransitionVersNullEstRefusee() {
        assertFalse(StatutTransaction.PROPOSEE.peutPasserA(null));
    }
}
