package fr.ensta.agora.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ensta.agora.exception.OffreInvalideException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tests de la classe Offre. */
class OffreTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime MIDI = LocalDateTime.of(2026, 12, 28, 12, 0);

    private final MembreFictif alice = new MembreFictif("alice", 100);

    @Test
    void uneOffreValideConserveSesDonnees() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);

        assertEquals(TypeOffre.VENTE, offre.getType());
        assertSame(alice, offre.getAuteur());
        assertEquals(10, offre.getQuantiteInitiale(), DELTA);
        assertEquals(10, offre.getQuantiteRestante(), DELTA);
        assertEquals(0.12, offre.getPrixLimite(), DELTA);
        assertEquals(MIDI, offre.getHorodatage());
        assertTrue(offre.estActive());
        assertFalse(offre.estRetiree());
    }

    @Test
    void chaqueOffreAUnIdentifiantDifferent() throws OffreInvalideException {
        Offre premiere = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);
        Offre seconde = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);

        assertNotEquals(premiere.getId(), seconde.getId());
    }

    @Test
    void uneQuantiteNulleOuNegativeEstRefusee() {
        assertThrows(OffreInvalideException.class,
                () -> new Offre(TypeOffre.VENTE, alice, 0, 0.12, MIDI));
        assertThrows(OffreInvalideException.class,
                () -> new Offre(TypeOffre.ACHAT, alice, -5, 0.12, MIDI));
        assertThrows(OffreInvalideException.class,
                () -> new Offre(TypeOffre.ACHAT, alice, Double.NaN, 0.12, MIDI));
    }

    @Test
    void unPrixNegatifEstRefuse() {
        assertThrows(OffreInvalideException.class,
                () -> new Offre(TypeOffre.VENTE, alice, 10, -0.01, MIDI));
        assertThrows(OffreInvalideException.class,
                () -> new Offre(TypeOffre.VENTE, alice, 10, Double.POSITIVE_INFINITY, MIDI));
    }

    @Test
    void lesParametresNullsSontRefuses() {
        assertThrows(NullPointerException.class, () -> new Offre(null, alice, 10, 0.12, MIDI));
        assertThrows(NullPointerException.class,
                () -> new Offre(TypeOffre.VENTE, null, 10, 0.12, MIDI));
        assertThrows(NullPointerException.class,
                () -> new Offre(TypeOffre.VENTE, alice, 10, 0.12, null));
    }

    @Test
    void servirDiminueLaQuantiteRestante() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);

        offre.servir(4);

        assertEquals(6, offre.getQuantiteRestante(), DELTA);
        assertEquals(10, offre.getQuantiteInitiale(), DELTA);
        assertTrue(offre.estActive());
    }

    @Test
    void uneOffreEntierementServieNEstPlusActive() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);

        offre.servir(10);

        assertEquals(0, offre.getQuantiteRestante(), DELTA);
        assertFalse(offre.estActive());
    }

    @Test
    void servirPlusQueLeResteOuUneQuantiteNegativeEstRefuse() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.VENTE, alice, 10, 0.12, MIDI);

        assertThrows(IllegalArgumentException.class, () -> offre.servir(10.5));
        assertThrows(IllegalArgumentException.class, () -> offre.servir(-1));
    }

    @Test
    void uneOffreRetireeNEstPlusActive() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.ACHAT, alice, 10, 0.12, MIDI);

        offre.retirer();

        assertTrue(offre.estRetiree());
        assertFalse(offre.estActive());
    }

    @Test
    void lAffichageContientLIdentifiantEtLAuteur() throws OffreInvalideException {
        Offre offre = new Offre(TypeOffre.ACHAT, alice, 10, 0.12, MIDI);

        assertTrue(offre.toString().contains(offre.getId()));
        assertTrue(offre.toString().contains("alice"));
        assertTrue(offre.toString().contains("ACHAT"));
    }
}
