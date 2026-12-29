package fr.ensta.agora.marche;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Échange d'énergie entre un vendeur et un acheteur.
 *
 * <p>Les données de l'échange (membres, quantité, prix, date) sont
 * immuables. Seul le statut évolue, et uniquement selon les transitions
 * autorisées par {@link StatutTransaction}.</p>
 */
public class Transaction {

    private static final AtomicLong COMPTEUR = new AtomicLong();

    private final String id;
    private final LocalDateTime horodatage;
    private final ParticipantMarche vendeur;
    private final ParticipantMarche acheteur;
    private final double quantite;
    private final double prixUnitaire;
    private StatutTransaction statut;

    /**
     * Crée une transaction à l'état {@code PROPOSEE}.
     *
     * @param horodatage   moment de l'échange
     * @param vendeur      participant qui vend l'énergie
     * @param acheteur     participant qui achète l'énergie
     * @param quantite     énergie échangée, en kWh
     * @param prixUnitaire prix de l'échange, en EUR/kWh
     * @throws IllegalArgumentException si la quantité n'est pas strictement
     *                                  positive, si le prix est négatif ou si
     *                                  le vendeur et l'acheteur sont le même
     *                                  participant
     * @throws NullPointerException     si un paramètre objet est {@code null}
     */
    public Transaction(LocalDateTime horodatage, ParticipantMarche vendeur,
                       ParticipantMarche acheteur, double quantite, double prixUnitaire) {
        this.horodatage = Objects.requireNonNull(horodatage, "horodatage");
        this.vendeur = Objects.requireNonNull(vendeur, "vendeur");
        this.acheteur = Objects.requireNonNull(acheteur, "acheteur");
        if (vendeur == acheteur) {
            throw new IllegalArgumentException("Le vendeur et l'acheteur doivent être différents");
        }
        if (!Double.isFinite(quantite) || quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive");
        }
        if (!Double.isFinite(prixUnitaire) || prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
        this.id = "T-" + COMPTEUR.incrementAndGet();
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.statut = StatutTransaction.PROPOSEE;
    }

    /**
     * Fait passer la transaction à l'état {@code ACCEPTEE}.
     *
     * @throws IllegalStateException si la transition n'est pas autorisée
     */
    public void accepter() {
        changerStatut(StatutTransaction.ACCEPTEE);
    }

    /**
     * Fait passer la transaction à l'état {@code EXECUTEE}.
     *
     * @throws IllegalStateException si la transition n'est pas autorisée
     */
    public void executer() {
        changerStatut(StatutTransaction.EXECUTEE);
    }

    /**
     * Fait passer la transaction à l'état {@code ANNULEE}.
     *
     * @throws IllegalStateException si la transition n'est pas autorisée
     */
    public void annuler() {
        changerStatut(StatutTransaction.ANNULEE);
    }

    /**
     * Fait passer la transaction à l'état {@code REJETEE_RESEAU}.
     *
     * @throws IllegalStateException si la transition n'est pas autorisée
     */
    public void rejeterParReseau() {
        changerStatut(StatutTransaction.REJETEE_RESEAU);
    }

    private void changerStatut(StatutTransaction suivant) {
        if (!statut.peutPasserA(suivant)) {
            throw new IllegalStateException(
                    "Transition interdite : " + statut + " vers " + suivant);
        }
        statut = suivant;
    }

    /**
     * Calcule le montant total payé par l'acheteur.
     *
     * @return quantité multipliée par le prix unitaire, en euros
     */
    public double getMontant() {
        return quantite * prixUnitaire;
    }

    /**
     * Retourne l'identifiant de la transaction.
     *
     * @return l'identifiant, unique dans l'application
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le moment de l'échange.
     *
     * @return l'horodatage de la transaction
     */
    public LocalDateTime getHorodatage() {
        return horodatage;
    }

    /**
     * Retourne le vendeur.
     *
     * @return le participant qui vend l'énergie
     */
    public ParticipantMarche getVendeur() {
        return vendeur;
    }

    /**
     * Retourne l'acheteur.
     *
     * @return le participant qui achète l'énergie
     */
    public ParticipantMarche getAcheteur() {
        return acheteur;
    }

    /**
     * Retourne la quantité échangée.
     *
     * @return la quantité, en kWh
     */
    public double getQuantite() {
        return quantite;
    }

    /**
     * Retourne le prix de l'échange.
     *
     * @return le prix unitaire, en EUR/kWh
     */
    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    /**
     * Retourne l'état actuel de la transaction.
     *
     * @return le statut
     */
    public StatutTransaction getStatut() {
        return statut;
    }

    @Override
    public String toString() {
        return String.format(Locale.FRANCE, "%s %s : %s vend %.2f kWh à %s pour %.4f EUR/kWh [%s]",
                id, horodatage, vendeur.getId(), quantite, acheteur.getId(), prixUnitaire, statut);
    }
}
