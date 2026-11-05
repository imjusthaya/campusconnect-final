package campusconnect_tsa2;

/** A request concerning tuition payments, posting, or assessment. */
public final class PaymentConcern extends ServiceRequest {
    private static final int BASE_DAYS = 1;

    public PaymentConcern(Student student, int priority, String description) {
        super(student, "PAYMENT", priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
