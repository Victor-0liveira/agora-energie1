package fr.ensta.agora.exception;

/**
 * Levée lorsqu'une offre de vente ou une demande d'achat ne respecte pas les
 * règles du marché (quantité nulle, prix négatif, offre déjà retirée, etc.).
 */
public class OffreInvalideException extends ExceptionMetier {

    private static final long serialVersionUID = 1L;

    /** Raison pour laquelle l'offre est refusée. */
    private final String motif;

    /**
     * Crée l'exception.
     *
     * @param motif raison pour laquelle l'offre est refusée
     */
    public OffreInvalideException(String motif) {
        super("Offre invalide : " + motif);
        this.motif = motif;
    }

    /**
     * Retourne la raison du refus.
     *
     * @return le motif du refus
     */
    public String getMotif() {
        return motif;
    }
}
