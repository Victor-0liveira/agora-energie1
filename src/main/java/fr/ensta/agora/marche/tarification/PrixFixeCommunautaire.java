package fr.ensta.agora.marche.tarification;

/**
 * Tarification à prix fixe : la communauté décide d'un prix unique du kWh,
 * appliqué à tous les échanges.
 */
public class PrixFixeCommunautaire implements StrategieTarification {

    /** Prix unique décidé par la communauté, en EUR/kWh. */
    private final double prixKWh;

    /**
     * Crée la stratégie.
     *
     * @param prixKWh prix unique du kWh, en EUR/kWh
     * @throws IllegalArgumentException si le prix est négatif ou non fini
     */
    public PrixFixeCommunautaire(double prixKWh) {
        if (!Double.isFinite(prixKWh) || prixKWh < 0) {
            throw new IllegalArgumentException("Le prix fixe doit être un nombre positif : " + prixKWh);
        }
        this.prixKWh = prixKWh;
    }

    /**
     * Retourne toujours le prix communautaire, quel que soit le contexte.
     *
     * @param contexte état du marché (ignoré par cette stratégie)
     * @return le prix fixe, en EUR/kWh
     */
    @Override
    public double calculerPrixUnitaire(ContexteTarification contexte) {
        return prixKWh;
    }

    @Override
    public String getNom() {
        return "Prix fixe communautaire";
    }

    /**
     * Retourne le prix fixé par la communauté.
     *
     * @return le prix, en EUR/kWh
     */
    public double getPrixKWh() {
        return prixKWh;
    }
}
