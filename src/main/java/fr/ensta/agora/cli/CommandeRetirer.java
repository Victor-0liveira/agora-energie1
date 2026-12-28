package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.exception.OffreInvalideException;
import fr.ensta.agora.marche.Offre;
import java.util.List;

/**
 * Retire une offre du carnet d'ordres.
 */
public class CommandeRetirer extends CommandeBase {

    /** Crée la commande. */
    public CommandeRetirer() {
        super("retirer", "retirer <idOffre>", "Retire une offre du carnet d'ordres.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 1, 1);
        String id = arguments.get(0);
        Offre offre = contexte.getMarche().trouverOffre(id).orElseThrow(
                () -> new OffreInvalideException("aucune offre " + id + " dans le carnet"));
        contexte.getMarche().retirerOffre(offre);
        contexte.afficher("Offre %s retirée.", id);
    }
}
