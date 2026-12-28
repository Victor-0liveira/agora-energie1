package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.List;

/**
 * Ferme la console.
 */
public class CommandeQuitter extends CommandeBase {

    /** Crée la commande. */
    public CommandeQuitter() {
        super("quitter", "quitter", "Ferme la console.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 0);
        contexte.demanderArret();
        contexte.afficher("Au revoir.");
    }
}
