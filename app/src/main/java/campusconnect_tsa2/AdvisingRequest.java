package campusconnect_tsa2;

/** A request for academic or program advising. */
public final class AdvisingRequest extends ServiceRequest {
    private static final int BASE_DAYS = 4;

    public AdvisingRequest(Student student, int priority, String description) {
        super(student, "ADVISING", priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
