package campusconnect.model;

/**
 * Lifecycle of a service request.
 * Allowed changes only: PENDING -> IN_PROGRESS -> COMPLETED. Nothing moves backward or skips a step.
 * (TENTATIVE: the exact status names and transitions are not yet confirmed by the course.)
 */
public enum RequestStatus {
    PENDING, IN_PROGRESS, COMPLETED;

    public boolean canMoveTo(RequestStatus next) {
        switch (this) {
            case PENDING: return next == IN_PROGRESS;
            case IN_PROGRESS: return next == COMPLETED;
            default: return false;
        }
    }
}
