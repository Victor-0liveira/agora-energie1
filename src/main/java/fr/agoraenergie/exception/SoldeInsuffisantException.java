// TODO : Rania, compléter ce fichier

package fr.agoraenergie.exception;

/** Le membre n'a pas assez d'argent. */
public class SoldeInsuffisantException extends AgoraEnergieException {

    private final double montantDemande;
    private final double soldeDisponible;

    public SoldeInsuffisantException(double montantDemande, double soldeDisponible) {
        super("Solde insuffisant : " + montantDemande + " > " + soldeDisponible);
        this.montantDemande = montantDemande;
        this.soldeDisponible = soldeDisponible;
    }

    public double getSoldeDisponible() {
        return soldeDisponible;
    }
}