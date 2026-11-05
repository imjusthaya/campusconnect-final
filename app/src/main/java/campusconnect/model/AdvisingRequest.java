package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A request for academic or program advising (base 4 days). */
public final class AdvisingRequest extends ServiceRequest {
    private static final int BASE_DAYS = 4;

    public AdvisingRequest(Student student, int priority, String description) throws ValidationException {
        super(student, RequestCategory.ADVISING, priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
