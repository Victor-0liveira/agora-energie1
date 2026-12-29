package fr.ensta.agora.cli.demo;

import fr.ensta.agora.exception.SoldeInsuffisantException;
import fr.ensta.agora.marche.ParticipantMarche;
import java.util.ArrayList;
import java.util.List;

/**
 * Membre simplifié utilisé par la console en attendant les vraies classes de
 * membres.
 *
 * <p><strong>Implémentation provisoire</strong> : elle sera remplacée par un
 * adaptateur vers {@code MembreCommunaute}.</p>
 */
class MembreDemo implements ParticipantMarche {

    private final String id;
    private final String type;
    private final List<String> equipements = new ArrayList<>();
    private final List<String> historique = new ArrayList<>();
    private double solde;
    private double puissanceProduction;
    private double puissanceConsommation;

    MembreDemo(String id, String type, double solde) {
        this.id = id;
        this.type = type;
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

    String getType() {
        return type;
    }

    void ajouterEquipement(String description, double puissance, boolean producteur) {
        equipements.add(description);
        if (producteur) {
            puissanceProduction += puissance;
        } else {
            puissanceConsommation += puissance;
        }
    }

    List<String> getEquipements() {
        return List.copyOf(equipements);
    }

    double getPuissanceProduction() {
        return puissanceProduction;
    }

    double getPuissanceConsommation() {
        return puissanceConsommation;
    }

    void noter(String ligne) {
        historique.add(ligne);
    }

    List<String> getHistorique() {
        return List.copyOf(historique);
    }
}
