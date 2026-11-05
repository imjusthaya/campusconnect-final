package campusconnect.exception;

/** Input is missing or out of range (blank text, priority outside 1-5, unknown category, bad ticket format). */
public class ValidationException extends RequestException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
