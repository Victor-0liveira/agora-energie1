package fr.ensta.agora.exception;

import java.util.Locale;

/**
 * Levée lorsqu'un flux d'énergie dépasse la capacité de transit de la zone
 * réseau (transformateur local).
 */
public class CapaciteReseauDepasseeException extends ExceptionMetier {

    private static final long serialVersionUID = 1L;

    /** Flux demandé, en kWh. */
    private final double fluxDemande;

    /** Capacité encore disponible sur le réseau, en kWh. */
    private final double capaciteDisponible;

    /**
     * Crée l'exception.
     *
     * @param fluxDemande        flux demandé, en kWh
     * @param capaciteDisponible capacité encore disponible, en kWh
     */
    public CapaciteReseauDepasseeException(double fluxDemande, double capaciteDisponible) {
        super(String.format(Locale.FRANCE, "Capacité réseau dépassée : %.2f kWh demandés pour %.2f kWh disponibles",
                fluxDemande, capaciteDisponible));
        this.fluxDemande = fluxDemande;
        this.capaciteDisponible = capaciteDisponible;
    }

    /**
     * Retourne le flux demandé.
     *
     * @return le flux demandé, en kWh
     */
    public double getFluxDemande() {
        return fluxDemande;
    }

    /**
     * Retourne la capacité disponible.
     *
     * @return la capacité disponible, en kWh
     */
    public double getCapaciteDisponible() {
        return capaciteDisponible;
    }

    /**
     * Calcule la quantité d'énergie en trop.
     *
     * @return le dépassement, en kWh
     */
    public double getDepassement() {
        return fluxDemande - capaciteDisponible;
    }
}
