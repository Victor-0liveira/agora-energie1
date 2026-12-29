package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.ParticipantMarche;
import java.util.List;

/**
 * Crée un membre de la communauté.
 */
public class CommandeMembre extends CommandeBase {

    private final ServiceCommunaute communaute;

    /**
     * Crée la commande.
     *
     * @param communaute service qui gère les membres
     */
    public CommandeMembre(ServiceCommunaute communaute) {
        super("membre", "membre <residentiel|professionnel> <id> <solde>",
                "Crée un membre avec un solde de départ.");
        this.communaute = communaute;
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 3, 3);
        double solde = lireNombre(arguments.get(2), "le solde");
        ParticipantMarche membre = communaute.creerMembre(arguments.get(0), arguments.get(1), solde);
        contexte.afficher("Membre créé : %s (%.2f EUR)", membre.getId(), membre.getSolde());
    }
}
