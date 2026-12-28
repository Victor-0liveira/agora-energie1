package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.tarification.PrixFixeCommunautaire;
import fr.ensta.agora.marche.tarification.StrategieTarification;
import fr.ensta.agora.marche.tarification.TarificationDynamique;
import fr.ensta.agora.marche.tarification.TarificationEnchere;
import java.util.List;
import java.util.Locale;

/**
 * Affiche ou change la stratégie de tarification du marché.
 */
public class CommandeStrategie extends CommandeBase {

    /** Crée la commande. */
    public CommandeStrategie() {
        super("strategie",
                "strategie [fixe <prix> | enchere | dynamique <base> <plancher> <plafond> <sensibilite>]",
                "Affiche ou change la stratégie de tarification.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        if (!arguments.isEmpty()) {
            contexte.getMarche().setStrategie(creerStrategie(arguments));
        }
        contexte.afficher("Stratégie de tarification : %s",
                contexte.getMarche().getStrategie().getNom());
    }

    private StrategieTarification creerStrategie(List<String> arguments)
            throws CommandeInvalideException {
        String type = arguments.get(0).toLowerCase(Locale.ROOT);
        try {
            switch (type) {
                case "fixe":
                    verifierNombreArguments(arguments, 2, 2);
                    return new PrixFixeCommunautaire(lireNombre(arguments.get(1), "le prix"));
                case "enchere":
                    verifierNombreArguments(arguments, 1, 1);
                    return new TarificationEnchere();
                case "dynamique":
                    verifierNombreArguments(arguments, 5, 5);
                    return new TarificationDynamique(
                            lireNombre(arguments.get(1), "le prix de base"),
                            lireNombre(arguments.get(2), "le prix plancher"),
                            lireNombre(arguments.get(3), "le prix plafond"),
                            lireNombre(arguments.get(4), "la sensibilité"));
                default:
                    throw new CommandeInvalideException("stratégie inconnue : " + type);
            }
        } catch (IllegalArgumentException e) {
            throw new CommandeInvalideException(e.getMessage());
        }
    }
}
