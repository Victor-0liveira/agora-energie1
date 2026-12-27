package fr.ensta.agora.contrat;

import java.time.LocalDateTime;

/**
 * Contrat communautaire : le membre bénéficie d'une remise sur le prix du
 * marché et paie en échange une contribution fixe à la communauté sur chaque
 * facture.
 */
public class ContratCommunautaire extends Contrat {

    private final double remise;
    private final double contribution;

    /**
     * Crée un contrat communautaire.
     *
     * @param id           identifiant du contrat
     * @param dateDebut    début de validité
     * @param dateFin      fin de validité
     * @param remise       remise sur le prix du marché, entre 0 et 1
     *                     (0,20 = 20 %)
     * @param contribution somme fixe ajoutée à chaque facture, en euros
     * @throws IllegalArgumentException si la remise n'est pas entre 0 et 1,
     *                                  si la contribution est négative ou si
     *                                  les paramètres du contrat sont
     *                                  invalides
     */
    public ContratCommunautaire(String id, LocalDateTime dateDebut, LocalDateTime dateFin,
                                double remise, double contribution) {
        super(id, dateDebut, dateFin);
        if (!(remise >= 0 && remise <= 1)) {
            throw new IllegalArgumentException("La remise doit être comprise entre 0 et 1");
        }
        if (!Double.isFinite(contribution) || contribution < 0) {
            throw new IllegalArgumentException("La contribution ne peut pas être négative");
        }
        this.remise = remise;
        this.contribution = contribution;
    }

    /**
     * Facture au prix du marché diminué de la remise, plus la contribution.
     */
    @Override
    protected double calculerMontant(double quantite, double prixMarche) {
        return quantite * prixMarche * (1 - remise) + contribution;
    }

    @Override
    public String getLibelle() {
        return "Contrat communautaire";
    }

    /**
     * Retourne la remise appliquée au prix du marché.
     *
     * @return la remise (0,20 = 20 %)
     */
    public double getRemise() {
        return remise;
    }

    /**
     * Retourne la contribution fixe par facture.
     *
     * @return la contribution, en euros
     */
    public double getContribution() {
        return contribution;
    }
}
