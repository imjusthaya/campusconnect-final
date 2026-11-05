package campusconnect_tsa2;

/** A request about enrollment or course-registration concerns. */
public final class EnrollmentRequest extends ServiceRequest {
    private static final int BASE_DAYS = 3;

    public EnrollmentRequest(Student student, int priority, String description) {
        super(student, "ENROLLMENT", priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
