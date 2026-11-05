package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A request about enrollment or course-registration concerns (base 3 days). */
public final class EnrollmentRequest extends ServiceRequest {
    private static final int BASE_DAYS = 3;

    public EnrollmentRequest(Student student, int priority, String description) throws ValidationException {
        super(student, RequestCategory.ENROLLMENT, priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
