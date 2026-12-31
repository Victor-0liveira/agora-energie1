package fr.agoraenergie.exception;

import java.time.LocalDateTime;

/**
 * Levée lorsqu'une opération est tentée avec un contrat qui n'est plus
 * valide.
 */
public class ContratExpireException extends AgoraEnergieException {

    private final String idContrat;
    private final LocalDateTime dateFin;

    /**
     * Crée l'exception.
     *
     * @param idContrat identifiant du contrat expiré
     * @param dateFin   date de fin de validité du contrat
     */
    public ContratExpireException(String idContrat, LocalDateTime dateFin) {
        super("Contrat " + idContrat + " expiré depuis le " + dateFin);
        this.idContrat = idContrat;
        this.dateFin = dateFin;
    }

    /**
     * @return l'identifiant du contrat expiré
     */
    public String getIdContrat() {
        return idContrat;
    }

    /**
     * @return la date de fin de validité du contrat
     */
    public LocalDateTime getDateFin() {
        return dateFin;
    }
}
