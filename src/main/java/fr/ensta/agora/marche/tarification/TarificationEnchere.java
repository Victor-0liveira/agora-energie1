package fr.ensta.agora.marche.tarification;

/**
 * Tarification par enchère : le prix est le milieu entre le prix demandé par
 * le vendeur et le prix proposé par l'acheteur.
 *
 * <p>Chaque partie gagne ainsi la même somme par rapport à son prix limite.
 * Si l'acheteur propose moins que le vendeur ne demande, le prix calculé sort
 * de la fourchette des deux parties et le marché ne conclut pas l'échange.</p>
 */
public class TarificationEnchere implements StrategieTarification {

    /**
     * Calcule le prix médian entre les deux parties.
     *
     * @param contexte prix du vendeur et de l'acheteur
     * @return la moyenne des deux prix, en EUR/kWh
     */
    @Override
    public double calculerPrixUnitaire(ContexteTarification contexte) {
        return (contexte.prixVendeur() + contexte.prixAcheteur()) / 2.0;
    }

    @Override
    public String getNom() {
        return "Enchère";
    }
}
