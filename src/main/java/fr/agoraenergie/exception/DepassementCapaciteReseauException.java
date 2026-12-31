// TODO : Luis, compléter ce fichier

package fr.agoraenergie.exception;

/** Le flux demandé dépasse la capacité du réseau. */
public class DepassementCapaciteReseauException extends AgoraEnergieException {

    private final double fluxDemande;
    private final double capaciteMax;

    public DepassementCapaciteReseauException(double fluxDemande, double capaciteMax) {
        super("Capacité dépassée : " + fluxDemande + " > " + capaciteMax);
        this.fluxDemande = fluxDemande;
        this.capaciteMax = capaciteMax;
    }

    public double getFluxDemande() {
        return fluxDemande;
    }
}