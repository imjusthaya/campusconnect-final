package campusconnect.exception;

/** A ticket that was asked for does not exist. */
public class NotFoundException extends RequestException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
