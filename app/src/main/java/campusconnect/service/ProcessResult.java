package campusconnect.service;

import campusconnect.model.ServiceRequest;

/** Answer to "Process Next". Having nothing to process is a normal result, not an error. */
public final class ProcessResult {
    private final boolean processed;
    private final ServiceRequest request;
    private final String message;

    private ProcessResult(boolean processed, ServiceRequest request, String message) {
        this.processed = processed;
        this.request = request;
        this.message = message;
    }

    static ProcessResult processed(ServiceRequest request) {
        return new ProcessResult(true, request, request.getTicketNumber() + " is now IN_PROGRESS ("
                + request.getStudent().getName() + ", priority " + request.getPriority() + ").");
    }

    static ProcessResult nothingWaiting() {
        return new ProcessResult(false, null, "No PENDING requests are waiting.");
    }

    public boolean isProcessed() { return processed; }
    public ServiceRequest getRequest() { return request; }
    public String getMessage() { return message; }
}
