package fr.ensta.agora.marche;

import fr.ensta.agora.exception.CapaciteReseauDepasseeException;
import fr.ensta.agora.exception.OffreInvalideException;
import fr.ensta.agora.exception.SoldeInsuffisantException;
import fr.ensta.agora.marche.tarification.ContexteTarification;
import fr.ensta.agora.marche.tarification.StrategieTarification;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Marché interne de la communauté : carnet d'ordres et appariement.
 *
 * <p>Les membres déposent des offres de vente et des demandes d'achat.
 * L'appariement rapproche les ordres compatibles, demande le prix à la
 * {@link StrategieTarification}, vérifie le transit auprès du
 * {@link ControleurReseau}, puis effectue le paiement. Toutes les
 * transactions, réussies ou non, sont conservées dans l'historique.</p>
 */
public class MarcheEnergie {

    private static final Comparator<Offre> VENTES_LES_MOINS_CHERES =
            Comparator.comparingDouble(Offre::getPrixLimite).thenComparing(Offre::getHorodatage);

    private static final Comparator<Offre> ACHATS_LES_PLUS_OFFRANTS =
            Comparator.<Offre>comparingDouble(Offre::getPrixLimite).reversed()
                    .thenComparing(Offre::getHorodatage);

    private final List<Offre> ventes = new ArrayList<>();
    private final List<Offre> achats = new ArrayList<>();
    private final List<Transaction> historique = new ArrayList<>();
    private final ControleurReseau reseau;
    private StrategieTarification strategie;

    /**
     * Crée un marché vide.
     *
     * @param strategie stratégie de tarification utilisée pour fixer les prix
     * @param reseau    contrôle du réseau consulté avant chaque échange
     * @throws NullPointerException si un paramètre est {@code null}
     */
    public MarcheEnergie(StrategieTarification strategie, ControleurReseau reseau) {
        this.strategie = Objects.requireNonNull(strategie, "strategie");
        this.reseau = Objects.requireNonNull(reseau, "reseau");
    }

    /**
     * Ajoute une offre au carnet d'ordres.
     *
     * @param offre offre de vente ou demande d'achat
     * @throws OffreInvalideException si l'offre est absente, inactive ou déjà
     *                                présente dans le carnet
     */
    public void deposerOffre(Offre offre) throws OffreInvalideException {
        if (offre == null) {
            throw new OffreInvalideException("aucune offre fournie");
        }
        if (!offre.estActive()) {
            throw new OffreInvalideException("l'offre " + offre.getId() + " n'est plus active");
        }
        List<Offre> carnet = carnetDe(offre);
        if (carnet.contains(offre)) {
            throw new OffreInvalideException("l'offre " + offre.getId() + " est déjà déposée");
        }
        carnet.add(offre);
    }

    /**
     * Retire une offre du carnet d'ordres.
     *
     * @param offre offre à retirer
     * @throws OffreInvalideException si l'offre n'est pas dans le carnet
     */
    public void retirerOffre(Offre offre) throws OffreInvalideException {
        if (offre == null || !carnetDe(offre).remove(offre)) {
            throw new OffreInvalideException("l'offre n'est pas dans le carnet d'ordres");
        }
        offre.retirer();
    }

    private List<Offre> carnetDe(Offre offre) {
        return offre.getType() == TypeOffre.VENTE ? ventes : achats;
    }

    /**
     * Rapproche les demandes d'achat et les offres de vente compatibles.
     *
     * <p>Les acheteurs qui proposent le plus sont servis en premier, par les
     * vendeurs les moins chers. Un échange a lieu si le prix calculé par la
     * stratégie est accepté par les deux parties. Si le réseau refuse le
     * flux, la transaction est {@code REJETEE_RESEAU}. Si l'acheteur ne peut
     * pas payer, elle est {@code ANNULEE}.</p>
     *
     * @param instant moment de l'appariement, utilisé pour dater les
     *                transactions
     * @return les transactions créées pendant cet appariement, quel que soit
     *         leur statut final
     * @throws NullPointerException si l'instant est {@code null}
     */
    public List<Transaction> apparier(LocalDateTime instant) {
        Objects.requireNonNull(instant, "instant");
        List<Transaction> creees = new ArrayList<>();
        List<Offre> achatsTries = new ArrayList<>(achats);
        achatsTries.sort(ACHATS_LES_PLUS_OFFRANTS);
        List<Offre> ventesTriees = new ArrayList<>(ventes);
        ventesTriees.sort(VENTES_LES_MOINS_CHERES);

        for (Offre achat : achatsTries) {
            servirAchat(achat, ventesTriees, instant, creees);
        }
        ventes.removeIf(offre -> !offre.estActive());
        achats.removeIf(offre -> !offre.estActive());
        historique.addAll(creees);
        return creees;
    }

    private void servirAchat(Offre achat, List<Offre> ventesTriees, LocalDateTime instant,
                             List<Transaction> creees) {
        for (Offre vente : ventesTriees) {
            if (!achat.estActive()) {
                return;
            }
            if (!vente.estActive() || vente.getAuteur() == achat.getAuteur()) {
                continue;
            }
            double prix = strategie.calculerPrixUnitaire(new ContexteTarification(
                    vente.getPrixLimite(), achat.getPrixLimite(),
                    getOffreTotale(), getDemandeTotale()));
            if (prix < vente.getPrixLimite() || prix > achat.getPrixLimite()) {
                continue;
            }
            double quantite = Math.min(vente.getQuantiteRestante(), achat.getQuantiteRestante());
            Transaction transaction = new Transaction(instant, vente.getAuteur(),
                    achat.getAuteur(), quantite, prix);
            creees.add(transaction);
            boolean acheteurSolvable = conclure(transaction, vente, achat);
            if (!acheteurSolvable) {
                return;
            }
        }
    }

    /**
     * Mène une transaction jusqu'à son statut final.
     *
     * @return {@code false} si l'acheteur n'a pas pu payer
     */
    private boolean conclure(Transaction transaction, Offre vente, Offre achat) {
        transaction.accepter();
        try {
            reseau.verifierTransit(transaction.getVendeur(), transaction.getAcheteur(),
                    transaction.getQuantite());
        } catch (CapaciteReseauDepasseeException e) {
            transaction.rejeterParReseau();
            return true;
        }
        try {
            transaction.getAcheteur().debiter(transaction.getMontant());
        } catch (SoldeInsuffisantException e) {
            transaction.annuler();
            return false;
        }
        transaction.getVendeur().crediter(transaction.getMontant());
        vente.servir(transaction.getQuantite());
        achat.servir(transaction.getQuantite());
        transaction.executer();
        return true;
    }

    /**
     * Calcule l'énergie totale encore en vente.
     *
     * @return la somme des quantités restantes des offres de vente, en kWh
     */
    public double getOffreTotale() {
        return total(ventes);
    }

    /**
     * Calcule l'énergie totale encore demandée.
     *
     * @return la somme des quantités restantes des demandes d'achat, en kWh
     */
    public double getDemandeTotale() {
        return total(achats);
    }

    private static double total(List<Offre> offres) {
        return offres.stream().filter(Offre::estActive)
                .mapToDouble(Offre::getQuantiteRestante).sum();
    }

    /**
     * Retourne les offres de vente du carnet, de la moins chère à la plus
     * chère.
     *
     * @return une copie non modifiable du carnet des ventes
     */
    public List<Offre> getOffresVente() {
        return ventes.stream().sorted(VENTES_LES_MOINS_CHERES).toList();
    }

    /**
     * Retourne les demandes d'achat du carnet, de la plus offrante à la moins
     * offrante.
     *
     * @return une copie non modifiable du carnet des achats
     */
    public List<Offre> getOffresAchat() {
        return achats.stream().sorted(ACHATS_LES_PLUS_OFFRANTS).toList();
    }

    /**
     * Cherche une offre du carnet par son identifiant.
     *
     * @param id identifiant de l'offre recherchée
     * @return l'offre si elle est dans le carnet, sinon un résultat vide
     */
    public Optional<Offre> trouverOffre(String id) {
        return Stream.concat(ventes.stream(), achats.stream())
                .filter(offre -> offre.getId().equals(id))
                .findFirst();
    }

    /**
     * Retourne toutes les transactions créées par le marché.
     *
     * @return une copie non modifiable de l'historique, dans l'ordre de
     *         création
     */
    public List<Transaction> getHistorique() {
        return List.copyOf(historique);
    }

    /**
     * Retourne les transactions de l'historique qui ont un statut donné.
     *
     * @param statut statut recherché
     * @return les transactions correspondantes, dans l'ordre de création
     */
    public List<Transaction> getTransactions(StatutTransaction statut) {
        return historique.stream().filter(t -> t.getStatut() == statut).toList();
    }

    /**
     * Retourne la stratégie de tarification en cours.
     *
     * @return la stratégie utilisée par le marché
     */
    public StrategieTarification getStrategie() {
        return strategie;
    }

    /**
     * Change la stratégie de tarification pour les prochains appariements.
     *
     * @param strategie nouvelle stratégie
     * @throws NullPointerException si la stratégie est {@code null}
     */
    public void setStrategie(StrategieTarification strategie) {
        this.strategie = Objects.requireNonNull(strategie, "strategie");
    }
}
