// TODO: Rania, compléter ce fichier (Version provisoire) 
package fr.agoraenergie.modele.membre;

import fr.agoraenergie.exception.SoldeInsuffisantException;

public abstract class MembreCommunaute {

    private double solde;

    public double getSolde() {
        return solde;
    }

    public void crediter(double montant) {
        solde += montant;
    }

    public void debiter(double montant) throws SoldeInsuffisantException {
        if (montant > solde) {
            throw new SoldeInsuffisantException(montant, solde);
        }
        solde -= montant;
    }
}