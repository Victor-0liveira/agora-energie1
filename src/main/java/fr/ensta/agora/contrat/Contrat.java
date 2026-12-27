package fr.ensta.agora.contrat;

import fr.ensta.agora.exception.ContratExpireException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Contrat d'énergie d'un membre de la communauté.
 *
 * <p>Classe mère des contrats : elle gère l'identité et la période de
 * validité, communes à tous les contrats. Chaque sous-classe définit sa
 * propre règle de facturation dans {@link #calculerMontant(double, double)}
 * (patron Méthode gabarit).</p>
 */
public abstract class Contrat {

    private final String id;
    private final LocalDateTime dateDebut;
    private final LocalDateTime dateFin;

    /**
     * Crée un contrat.
     *
     * @param id        identifiant du contrat
     * @param dateDebut début de validité
     * @param dateFin   fin de validité
     * @throws IllegalArgumentException si l'identifiant est vide ou si la fin
     *                                  n'est pas après le début
     * @throws NullPointerException     si un paramètre est {@code null}
     */
    protected Contrat(String id, LocalDateTime dateDebut, LocalDateTime dateFin) {
        this.id = Objects.requireNonNull(id, "id");
        this.dateDebut = Objects.requireNonNull(dateDebut, "dateDebut");
        this.dateFin = Objects.requireNonNull(dateFin, "dateFin");
        if (id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du contrat ne peut pas être vide");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
    }

    /**
     * Calcule la facture d'une consommation à un instant donné.
     *
     * @param quantite   énergie consommée, en kWh
     * @param prixMarche prix actuel du marché, en EUR/kWh
     * @param instant    moment de la facturation
     * @return le montant à payer, en euros
     * @throws ContratExpireException   si le contrat est expiré à cet instant
     * @throws IllegalArgumentException si la quantité ou le prix est négatif
     */
    public final double facturer(double quantite, double prixMarche, LocalDateTime instant)
            throws ContratExpireException {
        if (estExpire(instant)) {
            throw new ContratExpireException(id, dateFin);
        }
        if (!Double.isFinite(quantite) || quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (!Double.isFinite(prixMarche) || prixMarche < 0) {
            throw new IllegalArgumentException("Le prix du marché ne peut pas être négatif");
        }
        return calculerMontant(quantite, prixMarche);
    }

    /**
     * Applique la règle de facturation propre au type de contrat.
     *
     * @param quantite   énergie consommée, en kWh (déjà validée)
     * @param prixMarche prix actuel du marché, en EUR/kWh (déjà validé)
     * @return le montant à payer, en euros
     */
    protected abstract double calculerMontant(double quantite, double prixMarche);

    /**
     * Retourne le nom du type de contrat, pour l'affichage.
     *
     * @return un nom court et lisible
     */
    public abstract String getLibelle();

    /**
     * Indique si le contrat est expiré à un instant donné.
     *
     * @param instant moment à tester
     * @return {@code true} si l'instant est après la date de fin
     */
    public boolean estExpire(LocalDateTime instant) {
        return instant.isAfter(dateFin);
    }

    /**
     * Retourne l'identifiant du contrat.
     *
     * @return l'identifiant
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le début de validité.
     *
     * @return la date de début
     */
    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    /**
     * Retourne la fin de validité.
     *
     * @return la date de fin
     */
    public LocalDateTime getDateFin() {
        return dateFin;
    }
}
