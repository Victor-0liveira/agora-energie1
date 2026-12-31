package fr.agoraenergie.interfaces;


import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.marche.Offre;
import fr.agoraenergie.marche.Transaction;


public interface Negociable {

    /**
     * Ajoute une offre au carnet d'ordres.
     *
     * @param offre offre à publier
     * @throws OffreInvalideException si l'offre est refusée
     */
    void proposerOffre(Offre offre) throws OffreInvalideException;

    /**
     * Accepte une offre avec la première contrepartie compatible.
     *
     * @param offre offre présente dans le carnet
     * @return la transaction créée
     * @throws OffreInvalideException si l'offre est absente ou sans contrepartie
     */
    Transaction accepterOffre(Offre offre) throws OffreInvalideException;

    /**
     * Retire une offre du carnet.
     *
     * @param offre offre à retirer
     */
    void retirerOffre(Offre offre);

} 
