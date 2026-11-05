package campusconnect.model;

import campusconnect.exception.ValidationException;

/** Small shared checks used by the model and service classes. */
public final class Validator {
    private Validator() { }

    /** Returns the trimmed text, or throws if it is null or blank. */
    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }
}
