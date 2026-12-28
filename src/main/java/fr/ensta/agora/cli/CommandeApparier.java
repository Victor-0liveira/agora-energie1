package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.Transaction;
import java.util.List;

/**
 * Lance l'appariement des offres et affiche les transactions obtenues.
 */
public class CommandeApparier extends CommandeBase {

    /** Crée la commande. */
    public CommandeApparier() {
        super("apparier", "apparier", "Rapproche les ventes et les achats compatibles.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 0);
        List<Transaction> transactions = contexte.getMarche().apparier(contexte.maintenant());
        if (transactions.isEmpty()) {
            contexte.afficher("Aucun échange possible.");
        }
        for (Transaction transaction : transactions) {
            contexte.afficher("%s", transaction);
        }
    }
}
