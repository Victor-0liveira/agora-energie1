package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.List;

/**
 * Affiche l'historique de production et de consommation d'un membre.
 */
public class CommandeEnergie extends CommandeBase {

    private final ServiceCommunaute communaute;

    /**
     * Crée la commande.
     *
     * @param communaute service qui conserve les historiques
     */
    public CommandeEnergie(ServiceCommunaute communaute) {
        super("energie", "energie <membre>",
                "Affiche l'historique de production et de consommation d'un membre.");
        this.communaute = communaute;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 1, 1);
        List<String> lignes = communaute.historiqueEnergie(arguments.get(0));
        if (lignes.isEmpty()) {
            contexte.afficher("Aucun pas de simulation pour ce membre.");
        }
        for (String ligne : lignes) {
            contexte.afficher("%s", ligne);
        }
    }
}
