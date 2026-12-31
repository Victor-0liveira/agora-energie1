package fr.agoraenergie.marche;

public interface StrategieTarification {

    /**
     * @param vente offre de vente
     * @param achat demande d'achat
     * @param ratioOffreDemande énergie offerte divisée par énergie demandée
     * @return le prix d'un kWh en euros
     */
    double calculerPrix(Offre vente, Offre achat, double ratioOffreDemande);
} 
