package fr.ensta.agora.marche.tarification;

/**
 * Données dont une stratégie de tarification a besoin pour fixer un prix.
 *
 * <p>Objet immuable : il décrit l'état du marché au moment où une offre de
 * vente et une demande d'achat sont rapprochées.</p>
 *
 * @param prixVendeur   prix minimal demandé par le vendeur, en EUR/kWh
 * @param prixAcheteur  prix maximal proposé par l'acheteur, en EUR/kWh
 * @param offreTotale   énergie totale en vente sur le marché, en kWh
 * @param demandeTotale énergie totale demandée sur le marché, en kWh
 */
public record ContexteTarification(double prixVendeur, double prixAcheteur,
                                   double offreTotale, double demandeTotale) {

    /**
     * Vérifie que toutes les valeurs sont des nombres finis et positifs.
     *
     * @throws IllegalArgumentException si une valeur est négative ou non finie
     */
    public ContexteTarification {
        verifier(prixVendeur, "prixVendeur");
        verifier(prixAcheteur, "prixAcheteur");
        verifier(offreTotale, "offreTotale");
        verifier(demandeTotale, "demandeTotale");
    }

    private static void verifier(double valeur, String nom) {
        if (!Double.isFinite(valeur) || valeur < 0) {
            throw new IllegalArgumentException(nom + " doit être un nombre positif : " + valeur);
        }
    }
}
