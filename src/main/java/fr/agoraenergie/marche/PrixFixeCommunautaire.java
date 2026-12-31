package fr.agoraenergie.marche;

/**
 * Tarification à prix fixe : la communauté décide d'un prix unique du kWh,
 * appliqué à tous les échanges.
 */
public class PrixFixeCommunautaire implements StrategieTarification {

    private final double prixKWh;

    /**
     * Crée la stratégie.
     *
     * @param prixKWh prix unique du kWh, en euros
     * @throws IllegalArgumentException si le prix est négatif ou non fini
     */
    public PrixFixeCommunautaire(double prixKWh) {
        if (!Double.isFinite(prixKWh) || prixKWh < 0) {
            throw new IllegalArgumentException("Le prix fixe doit être un nombre positif");
        }
        this.prixKWh = prixKWh;
    }

    /**
     * Retourne toujours le prix communautaire, quelles que soient les offres.
     */
    @Override
    public double calculerPrix(Offre vente, Offre achat, double ratioOffreDemande) {
        return prixKWh;
    }

    /**
     * @return le prix fixé par la communauté, en euros par kWh
     */
    public double getPrixKWh() {
        return prixKWh;
    }
}
