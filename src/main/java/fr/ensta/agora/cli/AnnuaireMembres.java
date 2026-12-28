package fr.ensta.agora.cli;

import fr.ensta.agora.marche.ParticipantMarche;
import java.util.Collection;
import java.util.Optional;

/**
 * Accès aux membres de la communauté dont la console a besoin.
 *
 * <p>La console ne connaît que cette interface : elle ne dépend pas de la
 * façon dont la communauté stocke ses membres.</p>
 */
public interface AnnuaireMembres {

    /**
     * Cherche un membre par son identifiant.
     *
     * @param id identifiant du membre
     * @return le membre s'il existe, sinon un résultat vide
     */
    Optional<ParticipantMarche> trouver(String id);

    /**
     * Retourne tous les membres connus.
     *
     * @return les membres de la communauté
     */
    Collection<? extends ParticipantMarche> lister();
}
