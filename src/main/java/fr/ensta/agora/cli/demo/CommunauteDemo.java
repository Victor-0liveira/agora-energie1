package fr.ensta.agora.cli.demo;

import fr.ensta.agora.cli.ServiceCommunaute;
import fr.ensta.agora.exception.CommandeInvalideException;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.ParticipantMarche;
import fr.ensta.agora.marche.Transaction;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Communauté simplifiée, en mémoire, qui permet de faire fonctionner la
 * console de bout en bout.
 *
 * <p><strong>Implémentation provisoire</strong> : les équipements sont
 * réduits à une puissance constante, sans météo ni réseau. Elle sera
 * remplacée par un adaptateur vers {@code GestionnaireCommunaute} qui
 * implémentera la même interface {@link ServiceCommunaute}, sans changer la
 * console.</p>
 */
public class CommunauteDemo implements ServiceCommunaute {

    private static final Set<String> TYPES_MEMBRES = Set.of("residentiel", "professionnel");
    private static final Set<String> PRODUCTEURS = Set.of("solaire", "eolienne");
    private static final Set<String> CONSOMMATEURS = Set.of("appareil", "vehicule");

    private final Map<String, MembreDemo> membres = new LinkedHashMap<>();
    private final MarcheEnergie marche;
    private final Duration pas;
    private LocalDateTime maintenant;

    /**
     * Crée une communauté vide.
     *
     * @param marche marché sur lequel les membres échangent
     * @param debut  instant de départ de la simulation
     * @param pas    durée d'un pas de simulation
     * @throws NullPointerException     si un paramètre est {@code null}
     * @throws IllegalArgumentException si le pas n'est pas strictement positif
     */
    public CommunauteDemo(MarcheEnergie marche, LocalDateTime debut, Duration pas) {
        this.marche = Objects.requireNonNull(marche, "marche");
        this.maintenant = Objects.requireNonNull(debut, "debut");
        this.pas = Objects.requireNonNull(pas, "pas");
        if (pas.isZero() || pas.isNegative()) {
            throw new IllegalArgumentException("Le pas de simulation doit être positif");
        }
    }

    @Override
    public ParticipantMarche creerMembre(String type, String id, double soldeInitial)
            throws CommandeInvalideException {
        String typeNormalise = type.toLowerCase(Locale.ROOT);
        if (!TYPES_MEMBRES.contains(typeNormalise)) {
            throw new CommandeInvalideException(
                    "type de membre inconnu : " + type + " (residentiel ou professionnel)");
        }
        if (membres.containsKey(id)) {
            throw new CommandeInvalideException("le membre " + id + " existe déjà");
        }
        if (soldeInitial < 0) {
            throw new CommandeInvalideException("le solde de départ ne peut pas être négatif");
        }
        MembreDemo membre = new MembreDemo(id, typeNormalise, soldeInitial);
        membres.put(id, membre);
        return membre;
    }

    @Override
    public String ajouterEquipement(String idMembre, String type, double puissance)
            throws CommandeInvalideException {
        MembreDemo membre = membre(idMembre);
        String typeNormalise = type.toLowerCase(Locale.ROOT);
        boolean producteur = PRODUCTEURS.contains(typeNormalise);
        if (!producteur && !CONSOMMATEURS.contains(typeNormalise)) {
            throw new CommandeInvalideException("type d'équipement inconnu : " + type
                    + " (solaire, eolienne, appareil ou vehicule)");
        }
        if (puissance <= 0) {
            throw new CommandeInvalideException("la puissance doit être strictement positive");
        }
        String description = String.format(Locale.FRANCE, "%s %.2f kW (%s)", typeNormalise,
                puissance, producteur ? "production" : "consommation");
        membre.ajouterEquipement(description, puissance, producteur);
        return description;
    }

    @Override
    public List<String> decrireEquipements(String idMembre) throws CommandeInvalideException {
        return membre(idMembre).getEquipements();
    }

    /**
     * Avance d'un pas : note la production et la consommation de chaque
     * membre, lance l'appariement du marché, puis avance l'horloge.
     */
    @Override
    public List<Transaction> avancer() {
        double heures = pas.toMinutes() / 60.0;
        for (MembreDemo membre : membres.values()) {
            membre.noter(String.format(Locale.FRANCE,
                    "%s : production %.2f kWh, consommation %.2f kWh", maintenant,
                    membre.getPuissanceProduction() * heures,
                    membre.getPuissanceConsommation() * heures));
        }
        List<Transaction> transactions = marche.apparier(maintenant);
        maintenant = maintenant.plus(pas);
        return transactions;
    }

    @Override
    public LocalDateTime maintenant() {
        return maintenant;
    }

    @Override
    public List<String> historiqueEnergie(String idMembre) throws CommandeInvalideException {
        return membre(idMembre).getHistorique();
    }

    @Override
    public Optional<ParticipantMarche> trouver(String id) {
        return Optional.ofNullable(membres.get(id));
    }

    @Override
    public Collection<? extends ParticipantMarche> lister() {
        return List.copyOf(membres.values());
    }

    private MembreDemo membre(String id) throws CommandeInvalideException {
        MembreDemo membre = membres.get(id);
        if (membre == null) {
            throw new CommandeInvalideException("membre inconnu : " + id);
        }
        return membre;
    }
}
