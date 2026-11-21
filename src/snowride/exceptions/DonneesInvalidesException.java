package snowride.exceptions;

public class DonneesInvalidesException extends Exception {
    private static final long serialVersionUID = 1L;


    public DonneesInvalidesException(String message) {
        super(message);
    }


    public DonneesInvalidesException(String message, Throwable cause) {
        super(message, cause);
    }
}
