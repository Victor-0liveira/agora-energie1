package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.ParticipantMarche;
import fr.ensta.agora.marche.Transaction;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Services de la communauté dont la console a besoin : créer des membres et
 * des équipements, faire avancer la simulation et consulter les historiques.
 *
 * <p>La console ne dépend que de cette interface. L'implémentation réelle
 * est un adaptateur vers les classes de la communauté et de la simulation.</p>
 */
public interface ServiceCommunaute extends AnnuaireMembres {

    /**
     * Crée un membre et l'ajoute à la communauté.
     *
     * @param type         type de membre (par exemple résidentiel)
     * @param id           identifiant choisi pour le membre
     * @param soldeInitial solde de départ, en euros
     * @return le membre créé
     * @throws ExceptionMetier si le type est inconnu, si l'identifiant est
     *                         déjà pris ou si le solde est invalide
     */
    ParticipantMarche creerMembre(String type, String id, double soldeInitial)
            throws ExceptionMetier;

    /**
     * Ajoute un équipement à un membre.
     *
     * @param idMembre  identifiant du membre propriétaire
     * @param type      type d'équipement (par exemple solaire)
     * @param puissance puissance de l'équipement, en kW
     * @return une description de l'équipement créé
     * @throws ExceptionMetier si le membre ou le type est inconnu, ou si la
     *                         puissance est invalide
     */
    String ajouterEquipement(String idMembre, String type, double puissance)
            throws ExceptionMetier;

    /**
     * Décrit les équipements d'un membre.
     *
     * @param idMembre identifiant du membre
     * @return une ligne de texte par équipement
     * @throws ExceptionMetier si le membre est inconnu
     */
    List<String> decrireEquipements(String idMembre) throws ExceptionMetier;

    /**
     * Fait avancer la simulation d'un pas de temps.
     *
     * @return les transactions créées pendant ce pas
     */
    List<Transaction> avancer();

    /**
     * Retourne l'instant courant de la simulation.
     *
     * @return l'instant courant
     */
    LocalDateTime maintenant();

    /**
     * Retourne l'historique de production et de consommation d'un membre.
     *
     * @param idMembre identifiant du membre
     * @return une ligne de texte par pas de simulation
     * @throws ExceptionMetier si le membre est inconnu
     */
    List<String> historiqueEnergie(String idMembre) throws ExceptionMetier;
}
