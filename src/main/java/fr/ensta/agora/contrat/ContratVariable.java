package fr.ensta.agora.contrat;

import java.time.LocalDateTime;

/**
 * Contrat variable : le kWh est facturé au prix du marché, augmenté d'une
 * marge du fournisseur.
 */
public class ContratVariable extends Contrat {

    private final double marge;

    /**
     * Crée un contrat variable.
     *
     * @param id        identifiant du contrat
     * @param dateDebut début de validité
     * @param dateFin   fin de validité
     * @param marge     marge ajoutée au prix du marché (0,10 = 10 %)
     * @throws IllegalArgumentException si la marge est négative ou si les
     *                                  paramètres du contrat sont invalides
     */
    public ContratVariable(String id, LocalDateTime dateDebut, LocalDateTime dateFin,
                           double marge) {
        super(id, dateDebut, dateFin);
        if (!Double.isFinite(marge) || marge < 0) {
            throw new IllegalArgumentException("La marge ne peut pas être négative");
        }
        this.marge = marge;
    }

    /**
     * Facture au prix du marché augmenté de la marge.
     */
    @Override
    protected double calculerMontant(double quantite, double prixMarche) {
        return quantite * prixMarche * (1 + marge);
    }

    @Override
    public String getLibelle() {
        return "Contrat variable";
    }

    /**
     * Retourne la marge appliquée au prix du marché.
     *
     * @return la marge (0,10 = 10 %)
     */
    public double getMarge() {
        return marge;
    }
}
