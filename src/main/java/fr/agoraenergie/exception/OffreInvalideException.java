package fr.agoraenergie.exception;

public class OffreInvalideException extends AgoraEnergieException {

    private final String motif;
    
    public OffreInvalideException(String motif) {
        super("Offre invalide : " + motif);
        this.motif = motif;
    }

    public String getMotif() {
        return motif;
    }
}
