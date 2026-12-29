package fr.ensta.agora.cli;

import fr.ensta.agora.cli.demo.CommunauteDemo;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.tarification.TarificationEnchere;
import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Point d'entrée de l'interface console.
 *
 * <p>Assemble le marché, la communauté et la console, puis lit les commandes
 * sur l'entrée standard.</p>
 */
public final class LanceurConsole {

    private static final LocalDateTime DEBUT = LocalDateTime.of(2027, 1, 1, 0, 0);

    private LanceurConsole() {
    }

    /**
     * Lance la console sur l'entrée et la sortie standard.
     *
     * <p>Le jeu de caractères du terminal est utilisé quand il est connu,
     * pour que les accents s'affichent correctement ; sinon UTF-8.</p>
     *
     * @param arguments arguments de la ligne de commande (ignorés)
     * @throws IOException si la lecture de l'entrée échoue
     */
    public static void main(String[] arguments) throws IOException {
        Charset jeu = Optional.ofNullable(System.console()).map(Console::charset)
                .orElse(StandardCharsets.UTF_8);
        lancer(System.in, new PrintStream(System.out, true, jeu), jeu);
    }

    /**
     * Lance la console sur une entrée et une sortie données.
     *
     * @param entree source des commandes
     * @param sortie flux d'affichage
     * @param jeu    jeu de caractères utilisé pour lire l'entrée
     * @throws IOException si la lecture de l'entrée échoue
     */
    public static void lancer(InputStream entree, PrintStream sortie, Charset jeu)
            throws IOException {
        creerConsole(sortie).lancer(new BufferedReader(new InputStreamReader(entree, jeu)));
    }

    /**
     * Assemble une console complète : commandes du marché, des membres, des
     * équipements et de la simulation.
     *
     * @param sortie flux d'affichage
     * @return la console prête à lire des commandes
     */
    public static ConsoleAgora creerConsole(PrintStream sortie) {
        MarcheEnergie marche = new MarcheEnergie(new TarificationEnchere(),
                (vendeur, acheteur, quantite) -> { });
        ServiceCommunaute communaute = new CommunauteDemo(marche, DEBUT, Duration.ofHours(1));
        ConsoleAgora console = new ConsoleAgora(
                new ContexteCli(marche, communaute, communaute::maintenant, sortie));
        console.enregistrer(new CommandeMembre(communaute));
        console.enregistrer(new CommandeEquipement(communaute));
        console.enregistrer(new CommandeEquipements(communaute));
        console.enregistrer(new CommandeSimuler(communaute));
        console.enregistrer(new CommandeEnergie(communaute));
        return console;
    }
}
