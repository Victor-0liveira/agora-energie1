package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.List;

/**
 * Ajoute un équipement à un membre.
 */
public class CommandeEquipement extends CommandeBase {

    private final ServiceCommunaute communaute;

    /**
     * Crée la commande.
     *
     * @param communaute service qui gère les équipements
     */
    public CommandeEquipement(ServiceCommunaute communaute) {
        super("equipement", "equipement <membre> <type> <puissanceKW>",
                "Ajoute un équipement à un membre.");
        this.communaute = communaute;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 3, 3);
        double puissance = lireNombre(arguments.get(2), "la puissance");
        String description = communaute.ajouterEquipement(arguments.get(0), arguments.get(1),
                puissance);
        contexte.afficher("Équipement ajouté : %s", description);
    }
}
