package fr.ensta.agora.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests de la console complète : membres, équipements, simulation, marché. */
class LanceurConsoleTest {

    private ByteArrayOutputStream tampon;
    private ConsoleAgora console;

    @BeforeEach
    void preparer() {
        tampon = new ByteArrayOutputStream();
        console = LanceurConsole.creerConsole(new PrintStream(tampon, true, StandardCharsets.UTF_8));
    }

    private String executer(String ligne) {
        tampon.reset();
        console.executerLigne(ligne);
        return tampon.toString(StandardCharsets.UTF_8);
    }

    @Test
    void laConsoleCompleteProposeQuatorzeCommandes() {
        assertEquals(14, console.getCommandes().size());
        assertTrue(executer("aide").contains("membre <residentiel|professionnel> <id> <solde>"));
    }

    @Test
    void unScenarioCompletVaDeLaCreationDesMembresAuxSoldes() {
        assertTrue(executer("membre residentiel alice 50").contains("Membre créé : alice (50,00 EUR)"));
        assertTrue(executer("membre PROFESSIONNEL bruno 200").contains("Membre créé : bruno"));
        assertTrue(executer("equipement alice solaire 3").contains("solaire 3,00 kW (production)"));
        assertTrue(executer("equipement bruno appareil 1,5").contains("appareil 1,50 kW (consommation)"));
        executer("offre vente alice 3 0,10");
        executer("offre achat bruno 3 0,20");

        String pas = executer("simuler");

        assertTrue(pas.contains("il est 2027-01-01T01:00 : 1 transaction(s)."));
        assertTrue(pas.contains("EXECUTEE"));
        String soldes = executer("soldes");
        assertTrue(soldes.contains("alice : 50,45 EUR"));
        assertTrue(soldes.contains("bruno : 199,55 EUR"));
        assertTrue(executer("historique").contains("alice vend 3,00 kWh à bruno"));
    }

    @Test
    void lesEquipementsDUnMembreSontListes() {
        executer("membre residentiel alice 50");
        assertTrue(executer("equipements alice").contains("Aucun équipement."));
        executer("equipement alice eolienne 2");
        executer("equipement alice vehicule 7");

        String liste = executer("equipements alice");

        assertTrue(liste.contains("eolienne 2,00 kW (production)"));
        assertTrue(liste.contains("vehicule 7,00 kW (consommation)"));
    }

    @Test
    void lHistoriqueDEnergieSuitLesPasDeSimulation() {
        executer("membre residentiel alice 50");
        executer("equipement alice solaire 3");
        executer("equipement alice appareil 1");
        assertTrue(executer("energie alice").contains("Aucun pas de simulation"));

        String pas = executer("simuler 2");

        assertTrue(pas.contains("2027-01-01T01:00 : 0 transaction(s)."));
        assertTrue(pas.contains("2027-01-01T02:00 : 0 transaction(s)."));
        String energie = executer("energie alice");
        assertTrue(energie.contains("2027-01-01T00:00 : production 3,00 kWh, consommation 1,00 kWh"));
        assertTrue(energie.contains("2027-01-01T01:00 : production 3,00 kWh"));
    }

    @Test
    void lesSaisiesInvalidesSontExpliquees() {
        executer("membre residentiel alice 50");

        assertTrue(executer("membre martien zed 10").contains("type de membre inconnu : martien"));
        assertTrue(executer("membre residentiel alice 10").contains("le membre alice existe déjà"));
        assertTrue(executer("membre residentiel zoe -5").contains("solde de départ ne peut pas être négatif"));
        assertTrue(executer("membre residentiel zoe beaucoup").contains("n'est pas un nombre valide"));
        assertTrue(executer("equipement zoe solaire 3").contains("membre inconnu : zoe"));
        assertTrue(executer("equipement alice turbine 3").contains("type d'équipement inconnu : turbine"));
        assertTrue(executer("equipement alice solaire 0").contains("strictement positive"));
        assertTrue(executer("equipement alice solaire fort").contains("n'est pas un nombre valide"));
        assertTrue(executer("equipements zoe").contains("membre inconnu : zoe"));
        assertTrue(executer("energie zoe").contains("membre inconnu : zoe"));
        assertTrue(executer("simuler 0").contains("entier entre 1 et 1000"));
        assertTrue(executer("simuler 1001").contains("entier entre 1 et 1000"));
        assertTrue(executer("simuler vite").contains("entier entre 1 et 1000"));
    }

    @Test
    void leNombreDArgumentsEstVerifie() {
        for (String ligne : List.of("membre residentiel alice", "equipement alice solaire",
                "equipements", "energie", "simuler 1 2")) {
            assertTrue(executer(ligne).contains("nombre d'arguments incorrect"), ligne);
        }
    }

    @Test
    void lancerLitLEntreeJusquAQuitter() throws IOException {
        InputStream entree = new ByteArrayInputStream(
                "membre residentiel alice 50\nquitter\nsoldes\n".getBytes(StandardCharsets.UTF_8));

        LanceurConsole.lancer(entree, new PrintStream(tampon, true, StandardCharsets.UTF_8),
                StandardCharsets.UTF_8);

        String sortie = tampon.toString(StandardCharsets.UTF_8);
        assertTrue(sortie.contains("Membre créé : alice"));
        assertTrue(sortie.contains("Au revoir."));
        assertFalse(sortie.contains("alice : 50,00 EUR"));
    }

    @Test
    void mainUtiliseLEntreeEtLaSortieStandard() throws IOException {
        InputStream entreeOrigine = System.in;
        PrintStream sortieOrigine = System.out;
        try {
            System.setIn(new ByteArrayInputStream("quitter\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(tampon, true, StandardCharsets.UTF_8));

            LanceurConsole.main(new String[0]);
        } finally {
            System.setIn(entreeOrigine);
            System.setOut(sortieOrigine);
        }

        String sortie = tampon.toString(StandardCharsets.UTF_8);
        assertTrue(sortie.contains("AGORA-ÉNERGIE"));
        assertTrue(sortie.contains("Au revoir."));
    }
}
