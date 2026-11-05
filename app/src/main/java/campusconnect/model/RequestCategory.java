package campusconnect.model;

import campusconnect.exception.ValidationException;
import java.util.Locale;

/** The four approved service categories. */
public enum RequestCategory {
    ENROLLMENT, DOCUMENT, PAYMENT, ADVISING;

    /** Accepts any letter case and surrounding spaces, e.g. " enrollment ". */
    public static RequestCategory parse(String text) throws ValidationException {
        String clean = Validator.requireText(text, "Category").toUpperCase(Locale.ROOT);
        for (RequestCategory category : values()) {
            if (category.name().equals(clean)) return category;
        }
        throw new ValidationException("Category must be ENROLLMENT, DOCUMENT, PAYMENT or ADVISING.");
    }
}
