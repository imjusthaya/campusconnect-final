package campusconnect_tsa2;

/** A request for an academic or enrollment-related document. */
public final class DocumentRequest extends ServiceRequest {
    private static final int BASE_DAYS = 2;

    public DocumentRequest(Student student, int priority, String description) {
        super(student, "DOCUMENT", priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
