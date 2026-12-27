package fr.ensta.agora.marche.tarification;

/**
 * Stratégie de calcul du prix d'un échange d'énergie (patron Stratégie).
 *
 * <p>Le marché délègue le calcul du prix à une implémentation de cette
 * interface. On peut donc ajouter une nouvelle tarification sans modifier le
 * marché (principe ouvert/fermé).</p>
 */
public interface StrategieTarification {

    /**
     * Calcule le prix unitaire d'un échange.
     *
     * @param contexte état du marché et prix des deux parties
     * @return le prix de l'échange, en EUR/kWh
     */
    double calculerPrixUnitaire(ContexteTarification contexte);

    /**
     * Retourne le nom de la stratégie, pour l'affichage.
     *
     * @return un nom court et lisible
     */
    String getNom();
}
