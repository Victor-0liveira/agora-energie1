package fr.ensta.agora.exception;

import java.util.Locale;

/**
 * Levée lorsqu'un membre n'a pas un solde suffisant pour payer une opération.
 */
public class SoldeInsuffisantException extends ExceptionMetier {

    private static final long serialVersionUID = 1L;

    /** Solde dont le membre dispose réellement, en euros. */
    private final double soldeDisponible;

    /** Montant nécessaire pour réaliser l'opération, en euros. */
    private final double montantRequis;

    /**
     * Crée l'exception.
     *
     * @param soldeDisponible solde dont le membre dispose, en euros
     * @param montantRequis   montant nécessaire pour l'opération, en euros
     */
    public SoldeInsuffisantException(double soldeDisponible, double montantRequis) {
        super(String.format(Locale.FRANCE, "Solde insuffisant : %.2f EUR disponibles pour %.2f EUR requis",
                soldeDisponible, montantRequis));
        this.soldeDisponible = soldeDisponible;
        this.montantRequis = montantRequis;
    }

    /**
     * Retourne le solde disponible.
     *
     * @return le solde disponible, en euros
     */
    public double getSoldeDisponible() {
        return soldeDisponible;
    }

    /**
     * Retourne le montant requis.
     *
     * @return le montant requis, en euros
     */
    public double getMontantRequis() {
        return montantRequis;
    }

    /**
     * Calcule la somme qui manque au membre.
     *
     * @return la différence entre le montant requis et le solde, en euros
     */
    public double getMontantManquant() {
        return montantRequis - soldeDisponible;
    }
}
