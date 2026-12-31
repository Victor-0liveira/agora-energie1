package fr.agoraenergie.marche;

import fr.agoraenergie.exception.ContratExpireException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Contrat d'énergie d'un membre de la communauté.
 *
 * <p>Cette classe mère gère ce qui est commun à tous les contrats :
 * l'identifiant et la période de validité. Chaque sous-classe définit sa
 * propre règle de facturation dans {@link #calculerFacture(double, double)}.</p>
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
     * Indique si le contrat est valide à une date donnée.
     *
     * @param date date à tester
     * @return {@code true} si la date est entre le début et la fin du
     *         contrat, bornes comprises
     */
    public boolean estValide(LocalDateTime date) {
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }

    /**
     * Vérifie que le contrat est valide à une date donnée.
     *
     * @param date date à tester
     * @throws ContratExpireException si le contrat n'est pas valide à cette
     *                                date
     */
    public void verifierValidite(LocalDateTime date) throws ContratExpireException {
        if (!estValide(date)) {
            throw new ContratExpireException(id, dateFin);
        }
    }

    /**
     * Calcule le montant à payer pour une consommation, selon la règle de
     * facturation du contrat.
     *
     * @param quantite   énergie consommée, en kWh
     * @param prixMarche prix actuel du marché, en euros par kWh
     * @return le montant de la facture, en euros
     * @throws IllegalArgumentException si la quantité ou le prix est négatif
     */
    public abstract double calculerFacture(double quantite, double prixMarche);

    /**
     * Refuse les quantités et les prix négatifs ou non finis. Les
     * sous-classes l'appellent au début de {@code calculerFacture}.
     *
     * @param quantite   énergie consommée, en kWh
     * @param prixMarche prix du marché, en euros par kWh
     * @throws IllegalArgumentException si une valeur est négative ou non finie
     */
    protected void verifierValeurs(double quantite, double prixMarche) {
        if (!Double.isFinite(quantite) || quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (!Double.isFinite(prixMarche) || prixMarche < 0) {
            throw new IllegalArgumentException("Le prix du marché ne peut pas être négatif");
        }
    }

    /**
     * @return l'identifiant du contrat
     */
    public String getId() {
        return id;
    }

    /**
     * @return le début de validité
     */
    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    /**
     * @return la fin de validité
     */
    public LocalDateTime getDateFin() {
        return dateFin;
    }
}
