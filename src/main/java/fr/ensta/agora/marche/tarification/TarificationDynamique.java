package fr.ensta.agora.marche.tarification;

/**
 * Tarification dynamique : le prix suit le rapport entre l'offre et la
 * demande du marché.
 *
 * <p>Formule : {@code prix = prixBase * (1 + sensibilite * desequilibre)} avec
 * {@code desequilibre = (demande - offre) / (demande + offre)}, compris entre
 * -1 (que de l'offre) et +1 (que de la demande). Le résultat est ensuite
 * borné entre un prix plancher et un prix plafond.</p>
 */
public class TarificationDynamique implements StrategieTarification {

    /** Prix quand l'offre et la demande sont égales, en EUR/kWh. */
    private final double prixBase;

    /** Prix minimal garanti au vendeur, en EUR/kWh. */
    private final double prixPlancher;

    /** Prix maximal payé par l'acheteur, en EUR/kWh. */
    private final double prixPlafond;

    /** Force de la réaction du prix au déséquilibre (0 = aucun effet). */
    private final double sensibilite;

    /**
     * Crée la stratégie.
     *
     * @param prixBase     prix à l'équilibre, en EUR/kWh
     * @param prixPlancher prix minimal, en EUR/kWh
     * @param prixPlafond  prix maximal, en EUR/kWh
     * @param sensibilite  force de la réaction au déséquilibre, positive
     * @throws IllegalArgumentException si une valeur est négative ou non finie,
     *                                  ou si l'ordre plancher, base, plafond
     *                                  n'est pas respecté
     */
    public TarificationDynamique(double prixBase, double prixPlancher, double prixPlafond,
                                 double sensibilite) {
        if (!Double.isFinite(prixPlafond) || !Double.isFinite(sensibilite)
                || prixPlancher < 0 || sensibilite < 0) {
            throw new IllegalArgumentException("Les paramètres doivent être des nombres positifs");
        }
        if (!(prixPlancher <= prixBase && prixBase <= prixPlafond)) {
            throw new IllegalArgumentException(
                    "Il faut prixPlancher <= prixBase <= prixPlafond");
        }
        this.prixBase = prixBase;
        this.prixPlancher = prixPlancher;
        this.prixPlafond = prixPlafond;
        this.sensibilite = sensibilite;
    }

    /**
     * Calcule le prix selon le déséquilibre entre l'offre et la demande.
     *
     * @param contexte offre et demande totales du marché
     * @return le prix borné entre le plancher et le plafond, en EUR/kWh
     */
    @Override
    public double calculerPrixUnitaire(ContexteTarification contexte) {
        double volume = contexte.demandeTotale() + contexte.offreTotale();
        if (volume == 0) {
            return prixBase;
        }
        double desequilibre = (contexte.demandeTotale() - contexte.offreTotale()) / volume;
        double prix = prixBase * (1 + sensibilite * desequilibre);
        return Math.max(prixPlancher, Math.min(prixPlafond, prix));
    }

    @Override
    public String getNom() {
        return "Tarification dynamique";
    }

    /**
     * Retourne le prix à l'équilibre.
     *
     * @return le prix de base, en EUR/kWh
     */
    public double getPrixBase() {
        return prixBase;
    }

    /**
     * Retourne le prix minimal.
     *
     * @return le prix plancher, en EUR/kWh
     */
    public double getPrixPlancher() {
        return prixPlancher;
    }

    /**
     * Retourne le prix maximal.
     *
     * @return le prix plafond, en EUR/kWh
     */
    public double getPrixPlafond() {
        return prixPlafond;
    }

    /**
     * Retourne la sensibilité au déséquilibre.
     *
     * @return la sensibilité
     */
    public double getSensibilite() {
        return sensibilite;
    }
}
