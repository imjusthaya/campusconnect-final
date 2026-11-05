package campusconnect.service;

import campusconnect.model.ServiceRequest;
import java.util.Comparator;
import java.util.Locale;

/** Ways to sort the request list. Each constant carries its own Comparator. */
public enum RequestSort {
    /** Oldest ticket first. */
    TICKET(Comparator.comparingLong(ServiceRequest::getRequestId)),
    /** Priority 5 first; equal priorities keep entry order. */
    PRIORITY_HIGH_FIRST(Comparator.comparingInt(ServiceRequest::getPriority).reversed()
            .thenComparingLong(ServiceRequest::getRequestId)),
    /** Student name A-Z, ignoring upper/lower case. */
    STUDENT_NAME(Comparator.comparing((ServiceRequest r) -> r.getStudent().getName().toLowerCase(Locale.ROOT))
            .thenComparingLong(ServiceRequest::getRequestId)),
    /** Shortest estimate first. */
    SHORTEST_ESTIMATE(Comparator.comparingInt(ServiceRequest::estimateDays)
            .thenComparingLong(ServiceRequest::getRequestId));

    private final Comparator<ServiceRequest> comparator;

    RequestSort(Comparator<ServiceRequest> comparator) {
        this.comparator = comparator;
    }

    public Comparator<ServiceRequest> comparator() {
        return comparator;
    }
}
