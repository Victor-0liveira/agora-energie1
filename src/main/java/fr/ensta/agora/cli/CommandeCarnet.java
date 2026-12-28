package fr.ensta.agora.cli;

import fr.ensta.agora.exception.ExceptionMetier;
import fr.ensta.agora.marche.MarcheEnergie;
import fr.ensta.agora.marche.Offre;
import java.util.List;

/**
 * Affiche le carnet d'ordres : ventes, achats et volumes totaux.
 */
public class CommandeCarnet extends CommandeBase {

    /** Crée la commande. */
    public CommandeCarnet() {
        super("carnet", "carnet", "Affiche les offres de vente et les demandes d'achat.");
    }

    @Override
    public void executer(List<String> arguments, ContexteCli contexte) throws ExceptionMetier {
        verifierNombreArguments(arguments, 0, 0);
        MarcheEnergie marche = contexte.getMarche();
        contexte.afficher("Ventes (%.2f kWh) :", marche.getOffreTotale());
        afficherOffres(marche.getOffresVente(), contexte);
        contexte.afficher("Achats (%.2f kWh) :", marche.getDemandeTotale());
        afficherOffres(marche.getOffresAchat(), contexte);
    }

    private void afficherOffres(List<Offre> offres, ContexteCli contexte) {
        if (offres.isEmpty()) {
            contexte.afficher("  (aucune)");
        }
        for (Offre offre : offres) {
            contexte.afficher("  %s", offre);
        }
    }
}
