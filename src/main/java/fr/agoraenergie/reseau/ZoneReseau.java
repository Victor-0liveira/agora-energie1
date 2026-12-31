// TODO : Luis, compléter ce fichier
package fr.agoraenergie.reseau;

import fr.agoraenergie.exception.DepassementCapaciteReseauException;
import fr.agoraenergie.modele.membre.MembreCommunaute;
import java.time.LocalDateTime;

/** Réseau local. Version provisoire, à compléter par Luis. */
public class ZoneReseau {

    private final double capaciteMaxTransit;

    public ZoneReseau(double capaciteMaxTransit) {
        this.capaciteMaxTransit = capaciteMaxTransit;
    }

    public double distanceEntre(MembreCommunaute a, MembreCommunaute b) {
        return 0;
    }

    public double calculerPertes(double quantite, double distanceKm) {
        return 0;
    }

    public void verifierCapacite(double flux, LocalDateTime instant)
            throws DepassementCapaciteReseauException {
        if (flux > capaciteMaxTransit) {
            throw new DepassementCapaciteReseauException(flux, capaciteMaxTransit);
        }
    }
}