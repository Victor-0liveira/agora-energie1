package fr.ensta.agora.marche;

import fr.ensta.agora.exception.OffreInvalideException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Ordre déposé sur le marché : offre de vente ou demande d'achat.
 *
 * <p>Pour une vente, le prix limite est le prix minimal accepté par le
 * vendeur. Pour un achat, c'est le prix maximal que l'acheteur veut payer.
 * Une offre peut être servie en plusieurs fois : la quantité restante
 * diminue à chaque échange.</p>
 */
public class Offre {

    /** Seuil sous lequel une quantité est considérée comme nulle. */
    static final double EPSILON = 1e-9;

    private static final AtomicLong COMPTEUR = new AtomicLong();

    private final String id;
    private final TypeOffre type;
    private final ParticipantMarche auteur;
    private final double quantiteInitiale;
    private final double prixLimite;
    private final LocalDateTime horodatage;
    private double quantiteRestante;
    private boolean retiree;

    /**
     * Crée une offre.
     *
     * @param type       sens de l'ordre (vente ou achat)
     * @param auteur     participant qui dépose l'ordre
     * @param quantite   énergie proposée ou demandée, en kWh
     * @param prixLimite prix minimal (vente) ou maximal (achat), en EUR/kWh
     * @param horodatage moment du dépôt
     * @throws OffreInvalideException si la quantité n'est pas strictement
     *                                positive ou si le prix est négatif
     * @throws NullPointerException   si le type, l'auteur ou l'horodatage est
     *                                {@code null}
     */
    public Offre(TypeOffre type, ParticipantMarche auteur, double quantite, double prixLimite,
                 LocalDateTime horodatage) throws OffreInvalideException {
        this.type = Objects.requireNonNull(type, "type");
        this.auteur = Objects.requireNonNull(auteur, "auteur");
        this.horodatage = Objects.requireNonNull(horodatage, "horodatage");
        if (!Double.isFinite(quantite) || quantite <= 0) {
            throw new OffreInvalideException("la quantité doit être strictement positive");
        }
        if (!Double.isFinite(prixLimite) || prixLimite < 0) {
            throw new OffreInvalideException("le prix ne peut pas être négatif");
        }
        this.id = "O-" + COMPTEUR.incrementAndGet();
        this.quantiteInitiale = quantite;
        this.quantiteRestante = quantite;
        this.prixLimite = prixLimite;
    }

    /**
     * Indique si l'offre peut encore être servie.
     *
     * @return {@code true} si elle n'est ni retirée ni épuisée
     */
    public boolean estActive() {
        return !retiree && quantiteRestante > EPSILON;
    }

    /**
     * Retire l'offre du marché : elle ne sera plus servie.
     */
    public void retirer() {
        retiree = true;
    }

    /**
     * Diminue la quantité restante après un échange.
     *
     * @param quantite énergie échangée, en kWh
     * @throws IllegalArgumentException si la quantité est négative ou
     *                                  supérieure à la quantité restante
     */
    void servir(double quantite) {
        if (quantite < 0 || quantite > quantiteRestante + EPSILON) {
            throw new IllegalArgumentException("Quantité servie incohérente : " + quantite);
        }
        quantiteRestante = Math.max(0, quantiteRestante - quantite);
    }

    /**
     * Retourne l'identifiant de l'offre.
     *
     * @return l'identifiant, unique dans l'application
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le sens de l'ordre.
     *
     * @return vente ou achat
     */
    public TypeOffre getType() {
        return type;
    }

    /**
     * Retourne le participant qui a déposé l'offre.
     *
     * @return l'auteur de l'offre
     */
    public ParticipantMarche getAuteur() {
        return auteur;
    }

    /**
     * Retourne la quantité déposée au départ.
     *
     * @return la quantité initiale, en kWh
     */
    public double getQuantiteInitiale() {
        return quantiteInitiale;
    }

    /**
     * Retourne la quantité qui reste à échanger.
     *
     * @return la quantité restante, en kWh
     */
    public double getQuantiteRestante() {
        return quantiteRestante;
    }

    /**
     * Retourne le prix limite de l'offre.
     *
     * @return le prix limite, en EUR/kWh
     */
    public double getPrixLimite() {
        return prixLimite;
    }

    /**
     * Retourne le moment du dépôt.
     *
     * @return l'horodatage de l'offre
     */
    public LocalDateTime getHorodatage() {
        return horodatage;
    }

    /**
     * Indique si l'offre a été retirée par son auteur.
     *
     * @return {@code true} si l'offre a été retirée
     */
    public boolean estRetiree() {
        return retiree;
    }

    @Override
    public String toString() {
        return String.format(Locale.FRANCE, "%s %s %.2f kWh à %.4f EUR/kWh (%s)",
                id, type, quantiteRestante, prixLimite, auteur.getId());
    }
}
