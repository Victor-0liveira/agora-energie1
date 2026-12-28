package fr.ensta.agora.exception;

/**
 * Levée lorsqu'une commande saisie dans la console est inconnue ou mal
 * formée (nombre d'arguments incorrect, valeur illisible, membre inconnu).
 */
public class CommandeInvalideException extends ExceptionMetier {

    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message explication destinée à l'utilisateur
     */
    public CommandeInvalideException(String message) {
        super(message);
    }
}
