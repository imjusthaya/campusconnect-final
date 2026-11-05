package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A request for an academic or enrollment-related document (base 2 days). */
public final class DocumentRequest extends ServiceRequest {
    private static final int BASE_DAYS = 2;

    public DocumentRequest(Student student, int priority, String description) throws ValidationException {
        super(student, RequestCategory.DOCUMENT, priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
