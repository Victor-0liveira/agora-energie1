package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import java.util.List;

/**
 * Partie commune à toutes les commandes : nom, syntaxe, description et
 * lecture des arguments.
 */
public abstract class CommandeBase implements Commande {

    private final String nom;
    private final String usage;
    private final String description;

    /**
     * Crée une commande.
     *
     * @param nom         mot tapé par l'utilisateur
     * @param usage       syntaxe complète de la commande
     * @param description phrase affichée dans l'aide
     */
    protected CommandeBase(String nom, String usage, String description) {
        this.nom = nom;
        this.usage = usage;
        this.description = description;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String getUsage() {
        return usage;
    }

    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Vérifie que le nombre d'arguments est dans l'intervalle attendu.
     *
     * @param arguments arguments saisis
     * @param minimum   nombre minimal d'arguments
     * @param maximum   nombre maximal d'arguments
     * @throws CommandeInvalideException si le nombre d'arguments est incorrect
     */
    protected void verifierNombreArguments(List<String> arguments, int minimum, int maximum)
            throws CommandeInvalideException {
        if (arguments.size() < minimum || arguments.size() > maximum) {
            throw new CommandeInvalideException("nombre d'arguments incorrect");
        }
    }

    /**
     * Lit un nombre décimal saisi avec un point ou une virgule.
     *
     * @param texte texte saisi par l'utilisateur
     * @param nom   nom de la valeur, pour le message d'erreur
     * @return le nombre lu
     * @throws CommandeInvalideException si le texte n'est pas un nombre fini
     */
    protected double lireNombre(String texte, String nom) throws CommandeInvalideException {
        try {
            double valeur = Double.parseDouble(texte.replace(',', '.'));
            if (Double.isFinite(valeur)) {
                return valeur;
            }
        } catch (NumberFormatException e) {
            // traité ci-dessous avec le cas des valeurs non finies
        }
        throw new CommandeInvalideException(nom + " n'est pas un nombre valide : " + texte);
    }
}
