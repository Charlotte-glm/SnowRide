package snowride.exceptions;

/**
 * Lancée quand on cherche un point, une piste, une remontée ou un équipement
 * avec un identifiant qui n'existe pas dans le domaine.
 */
public class ElementIntrouvableException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Crée l'exception avec le message à afficher, par exemple "Point inconnu : X". */
    public ElementIntrouvableException(String message) {
        super(message);
    }
}