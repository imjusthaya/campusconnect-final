package campusconnect.model;

import campusconnect.exception.RuleViolationException;
import campusconnect.exception.ValidationException;

/**
 * Common state and behavior shared by all CampusConnect service requests (same rules as TSA2).
 * Each subclass supplies its own base estimate. A new request starts PENDING.
 * The ticket number is built from the request ID, so it stays unique and stable after a restart.
 */
public abstract class ServiceRequest implements Prioritizable {
    public static final int MIN_PRIORITY = 1;
    public static final int MAX_PRIORITY = 5;
    /** Longest description the database column can store. */
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    private long requestId;              // 0 until the repository assigns it
    private final Student student;
    private final RequestCategory category;
    private final int priority;
    private final String description;
    private RequestStatus status = RequestStatus.PENDING;

    protected ServiceRequest(Student student, RequestCategory category, int priority, String description)
            throws ValidationException {
        if (student == null) throw new ValidationException("Student is required.");
        if (priority < MIN_PRIORITY || priority > MAX_PRIORITY) {
            throw new ValidationException("Priority must be between " + MIN_PRIORITY + " and " + MAX_PRIORITY + ".");
        }
        this.student = student;
        this.category = category;
        this.priority = priority;
        this.description = Validator.requireText(description, "Description", MAX_DESCRIPTION_LENGTH);
    }

    /** Creates the right subclass for the category (any letter case). */
    public static ServiceRequest create(Student student, String category, int priority, String description)
            throws ValidationException {
        switch (RequestCategory.parse(category)) {
            case ENROLLMENT: return new EnrollmentRequest(student, priority, description);
            case DOCUMENT: return new DocumentRequest(student, priority, description);
            case PAYMENT: return new PaymentConcern(student, priority, description);
            default: return new AdvisingRequest(student, priority, description);
        }
    }

    /** Called once by the repository when the request is first stored. */
    public void assignId(long id) {
        if (requestId != 0) throw new IllegalStateException("Request ID is already assigned.");
        requestId = id;
    }

    /** Moves to the next status if the change is allowed; otherwise nothing changes. */
    public void moveTo(RequestStatus next) throws RuleViolationException {
        if (next == null) throw new IllegalArgumentException("Status is required.");
        if (!status.canMoveTo(next)) {
            throw new RuleViolationException("Ticket " + getTicketNumber() + " cannot change from "
                    + status + " to " + next + ".");
        }
        status = next;
    }

    /** Each concrete request type supplies its own estimate. */
    public abstract int estimateDays();

    /** Priority 5 removes one day when the base is more than 1; the result is never below 1. */
    protected final int applyPriorityAdjustment(int baseDays) {
        if (baseDays < 1) {
            throw new IllegalArgumentException("Base estimate must be at least one working day.");
        }
        if (isHighPriority() && baseDays > 1) {
            return baseDays - 1;
        }
        return baseDays;
    }

    public long getRequestId() { return requestId; }

    /** Display form such as CC-0001, or "(not saved)" before the request is stored. */
    public String getTicketNumber() {
        return requestId == 0 ? "(not saved)" : formatTicket(requestId);
    }

    public static String formatTicket(long id) {
        return String.format("CC-%04d", id);
    }

    public Student getStudent() { return student; }
    public RequestCategory getCategory() { return category; }
    @Override public int getPriority() { return priority; }
    @Override public boolean isHighPriority() { return priority == MAX_PRIORITY; }
    public String getDescription() { return description; }
    public RequestStatus getStatus() { return status; }

    @Override
    public String toString() {
        return getTicketNumber() + " / " + student + " / " + category + " / priority " + priority
                + " / " + status + " / " + estimateDays() + " day(s)";
    }
}
