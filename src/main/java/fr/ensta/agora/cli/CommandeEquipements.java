package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.List;

/**
 * Affiche les équipements d'un membre.
 */
public class CommandeEquipements extends CommandeBase {

    private final ServiceCommunaute communaute;

    /**
     * Crée la commande.
     *
     * @param communaute service qui gère les équipements
     */
    public CommandeEquipements(ServiceCommunaute communaute) {
        super("equipements", "equipements <membre>", "Affiche les équipements d'un membre.");
        this.communaute = communaute;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 1, 1);
        List<String> descriptions = communaute.decrireEquipements(arguments.get(0));
        if (descriptions.isEmpty()) {
            contexte.afficher("Aucun équipement.");
        }
        for (String description : descriptions) {
            contexte.afficher("%s", description);
        }
    }
}
