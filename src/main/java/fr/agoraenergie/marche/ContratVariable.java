package fr.agoraenergie.marche;

import java.time.LocalDateTime;

/**
 * Contrat variable : le kWh est facturé au prix du marché, augmenté d'une
 * marge.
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
     * @throws IllegalArgumentException si la marge est négative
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
    public double calculerFacture(double quantite, double prixMarche) {
        verifierValeurs(quantite, prixMarche);
        return quantite * prixMarche * (1 + marge);
    }

    /**
     * @return la marge appliquée au prix du marché (0,10 = 10 %)
     */
    public double getMarge() {
        return marge;
    }
}
