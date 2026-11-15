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

    /**
     * Same as requireText, and also rejects text longer than the database column can hold.
     * Checking here gives a clear message instead of a database error.
     */
    public static String requireText(String value, String fieldName, int maxLength) throws ValidationException {
        String clean = requireText(value, fieldName);
        if (clean.length() > maxLength) {
            throw new ValidationException(fieldName + " is too long (" + clean.length() + " characters). The most allowed is "
                    + maxLength + ".");
        }
        return clean;
    }
}
