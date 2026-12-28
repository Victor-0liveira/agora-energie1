package fr.ensta.agora.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ensta.agora.exception.CapaciteReseauDepasseeException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.exception.SoldeInsuffisantException;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.ParticipantMarche;
import fr.ensta.agora.marche.StatutTransaction;
import fr.ensta.agora.marche.tarification.TarificationEnchere;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests de la console et de ses commandes. */
class ConsoleAgoraTest {

    private static final LocalDateTime MIDI = LocalDateTime.of(2026, 12, 28, 12, 0);

    /** Membre minimal pour les tests. */
    private static final class Membre implements ParticipantMarche {
        private final String id;
        private double solde;

        Membre(String id, double solde) {
            this.id = id;
            this.solde = solde;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public double getSolde() {
            return solde;
        }

        @Override
        public void debiter(double montant) throws SoldeInsuffisantException {
            if (montant > solde) {
                throw new SoldeInsuffisantException(solde, montant);
            }
            solde -= montant;
        }

        @Override
        public void crediter(double montant) {
            solde += montant;
        }
    }

    /** Annuaire en mémoire pour les tests. */
    private static final class Annuaire implements AnnuaireMembres {
        private final Map<String, Membre> membres = new LinkedHashMap<>();

        void ajouter(Membre membre) {
            membres.put(membre.getId(), membre);
        }

        @Override
        public Optional<ParticipantMarche> trouver(String id) {
            return Optional.ofNullable(membres.get(id));
        }

        @Override
        public Collection<? extends ParticipantMarche> lister() {
            return new ArrayList<>(membres.values());
        }
    }

    private ByteArrayOutputStream tampon;
    private Annuaire annuaire;
    private MarcheEnergie marche;
    private ContexteCli contexte;
    private ConsoleAgora console;

    @BeforeEach
    void preparer() {
        tampon = new ByteArrayOutputStream();
        annuaire = new Annuaire();
        annuaire.ajouter(new Membre("alice", 100));
        annuaire.ajouter(new Membre("bruno", 100));
        marche = new MarcheEnergie(new TarificationEnchere(), (vendeur, acheteur, quantite) -> { });
        contexte = new ContexteCli(marche, annuaire, () -> MIDI,
                new PrintStream(tampon, true, StandardCharsets.UTF_8));
        console = new ConsoleAgora(contexte);
    }

    private String sortie() {
        return tampon.toString(StandardCharsets.UTF_8);
    }

    private String executer(String ligne) {
        tampon.reset();
        console.executerLigne(ligne);
        return sortie();
    }

    // --- Boucle et aiguillage ---

    @Test
    void uneLigneVideNeFaitRien() {
        assertTrue(console.executerLigne("   "));
        assertEquals("", sortie());
    }

    @Test
    void uneCommandeInconnueEstSignalee() {
        assertTrue(executer("danser").contains("Commande inconnue : danser"));
    }

    @Test
    void leNomDeLaCommandeNEstPasSensibleALaCasse() {
        assertTrue(executer("SOLDES").contains("alice"));
    }

    @Test
    void quitterArreteLaConsole() {
        assertFalse(console.executerLigne("quitter"));
        assertTrue(sortie().contains("Au revoir"));
        assertTrue(contexte.isArretDemande());
    }

    @Test
    void lancerLitLesLignesJusquAQuitter() throws IOException {
        BufferedReader entree = new BufferedReader(new StringReader("soldes\nquitter\ncarnet\n"));

        console.lancer(entree);

        assertTrue(sortie().contains("AGORA-ÉNERGIE"));
        assertTrue(sortie().contains("alice"));
        assertFalse(sortie().contains("Ventes"));
    }

    @Test
    void lancerSArreteALaFinDeLEntree() throws IOException {
        console.lancer(new BufferedReader(new StringReader("soldes\n")));

        assertTrue(sortie().contains("bruno"));
        assertFalse(contexte.isArretDemande());
    }

    @Test
    void lAideListeToutesLesCommandes() {
        String aide = executer("aide");

        for (Commande commande : console.getCommandes()) {
            assertTrue(aide.contains(commande.getUsage()));
            assertTrue(aide.contains(commande.getDescription()));
        }
        assertEquals(9, console.getCommandes().size());
    }

    @Test
    void onPeutEnregistrerUneNouvelleCommande() {
        console.enregistrer(new CommandeBase("bonjour", "bonjour", "Salue.") {
            @Override
            public void executer(List<String> arguments, ContexteCli c) {
                c.afficher("Bonjour !");
            }
        });

        assertTrue(executer("bonjour").contains("Bonjour !"));
        assertEquals(10, console.getCommandes().size());
    }

    @Test
    void uneErreurMetierQuelconqueEstAfficheeSansArreterLaConsole() {
        console.enregistrer(new CommandeBase("panne", "panne", "Échoue.") {
            @Override
            public void executer(List<String> arguments, ContexteCli c) throws ExceptionMetier {
                throw new CapaciteReseauDepasseeException(50, 30);
            }
        });

        assertTrue(console.executerLigne("panne"));
        assertTrue(sortie().contains("Erreur : Capacité réseau dépassée"));
    }

    @Test
    void lesArgumentsEnTropSontRefuses() {
        for (String ligne : List.of("soldes x", "carnet x", "apparier x", "aide x", "quitter x",
                "historique a b", "retirer", "offre vente alice 10")) {
            String resultat = executer(ligne);
            assertTrue(resultat.contains("Commande invalide"), ligne);
            assertTrue(resultat.contains("Usage : "), ligne);
        }
        assertFalse(contexte.isArretDemande());
    }

    // --- Soldes ---

    @Test
    void soldesAfficheChaqueMembre() {
        String resultat = executer("soldes");

        assertTrue(resultat.contains("alice : 100,00 EUR"));
        assertTrue(resultat.contains("bruno : 100,00 EUR"));
    }

    @Test
    void soldesSignaleUneCommunauteVide() {
        ContexteCli vide = new ContexteCli(marche, new Annuaire(), () -> MIDI,
                new PrintStream(tampon, true, StandardCharsets.UTF_8));

        new ConsoleAgora(vide).executerLigne("soldes");

        assertTrue(sortie().contains("Aucun membre."));
    }

    // --- Offres et carnet ---

    @Test
    void offreDeposeUneVenteEtUnAchat() {
        assertTrue(executer("offre vente alice 10 0,10").contains("Offre déposée"));
        assertTrue(executer("offre ACHAT bruno 4 0.20").contains("Offre déposée"));

        assertEquals(1, marche.getOffresVente().size());
        assertEquals(1, marche.getOffresAchat().size());
        assertSame(annuaire.trouver("alice").orElseThrow(),
                marche.getOffresVente().get(0).getAuteur());
        assertEquals(MIDI, marche.getOffresVente().get(0).getHorodatage());
        assertEquals(0.10, marche.getOffresVente().get(0).getPrixLimite(), 1e-9);
    }

    @Test
    void offreRefuseLesSaisiesInvalides() {
        assertTrue(executer("offre troc alice 10 0.10").contains("le type doit être vente ou achat"));
        assertTrue(executer("offre vente zoe 10 0.10").contains("membre inconnu : zoe"));
        assertTrue(executer("offre vente alice dix 0.10").contains("n'est pas un nombre valide"));
        assertTrue(executer("offre vente alice 10 NaN").contains("n'est pas un nombre valide"));
        assertTrue(marche.getOffresVente().isEmpty());
    }

    @Test
    void uneOffreRefuseeParLesReglesMetierEstExpliquee() {
        String resultat = executer("offre vente alice 0 0.10");

        assertTrue(resultat.contains("Offre refusée : la quantité doit être strictement positive"));
    }

    @Test
    void carnetAfficheLesOffresEtLesVolumes() {
        assertTrue(executer("carnet").contains("(aucune)"));
        executer("offre vente alice 10 0.10");
        executer("offre achat bruno 4 0.05");

        String resultat = executer("carnet");

        assertTrue(resultat.contains("Ventes (10,00 kWh)"));
        assertTrue(resultat.contains("Achats (4,00 kWh)"));
        assertTrue(resultat.contains("alice"));
        assertTrue(resultat.contains("bruno"));
    }

    @Test
    void retirerEnleveLOffreDuCarnet() {
        executer("offre vente alice 10 0.10");
        String id = marche.getOffresVente().get(0).getId();

        assertTrue(executer("retirer " + id).contains("retirée"));
        assertTrue(marche.getOffresVente().isEmpty());
        assertTrue(executer("retirer " + id).contains("Offre refusée : aucune offre " + id));
    }

    // --- Appariement et historique ---

    @Test
    void apparierExecuteLesEchangesEtMetAJourLesSoldes() {
        executer("offre vente alice 10 0.10");
        executer("offre achat bruno 10 0.20");

        String resultat = executer("apparier");

        assertTrue(resultat.contains("EXECUTEE"));
        assertTrue(executer("soldes").contains("alice : 101,50 EUR"));
        assertTrue(executer("soldes").contains("bruno : 98,50 EUR"));
    }

    @Test
    void apparierSignaleQuandRienNEstPossible() {
        assertTrue(executer("apparier").contains("Aucun échange possible."));
    }

    @Test
    void historiqueAfficheEtFiltreLesTransactions() {
        assertTrue(executer("historique").contains("Aucune transaction."));
        executer("offre vente alice 10 0.10");
        executer("offre achat bruno 10 0.20");
        executer("apparier");

        assertTrue(executer("historique").contains("EXECUTEE"));
        assertTrue(executer("historique executee").contains("alice"));
        assertTrue(executer("historique annulee").contains("Aucune transaction."));
        assertTrue(executer("historique bizarre").contains("statut inconnu : bizarre"));
        assertEquals(1, marche.getTransactions(StatutTransaction.EXECUTEE).size());
    }

    // --- Stratégie ---

    @Test
    void strategieAfficheLaStrategieEnCours() {
        assertTrue(executer("strategie").contains("Enchère"));
    }

    @Test
    void strategieChangeLaTarification() {
        assertTrue(executer("strategie fixe 0,15").contains("Prix fixe communautaire"));
        assertTrue(executer("strategie dynamique 0.15 0.05 0.30 0.5")
                .contains("Tarification dynamique"));
        assertTrue(executer("strategie ENCHERE").contains("Enchère"));
        assertEquals("Enchère", marche.getStrategie().getNom());
    }

    @Test
    void strategieRefuseLesSaisiesInvalides() {
        assertTrue(executer("strategie gratuite").contains("stratégie inconnue : gratuite"));
        assertTrue(executer("strategie fixe").contains("nombre d'arguments incorrect"));
        assertTrue(executer("strategie enchere 3").contains("nombre d'arguments incorrect"));
        assertTrue(executer("strategie dynamique 0.15").contains("nombre d'arguments incorrect"));
        assertTrue(executer("strategie fixe -1").contains("Commande invalide"));
        assertTrue(executer("strategie dynamique 0.15 0.20 0.30 0.5")
                .contains("prixPlancher <= prixBase <= prixPlafond"));
        assertEquals("Enchère", marche.getStrategie().getNom());
    }

    // --- Contexte ---

    @Test
    void leContexteRefuseLesParametresNuls() {
        PrintStream flux = new PrintStream(tampon, true, StandardCharsets.UTF_8);

        assertThrows(NullPointerException.class,
                () -> new ContexteCli(null, annuaire, () -> MIDI, flux));
        assertThrows(NullPointerException.class,
                () -> new ContexteCli(marche, null, () -> MIDI, flux));
        assertThrows(NullPointerException.class,
                () -> new ContexteCli(marche, annuaire, null, flux));
        assertThrows(NullPointerException.class,
                () -> new ContexteCli(marche, annuaire, () -> MIDI, null));
        assertThrows(NullPointerException.class, () -> new ConsoleAgora(null));
    }

    @Test
    void leContexteDonneAccesAuMarcheAuxMembresEtALHeure() {
        assertSame(marche, contexte.getMarche());
        assertSame(annuaire, contexte.getAnnuaire());
        assertEquals(MIDI, contexte.maintenant());
    }
}
