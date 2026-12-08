package snowride.exceptions;

/**
 * Lancée quand les données d'un domaine sont fausses : fichier CSV illisible,
 * identifiant en double, point inconnu, piste qui monte...
 * Le domaine n'est alors pas chargé.
 */
public class DonneesInvalidesException extends Exception {
    private static final long serialVersionUID = 1L;


    /** Crée l'exception avec un message qui explique l'erreur. */
    public DonneesInvalidesException(String message) {
        super(message);
    }


    /** Même chose, en gardant l'erreur d'origine (par exemple une erreur de lecture de fichier). */
    public DonneesInvalidesException(String message, Throwable cause) {
        super(message, cause);
    }
}