package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/**
 * Affiche la liste des commandes disponibles.
 */
public class CommandeAide extends CommandeBase {

    private final Supplier<Collection<Commande>> commandes;

    /**
     * Crée la commande.
     *
     * @param commandes fournit les commandes enregistrées dans la console
     */
    public CommandeAide(Supplier<Collection<Commande>> commandes) {
        super("aide", "aide", "Affiche cette aide.");
        this.commandes = commandes;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 0);
        for (Commande commande : commandes.get()) {
            contexte.afficher("%s", commande.getUsage());
            contexte.afficher("    %s", commande.getDescription());
        }
    }
}
