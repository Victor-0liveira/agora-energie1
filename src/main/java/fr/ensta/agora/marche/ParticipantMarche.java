package fr.ensta.agora.marche;

import fr.ensta.agora.exception.SoldeInsuffisantException;

/**
 * Vision qu'a le marché d'un membre de la communauté.
 *
 * <p>Le marché ne dépend que de cette petite interface, et non de la classe
 * concrète des membres (principe d'inversion des dépendances). Tout membre
 * qui veut acheter ou vendre de l'énergie doit l'implémenter.</p>
 */
public interface ParticipantMarche {

    /**
     * Retourne l'identifiant unique du participant.
     *
     * @return l'identifiant
     */
    String getId();

    /**
     * Retourne le solde actuel du participant.
     *
     * @return le solde, en euros
     */
    double getSolde();

    /**
     * Retire une somme du solde du participant.
     *
     * @param montant somme à retirer, en euros
     * @throws SoldeInsuffisantException si le solde ne permet pas le paiement
     */
    void debiter(double montant) throws SoldeInsuffisantException;

    /**
     * Ajoute une somme au solde du participant.
     *
     * @param montant somme à ajouter, en euros
     */
    void crediter(double montant);
}
