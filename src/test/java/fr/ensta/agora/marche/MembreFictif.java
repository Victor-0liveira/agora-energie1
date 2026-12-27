package fr.ensta.agora.marche;

import fr.ensta.agora.exception.SoldeInsuffisantException;

/** Participant minimal utilisé par les tests du marché. */
class MembreFictif implements ParticipantMarche {

    private final String id;
    private double solde;

    MembreFictif(String id, double solde) {
        this.id = id;
        this.solde = solde;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public double getSolde() {
        return solde;
    }

    @Override
    public void debiter(double montant) throws SoldeInsuffisantException {
        if (montant > solde) {
            throw new SoldeInsuffisantException(solde, montant);
        }
        solde -= montant;
    }

    @Override
    public void crediter(double montant) {
        solde += montant;
    }
}
