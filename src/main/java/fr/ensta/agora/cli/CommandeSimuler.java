package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.Transaction;
import java.util.List;

/**
 * Fait avancer la simulation d'un ou plusieurs pas de temps.
 */
public class CommandeSimuler extends CommandeBase {

    /** Nombre maximal de pas lancés par une seule commande. */
    static final int MAXIMUM_PAS = 1000;

    private final ServiceCommunaute communaute;

    /**
     * Crée la commande.
     *
     * @param communaute service qui pilote la simulation
     */
    public CommandeSimuler(ServiceCommunaute communaute) {
        super("simuler", "simuler [nombreDePas]",
                "Fait avancer la simulation (1 pas par défaut).");
        this.communaute = communaute;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 1);
        int nombre = arguments.isEmpty() ? 1 : lireNombreDePas(arguments.get(0));
        for (int i = 0; i < nombre; i++) {
            List<Transaction> transactions = communaute.avancer();
            contexte.afficher("Pas terminé, il est %s : %d transaction(s).",
                    communaute.maintenant(), transactions.size());
            for (Transaction transaction : transactions) {
                contexte.afficher("  %s", transaction);
            }
        }
    }

    private int lireNombreDePas(String texte) throws CommandeInvalideException {
        try {
            int nombre = Integer.parseInt(texte);
            if (nombre >= 1 && nombre <= MAXIMUM_PAS) {
                return nombre;
            }
        } catch (NumberFormatException e) {
            // traité ci-dessous avec le cas des valeurs hors limites
        }
        throw new CommandeInvalideException(
                "le nombre de pas doit être un entier entre 1 et " + MAXIMUM_PAS + " : " + texte);
    }
}
