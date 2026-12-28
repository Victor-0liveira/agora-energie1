package fr.ensta.agora.cli;

import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.ParticipantMarche;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Tout ce dont une commande de la console a besoin pour s'exécuter : le
 * marché, les membres, l'heure courante de la simulation et la sortie.
 */
public class ContexteCli {

    private final MarcheEnergie marche;
    private final AnnuaireMembres annuaire;
    private final Supplier<LocalDateTime> horloge;
    private final PrintStream sortie;
    private boolean arretDemande;

    /**
     * Crée le contexte.
     *
     * @param marche   marché de l'énergie piloté par la console
     * @param annuaire accès aux membres de la communauté
     * @param horloge  fournit l'instant courant de la simulation
     * @param sortie   flux sur lequel la console écrit
     * @throws NullPointerException si un paramètre est {@code null}
     */
    public ContexteCli(MarcheEnergie marche, AnnuaireMembres annuaire,
                       Supplier<LocalDateTime> horloge, PrintStream sortie) {
        this.marche = Objects.requireNonNull(marche, "marche");
        this.annuaire = Objects.requireNonNull(annuaire, "annuaire");
        this.horloge = Objects.requireNonNull(horloge, "horloge");
        this.sortie = Objects.requireNonNull(sortie, "sortie");
    }

    /**
     * Écrit une ligne formatée sur la sortie, avec les nombres au format
     * français.
     *
     * @param format    modèle au format de {@link String#format}
     * @param arguments valeurs à insérer dans le modèle
     */
    public void afficher(String format, Object... arguments) {
        sortie.println(String.format(Locale.FRANCE, format, arguments));
    }

    /**
     * Retrouve un membre par son identifiant.
     *
     * @param id identifiant saisi par l'utilisateur
     * @return le membre correspondant
     * @throws CommandeInvalideException si aucun membre ne porte cet
     *                                   identifiant
     */
    public ParticipantMarche membre(String id) throws CommandeInvalideException {
        return annuaire.trouver(id).orElseThrow(
                () -> new CommandeInvalideException("membre inconnu : " + id));
    }

    /**
     * Retourne le marché de l'énergie.
     *
     * @return le marché
     */
    public MarcheEnergie getMarche() {
        return marche;
    }

    /**
     * Retourne l'accès aux membres.
     *
     * @return l'annuaire des membres
     */
    public AnnuaireMembres getAnnuaire() {
        return annuaire;
    }

    /**
     * Retourne l'instant courant de la simulation.
     *
     * @return l'instant fourni par l'horloge
     */
    public LocalDateTime maintenant() {
        return horloge.get();
    }

    /**
     * Demande l'arrêt de la console après la commande en cours.
     */
    public void demanderArret() {
        arretDemande = true;
    }

    /**
     * Indique si l'arrêt de la console a été demandé.
     *
     * @return {@code true} si une commande a demandé l'arrêt
     */
    public boolean isArretDemande() {
        return arretDemande;
    }
}
