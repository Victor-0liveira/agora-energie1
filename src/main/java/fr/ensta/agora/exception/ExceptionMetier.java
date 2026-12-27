package fr.ensta.agora.exception;

/**
 * Classe mère de toutes les exceptions métier d'AGORA-ÉNERGIE.
 *
 * <p>Les exceptions métier sont <em>vérifiées</em> : elles représentent des
 * situations prévues par les règles de la communauté (offre refusée, solde
 * insuffisant, etc.) que l'appelant doit traiter explicitement.</p>
 */
public abstract class ExceptionMetier extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crée une exception métier.
     *
     * @param message description lisible du problème
     */
    protected ExceptionMetier(String message) {
        super(message);
    }
}
