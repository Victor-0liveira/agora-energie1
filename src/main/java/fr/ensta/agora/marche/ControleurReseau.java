package fr.ensta.agora.marche;

import fr.ensta.agora.exception.CapaciteReseauDepasseeException;

/**
 * Point de contrôle du réseau consulté par le marché avant chaque échange.
 *
 * <p>La zone réseau implémente cette interface : le marché lui demande si le
 * flux d'énergie peut passer, sans connaître les détails physiques
 * (capacité du transformateur, pertes en ligne).</p>
 */
@FunctionalInterface
public interface ControleurReseau {

    /**
     * Vérifie qu'un flux d'énergie peut transiter entre deux participants.
     *
     * @param vendeur  participant qui injecte l'énergie
     * @param acheteur participant qui reçoit l'énergie
     * @param quantite énergie à faire transiter, en kWh
     * @throws CapaciteReseauDepasseeException si le réseau ne peut pas
     *                                         transporter ce flux
     */
    void verifierTransit(ParticipantMarche vendeur, ParticipantMarche acheteur, double quantite)
            throws CapaciteReseauDepasseeException;
}
