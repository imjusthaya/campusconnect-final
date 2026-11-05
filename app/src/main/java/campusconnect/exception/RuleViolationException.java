package campusconnect.exception;

/** The action is not allowed in the current state (forbidden status change, student ID already used by another name). */
public class RuleViolationException extends RequestException {
    private static final long serialVersionUID = 1L;

    public RuleViolationException(String message) {
        super(message);
    }
}
