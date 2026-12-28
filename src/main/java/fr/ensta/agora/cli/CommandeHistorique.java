package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.StatutTransaction;
import fr.ensta.agora.marche.Transaction;
import java.util.List;
import java.util.Locale;

/**
 * Affiche l'historique des transactions, avec un filtre optionnel sur le
 * statut.
 */
public class CommandeHistorique extends CommandeBase {

    /** Crée la commande. */
    public CommandeHistorique() {
        super("historique", "historique [statut]",
                "Affiche les transactions, éventuellement pour un seul statut.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 1);
        List<Transaction> transactions = arguments.isEmpty()
                ? contexte.getMarche().getHistorique()
                : contexte.getMarche().getTransactions(lireStatut(arguments.get(0)));
        if (transactions.isEmpty()) {
            contexte.afficher("Aucune transaction.");
        }
        for (Transaction transaction : transactions) {
            contexte.afficher("%s", transaction);
        }
    }

    private StatutTransaction lireStatut(String texte) throws CommandeInvalideException {
        try {
            return StatutTransaction.valueOf(texte.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new CommandeInvalideException("statut inconnu : " + texte);
        }
    }
}
