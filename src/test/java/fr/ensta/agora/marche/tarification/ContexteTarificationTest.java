package fr.ensta.agora.marche.tarification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests de validation du contexte de tarification. */
class ContexteTarificationTest {

    private static final double DELTA = 1e-9;

    @Test
    void unContexteValideConserveSesValeurs() {
        ContexteTarification c = new ContexteTarification(0.10, 0.20, 40, 60);

        assertEquals(0.10, c.prixVendeur(), DELTA);
        assertEquals(0.20, c.prixAcheteur(), DELTA);
        assertEquals(40, c.offreTotale(), DELTA);
        assertEquals(60, c.demandeTotale(), DELTA);
    }

    @Test
    void lesValeursNullesSontAcceptees() {
        ContexteTarification c = new ContexteTarification(0, 0, 0, 0);

        assertEquals(0, c.offreTotale(), DELTA);
    }

    @Test
    void unPrixNegatifEstRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(-0.01, 0.20, 40, 60));
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(0.10, -0.20, 40, 60));
    }

    @Test
    void uneQuantiteNegativeEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(0.10, 0.20, -1, 60));
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(0.10, 0.20, 40, -1));
    }

    @Test
    void uneValeurNonFinieEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(Double.NaN, 0.20, 40, 60));
        assertThrows(IllegalArgumentException.class,
                () -> new ContexteTarification(0.10, 0.20, Double.POSITIVE_INFINITY, 60));
    }
}
