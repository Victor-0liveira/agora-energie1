package fr.agoraenergie.marche;


// Étapes possibles d'une transaction
public enum StatutTransaction {
    // En attente d'accord
    PROPOSEE,
    // Acceptée, mais énergie pas encore livrée
    ACCEPTEE,
    // Énergie livrée et paiement effectué
    EXECUTEE,
    // Abandonnée avant l'exécution
    ANNULEE,
    // Refusée car le réseau est saturé
    REJETEE_RESEAU
}
