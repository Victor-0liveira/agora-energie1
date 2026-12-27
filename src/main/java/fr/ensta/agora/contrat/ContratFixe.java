package fr.ensta.agora.contrat;

import java.time.LocalDateTime;

/**
 * Contrat à prix fixe : le kWh coûte toujours le même prix, quel que soit le
 * prix du marché.
 */
public class ContratFixe extends Contrat {

    private final double prixKWh;

    /**
     * Crée un contrat à prix fixe.
     *
     * @param id        identifiant du contrat
     * @param dateDebut début de validité
     * @param dateFin   fin de validité
     * @param prixKWh   prix garanti, en EUR/kWh
     * @throws IllegalArgumentException si le prix est négatif ou si les
     *                                  paramètres du contrat sont invalides
     */
    public ContratFixe(String id, LocalDateTime dateDebut, LocalDateTime dateFin, double prixKWh) {
        super(id, dateDebut, dateFin);
        if (!Double.isFinite(prixKWh) || prixKWh < 0) {
            throw new IllegalArgumentException("Le prix fixe ne peut pas être négatif");
        }
        this.prixKWh = prixKWh;
    }

    /**
     * Facture au prix garanti, sans tenir compte du marché.
     */
    @Override
    protected double calculerMontant(double quantite, double prixMarche) {
        return quantite * prixKWh;
    }

    @Override
    public String getLibelle() {
        return "Contrat fixe";
    }

    /**
     * Retourne le prix garanti.
     *
     * @return le prix, en EUR/kWh
     */
    public double getPrixKWh() {
        return prixKWh;
    }
}
