package fr.agoraenergie.marche;

/**
 * Tarification par enchère : le prix est le milieu entre le prix demandé par
 * le vendeur et le prix proposé par l'acheteur.
 *
 * <p>Chaque partie gagne ainsi la même somme par rapport à son prix limite.
 * Comme le marché n'apparie que des offres compatibles (prix de vente
 * inférieur ou égal au prix d'achat), le prix obtenu convient toujours aux
 * deux parties.</p>
 */
public class Enchere implements StrategieTarification {

    /**
     * Retourne la moyenne du prix du vendeur et du prix de l'acheteur.
     */
    @Override
    public double calculerPrix(Offre vente, Offre achat, double ratioOffreDemande) {
        return (vente.getPrixUnitaire() + achat.getPrixUnitaire()) / 2.0;
    }
}
