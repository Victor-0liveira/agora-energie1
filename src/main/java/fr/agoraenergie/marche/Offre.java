package fr.agoraenergie.marche;

import fr.agoraenergie.modele.membre.MembreCommunaute;
import java.time.LocalDateTime;
import java.util.UUID;

public class Offre {

    private final String id;
    private final MembreCommunaute emetteur;
    private final TypeOffre type;
    private final double quantite;
    private final double prixUnitaire;
    private final LocalDateTime horodatage;

    /**
     * Crée une offre
     * @param emetteur membre qui publie l'offre
     * @param type vente ou achat
     * @param quantite quantité en kWh
     * @param prixUnitaire prix d'un kWh en euros
     * @param horodatage date et heure de publication
     */

    public Offre(MembreCommunaute emetteur, TypeOffre type, double quantite, double prixUnitaire, LocalDateTime horodatage) {
        this.id = UUID.randomUUID().toString();
        this.emetteur = emetteur;
        this.type = type;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.horodatage = horodatage;
    }

    public double getQuantite() {
        return quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public String getId() {
        return id;
    }

    public MembreCommunaute getEmetteur() {
        return emetteur;
    }

    public TypeOffre getType() {
        return type;
    }

    public LocalDateTime getHorodatage() {
        return horodatage;
    }

}
