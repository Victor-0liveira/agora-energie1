package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.exception.OffreInvalideException;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Interface console d'AGORA-ÉNERGIE.
 *
 * <p>La console lit une ligne, trouve la {@link Commande} correspondante et
 * l'exécute. Les erreurs métier sont affichées à l'utilisateur sans arrêter
 * le programme.</p>
 */
public class ConsoleAgora {

    private final Map<String, Commande> commandes = new LinkedHashMap<>();
    private final ContexteCli contexte;

    /**
     * Crée la console avec les commandes du marché.
     *
     * @param contexte accès au marché, aux membres et à la sortie
     * @throws NullPointerException si le contexte est {@code null}
     */
    public ConsoleAgora(ContexteCli contexte) {
        this.contexte = Objects.requireNonNull(contexte, "contexte");
        enregistrer(new CommandeAide(this::getCommandes));
        enregistrer(new CommandeSoldes());
        enregistrer(new CommandeOffre());
        enregistrer(new CommandeRetirer());
        enregistrer(new CommandeCarnet());
        enregistrer(new CommandeStrategie());
        enregistrer(new CommandeApparier());
        enregistrer(new CommandeHistorique());
        enregistrer(new CommandeQuitter());
    }

    /**
     * Ajoute une commande à la console, ou remplace celle du même nom.
     *
     * @param commande commande à rendre disponible
     */
    public final void enregistrer(Commande commande) {
        commandes.put(commande.getNom(), commande);
    }

    /**
     * Retourne les commandes disponibles, dans l'ordre d'enregistrement.
     *
     * @return les commandes de la console
     */
    public Collection<Commande> getCommandes() {
        return List.copyOf(commandes.values());
    }

    /**
     * Lit et exécute les commandes jusqu'à la commande {@code quitter} ou la
     * fin de l'entrée.
     *
     * @param entree source des lignes saisies par l'utilisateur
     * @throws IOException si la lecture de l'entrée échoue
     */
    public void lancer(BufferedReader entree) throws IOException {
        contexte.afficher("AGORA-ÉNERGIE - tapez « aide » pour la liste des commandes.");
        String ligne = entree.readLine();
        while (ligne != null && executerLigne(ligne)) {
            ligne = entree.readLine();
        }
    }

    /**
     * Exécute une ligne saisie par l'utilisateur.
     *
     * @param ligne texte saisi : nom de la commande suivi de ses arguments
     * @return {@code false} si la console doit s'arrêter
     */
    public boolean executerLigne(String ligne) {
        String texte = ligne.trim();
        if (texte.isEmpty()) {
            return true;
        }
        List<String> mots = Arrays.asList(texte.split("\\s+"));
        Commande commande = commandes.get(mots.get(0).toLowerCase(Locale.ROOT));
        if (commande == null) {
            contexte.afficher("Commande inconnue : %s (tapez « aide »)", mots.get(0));
            return true;
        }
        try {
            commande.executer(mots.subList(1, mots.size()), contexte);
        } catch (CommandeInvalideException e) {
            contexte.afficher("Commande invalide : %s", e.getMessage());
            contexte.afficher("Usage : %s", commande.getUsage());
        } catch (OffreInvalideException e) {
            contexte.afficher("Offre refusée : %s", e.getMotif());
        } catch (ExceptionMetier e) {
            contexte.afficher("Erreur : %s", e.getMessage());
        }
        return !contexte.isArretDemande();
    }
}
