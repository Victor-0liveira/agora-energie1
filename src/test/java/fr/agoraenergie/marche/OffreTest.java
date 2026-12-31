package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;


class OffreTest {
    private final LocalDateTime date = LocalDateTime.of(2027, 1, 1, 12, 0);
    private final Offre offre = new Offre(null, TypeOffre.VENTE, 5.0, 0.20, date);

    @Test
    void conserveLesValeursDuConstructeur() {
        assertNull(offre.getEmetteur());
        assertEquals(TypeOffre.VENTE, offre.getType());
        assertEquals(5.0, offre.getQuantite());
        assertEquals(0.20, offre.getPrixUnitaire());
        assertEquals(date, offre.getHorodatage());
    }

    @Test
    void chaqueOffreAUnIdentifiantDifferent() {
        Offre autre = new Offre(null, TypeOffre.VENTE, 5.0, 0.20, date);

        assertNotEquals(offre.getId(), autre.getId());
    }
}
