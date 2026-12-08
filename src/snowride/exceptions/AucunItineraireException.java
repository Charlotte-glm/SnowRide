package snowride.exceptions;

/**
 * Lancée quand aucun chemin ne permet d'aller du départ à l'arrivée
 * en respectant les critères de l'usager (pistes fermées, niveau trop bas...).
 * C'est une exception vérifiée : l'appelant doit la traiter et prévenir l'usager.
 */
public class AucunItineraireException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Crée l'exception avec le message à afficher à l'usager. */
    public AucunItineraireException(String message) {
        super(message);
    }
}