package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.Offre;
import fr.ensta.agora.marche.ParticipantMarche;
import fr.ensta.agora.marche.TypeOffre;
import java.util.List;

/**
 * Dépose une offre de vente ou une demande d'achat sur le marché.
 */
public class CommandeOffre extends CommandeBase {

    /** Crée la commande. */
    public CommandeOffre() {
        super("offre", "offre <vente|achat> <membre> <kWh> <prix>",
                "Dépose une offre de vente ou une demande d'achat.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 4, 4);
        TypeOffre type = lireType(arguments.get(0));
        ParticipantMarche membre = contexte.membre(arguments.get(1));
        double quantite = lireNombre(arguments.get(2), "la quantité");
        double prix = lireNombre(arguments.get(3), "le prix");

        Offre offre = new Offre(type, membre, quantite, prix, contexte.maintenant());
        contexte.getMarche().deposerOffre(offre);
        contexte.afficher("Offre déposée : %s", offre);
    }

    private TypeOffre lireType(String texte)
            throws CommandeInvalideException {
        if (texte.equalsIgnoreCase("vente")) {
            return TypeOffre.VENTE;
        }
        if (texte.equalsIgnoreCase("achat")) {
            return TypeOffre.ACHAT;
        }
        throw new CommandeInvalideException(
                "le type doit être vente ou achat : " + texte);
    }
}
