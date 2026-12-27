package fr.ensta.agora.marche;

/**
 * États possibles d'une transaction sur le marché de l'énergie.
 *
 * <p>Cycle de vie : {@code PROPOSEE} puis {@code ACCEPTEE} puis
 * {@code EXECUTEE}. Tant qu'elle n'est pas exécutée, une transaction peut être
 * annulée ou rejetée par le réseau. Les états {@code EXECUTEE},
 * {@code ANNULEE} et {@code REJETEE_RESEAU} sont finaux.</p>
 */
public enum StatutTransaction {

    /** La transaction vient d'être créée par l'appariement. */
    PROPOSEE,

    /** Les deux membres ont accepté la transaction. */
    ACCEPTEE,

    /** L'énergie a été livrée et le paiement effectué. */
    EXECUTEE,

    /** La transaction a été annulée par un membre ou par le marché. */
    ANNULEE,

    /** Le réseau a refusé le flux (capacité dépassée). */
    REJETEE_RESEAU;

    /**
     * Indique si la transaction ne peut plus changer d'état.
     *
     * @return {@code true} si l'état est final
     */
    public boolean estFinal() {
        return this == EXECUTEE || this == ANNULEE || this == REJETEE_RESEAU;
    }

    /**
     * Indique si le passage de cet état vers un autre est autorisé.
     *
     * @param suivant état souhaité
     * @return {@code true} si la transition est permise
     */
    public boolean peutPasserA(StatutTransaction suivant) {
        if (suivant == null || estFinal()) {
            return false;
        }
        if (this == PROPOSEE) {
            return suivant == ACCEPTEE || suivant == ANNULEE || suivant == REJETEE_RESEAU;
        }
        return suivant == EXECUTEE || suivant == ANNULEE || suivant == REJETEE_RESEAU;
    }
}
