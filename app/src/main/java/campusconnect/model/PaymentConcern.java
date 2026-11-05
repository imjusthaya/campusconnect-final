package campusconnect.model;

import campusconnect.exception.ValidationException;

/** A request concerning tuition payments, posting, or assessment (base 1 day). */
public final class PaymentConcern extends ServiceRequest {
    private static final int BASE_DAYS = 1;

    public PaymentConcern(Student student, int priority, String description) throws ValidationException {
        super(student, RequestCategory.PAYMENT, priority, description);
    }

    @Override
    public int estimateDays() {
        return applyPriorityAdjustment(BASE_DAYS);
    }
}
