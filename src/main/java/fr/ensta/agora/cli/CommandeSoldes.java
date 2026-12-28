package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.ParticipantMarche;
import java.util.Collection;
import java.util.List;

/**
 * Affiche le solde de chaque membre de la communauté.
 */
public class CommandeSoldes extends CommandeBase {

    /** Crée la commande. */
    public CommandeSoldes() {
        super("soldes", "soldes", "Affiche le solde de chaque membre.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 0);
        Collection<? extends ParticipantMarche> membres = contexte.getAnnuaire().lister();
        if (membres.isEmpty()) {
            contexte.afficher("Aucun membre.");
        }
        for (ParticipantMarche membre : membres) {
            contexte.afficher("%s : %.2f EUR", membre.getId(), membre.getSolde());
        }
    }
}
