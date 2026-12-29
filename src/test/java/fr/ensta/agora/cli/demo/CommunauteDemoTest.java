package fr.ensta.agora.cli.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.SoldeInsuffisantException;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.ParticipantMarche;
import fr.ensta.agora.marche.tarification.TarificationEnchere;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests de la communauté provisoire utilisée par la console. */
class CommunauteDemoTest {

    private static final double DELTA = 1e-9;
    private static final LocalDateTime DEBUT = LocalDateTime.of(2027, 1, 1, 0, 0);

    private MarcheEnergie marche;
    private CommunauteDemo communaute;

    @BeforeEach
    void preparer() {
        marche = new MarcheEnergie(new TarificationEnchere(), (v, a, q) -> { });
        communaute = new CommunauteDemo(marche, DEBUT, Duration.ofMinutes(30));
    }

    @Test
    void unMembreCreeEstRetrouveDansLAnnuaire() throws CommandeInvalideException {
        ParticipantMarche alice = communaute.creerMembre("Residentiel", "alice", 50);

        assertSame(alice, communaute.trouver("alice").orElseThrow());
        assertEquals(1, communaute.lister().size());
        assertEquals("residentiel", ((MembreDemo) alice).getType());
        assertTrue(communaute.trouver("zoe").isEmpty());
    }

    @Test
    void unMembrePaieEtEncaisse() throws Exception {
        ParticipantMarche alice = communaute.creerMembre("residentiel", "alice", 50);

        alice.crediter(10);
        alice.debiter(25);

        assertEquals(35, alice.getSolde(), DELTA);
        SoldeInsuffisantException e =
                assertThrows(SoldeInsuffisantException.class, () -> alice.debiter(40));
        assertEquals(5, e.getMontantManquant(), DELTA);
        assertEquals(35, alice.getSolde(), DELTA);
    }

    @Test
    void lePasDeTempsRegleLHorlogeEtLEnergie() throws CommandeInvalideException {
        communaute.creerMembre("residentiel", "alice", 50);
        communaute.ajouterEquipement("alice", "solaire", 4);

        communaute.avancer();

        assertEquals(DEBUT.plusMinutes(30), communaute.maintenant());
        assertTrue(communaute.historiqueEnergie("alice").get(0).contains("production 2,00 kWh"));
    }

    @Test
    void lesParametresDeConstructionSontVerifies() {
        assertThrows(NullPointerException.class,
                () -> new CommunauteDemo(null, DEBUT, Duration.ofHours(1)));
        assertThrows(NullPointerException.class,
                () -> new CommunauteDemo(marche, null, Duration.ofHours(1)));
        assertThrows(NullPointerException.class, () -> new CommunauteDemo(marche, DEBUT, null));
        assertThrows(IllegalArgumentException.class,
                () -> new CommunauteDemo(marche, DEBUT, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new CommunauteDemo(marche, DEBUT, Duration.ofHours(-1)));
    }
}
