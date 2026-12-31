package fr.agoraenergie.marche;

import fr.agoraenergie.modele.membre.MembreCommunaute;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {

    private final String id;
    private final LocalDateTime horodatage;
    private final MembreCommunaute vendeur;
    private final MembreCommunaute acheteur;
    private final double quantite;
    private final double prixUnitaire;
    private final double pertes;
    private StatutTransaction statut;

    /**
     * Crée une transaction
     * @param vendeur membre qui vend
     * @param acheteur membre qui achète
     * @param quantite quantité en kWh
     * @param prixUnitaire prix d'un kWh en euros
     * @param pertes énergie perdue en ligne, en kWh
     * @param horodatage date et heure de l'échange
     */

    public Transaction(MembreCommunaute vendeur, MembreCommunaute acheteur,
                       double quantite, double prixUnitaire, double pertes,
                       LocalDateTime horodatage) {
        this.id = UUID.randomUUID().toString();
        this.vendeur = vendeur;
        this.acheteur = acheteur;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.pertes = pertes;
        this.horodatage = horodatage;
        this.statut = StatutTransaction.PROPOSEE;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getHorodatage() {
        return horodatage;
    }

    public MembreCommunaute getVendeur() {
        return vendeur;
    }

    public MembreCommunaute getAcheteur() {
        return acheteur;
    }

    public double getQuantite() {
        return quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public double getPertes() {
        return pertes;
    }
    
    public void accepter() {
        if (statut != StatutTransaction.PROPOSEE) {
            throw new IllegalStateException("Impossible d'accepter : statut " + statut);
        }
        statut = StatutTransaction.ACCEPTEE;
    }

    public void executer() {
        if (statut != StatutTransaction.ACCEPTEE) {
            throw new IllegalStateException("Impossible d'exécuter : statut " + statut);
        }
        statut = StatutTransaction.EXECUTEE;
    }

    public void annuler() {
        if (statut != StatutTransaction.PROPOSEE && statut != StatutTransaction.ACCEPTEE) {
            throw new IllegalStateException("Impossible d'annuler : statut " + statut);
        }
        statut = StatutTransaction.ANNULEE;
    }

    public void rejeterReseau() {
        if (statut != StatutTransaction.PROPOSEE) {
            throw new IllegalStateException("Impossible de rejeter : statut " + statut);
        }
        statut = StatutTransaction.REJETEE_RESEAU;
    }


    /** @return le montant total en euros */
    public double montantTotal() {
        return quantite * prixUnitaire;
    }

    /** @return le statut actuel */
    public StatutTransaction getStatut() {
        return statut;
    }

}
