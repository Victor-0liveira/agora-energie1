package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import java.util.List;

/**
 * Commande de la console (patron Commande).
 *
 * <p>Chaque action de l'utilisateur est une classe qui implémente cette
 * interface. Pour ajouter une action, on crée une classe et on l'enregistre
 * dans la console, sans modifier le code existant.</p>
 */
public interface Commande {

    /**
     * Retourne le mot que l'utilisateur tape pour lancer la commande.
     *
     * @return le nom de la commande, en minuscules
     */
    String getNom();

    /**
     * Retourne la syntaxe de la commande.
     *
     * @return le nom suivi de ses arguments
     */
    String getUsage();

    /**
     * Retourne une phrase qui explique la commande.
     *
     * @return la description affichée dans l'aide
     */
    String getDescription();

    /**
     * Exécute la commande.
     *
     * @param arguments mots saisis après le nom de la commande
     * @param contexte  accès au marché, aux membres et à la sortie
     * @throws ExceptionMetier si une règle métier refuse l'action ou si la
     *                         saisie est invalide
     */
    void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier;
}
