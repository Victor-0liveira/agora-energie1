package fr.agoraenergie.marche;

import static org.junit.jupiter.api.Assertions.*;

import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.modele.membre.MembreCommunaute;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class MarcheEnergieTest {
    private final LocalDateTime date = LocalDateTime.of(2027, 1, 1, 12, 0);
    private final MarcheEnergie marche = new MarcheEnergie((v, a, r) -> 0.20, new ZoneReseau(100));
    private final MembreCommunaute a = new MembreCommunaute() { };
    private final MembreCommunaute b = new MembreCommunaute() { };

    @Test
    void apparie() throws Exception {
        b.crediter(10);
        marche.proposerOffre(new Offre(a, TypeOffre.VENTE, 10, 0.15, date));
        marche.proposerOffre(new Offre(b, TypeOffre.ACHAT, 4, 0.25, date));
        var t = marche.apparier(date);
        assertEquals(1, t.size());
        assertEquals(StatutTransaction.EXECUTEE, t.get(0).getStatut());
        assertEquals(0.8, a.getSolde(), 1e-9);
    }

    @Test
    void annuleSansSolde() throws Exception {
        marche.proposerOffre(new Offre(a, TypeOffre.VENTE, 10, 0.15, date));
        Offre achat = new Offre(b, TypeOffre.ACHAT, 4, 0.25, date);
        marche.proposerOffre(achat);
        assertEquals(StatutTransaction.ANNULEE, marche.accepterOffre(achat).getStatut());
    }

    @Test
    void refuse() {
        assertThrows(OffreInvalideException.class,
                () -> marche.proposerOffre(new Offre(a, TypeOffre.VENTE, -1, 0.15, date)));
    }
}