package fr.ensta.agora.exception;

import java.time.LocalDateTime;

/**
 * Levée lorsqu'une opération est tentée avec un contrat arrivé à expiration.
 */
public class ContratExpireException extends ExceptionMetier {

    private static final long serialVersionUID = 1L;

    /** Identifiant du contrat expiré. */
    private final String idContrat;

    /** Date de fin de validité du contrat. */
    private final LocalDateTime dateExpiration;

    /**
     * Crée l'exception.
     *
     * @param idContrat      identifiant du contrat expiré
     * @param dateExpiration date de fin de validité du contrat
     */
    public ContratExpireException(String idContrat, LocalDateTime dateExpiration) {
        super("Contrat " + idContrat + " expiré depuis le " + dateExpiration);
        this.idContrat = idContrat;
        this.dateExpiration = dateExpiration;
    }

    /**
     * Retourne l'identifiant du contrat.
     *
     * @return l'identifiant du contrat expiré
     */
    public String getIdContrat() {
        return idContrat;
    }

    /**
     * Retourne la date d'expiration.
     *
     * @return la date de fin de validité du contrat
     */
    public LocalDateTime getDateExpiration() {
        return dateExpiration;
    }
}
