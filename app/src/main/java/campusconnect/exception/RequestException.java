package campusconnect.exception;

/**
 * Base class for every expected CampusConnect problem (bad input, missing record, broken rule).
 * It is a checked exception, so callers such as the future Swing screens must handle it
 * and can show its message to the user.
 */
public class RequestException extends Exception {
    private static final long serialVersionUID = 1L;

    public RequestException(String message) {
        super(message);
    }
}
