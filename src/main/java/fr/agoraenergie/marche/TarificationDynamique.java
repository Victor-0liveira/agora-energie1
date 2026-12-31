package fr.agoraenergie.marche;

/**
 * Tarification dynamique : le prix suit le rapport entre l'offre et la
 * demande du marché.
 *
 * <p>Avec {@code r} le ratio offre/demande, le déséquilibre vaut
 * {@code (1 - r) / (1 + r)} : 0 à l'équilibre, +1 quand il n'y a que de la
 * demande, -1 quand il n'y a que de l'offre. Le prix vaut
 * {@code prixBase * (1 + sensibilite * desequilibre)}, puis il est borné
 * entre un prix plancher et un prix plafond.</p>
 */
public class TarificationDynamique implements StrategieTarification {

    private final double prixBase;
    private final double prixPlancher;
    private final double prixPlafond;
    private final double sensibilite;

    /**
     * Crée la stratégie.
     *
     * @param prixBase     prix quand l'offre et la demande sont égales, en
     *                     euros par kWh
     * @param prixPlancher prix minimal, en euros par kWh
     * @param prixPlafond  prix maximal, en euros par kWh
     * @param sensibilite  force de la réaction au déséquilibre (0 = aucun
     *                     effet)
     * @throws IllegalArgumentException si une valeur est négative ou non
     *                                  finie, ou si l'ordre plancher, base,
     *                                  plafond n'est pas respecté
     */
    public TarificationDynamique(double prixBase, double prixPlancher, double prixPlafond,
                                 double sensibilite) {
        if (!Double.isFinite(prixPlafond) || !Double.isFinite(sensibilite)
                || prixPlancher < 0 || sensibilite < 0) {
            throw new IllegalArgumentException("Les paramètres doivent être des nombres positifs");
        }
        if (!(prixPlancher <= prixBase && prixBase <= prixPlafond)) {
            throw new IllegalArgumentException("Il faut prixPlancher <= prixBase <= prixPlafond");
        }
        this.prixBase = prixBase;
        this.prixPlancher = prixPlancher;
        this.prixPlafond = prixPlafond;
        this.sensibilite = sensibilite;
    }

    /**
     * Calcule le prix selon le ratio offre/demande, puis le borne entre le
     * plancher et le plafond.
     *
     * @throws IllegalArgumentException si le ratio est négatif
     */
    @Override
    public double calculerPrix(Offre vente, Offre achat, double ratioOffreDemande) {
        if (ratioOffreDemande < 0) {
            throw new IllegalArgumentException("Le ratio offre/demande ne peut pas être négatif");
        }
        double prix = prixBase * (1 + sensibilite * desequilibre(ratioOffreDemande));
        return Math.max(prixPlancher, Math.min(prixPlafond, prix));
    }

    /**
     * Convertit le ratio offre/demande en déséquilibre entre -1 et +1.
     */
    private static double desequilibre(double ratio) {
        if (Double.isNaN(ratio)) {
            return 0;
        }
        if (Double.isInfinite(ratio)) {
            return -1;
        }
        return (1 - ratio) / (1 + ratio);
    }

    /**
     * @return le prix à l'équilibre, en euros par kWh
     */
    public double getPrixBase() {
        return prixBase;
    }

    /**
     * @return le prix minimal, en euros par kWh
     */
    public double getPrixPlancher() {
        return prixPlancher;
    }

    /**
     * @return le prix maximal, en euros par kWh
     */
    public double getPrixPlafond() {
        return prixPlafond;
    }

    /**
     * @return la sensibilité au déséquilibre
     */
    public double getSensibilite() {
        return sensibilite;
    }
}
