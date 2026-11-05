package campusconnect.service;

import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Immutable summary of all stored requests (same figures as the TSA2 summary, plus status counts). */
public final class RequestSummary {
    private final int totalRequests;
    private final Map<RequestCategory, Integer> categoryCounts;
    private final Map<RequestStatus, Integer> statusCounts;
    private final double averageEstimatedDays;
    private final ServiceRequest highestPriorityRequest;

    RequestSummary(int totalRequests, Map<RequestCategory, Integer> categoryCounts,
                   Map<RequestStatus, Integer> statusCounts, double averageEstimatedDays,
                   ServiceRequest highestPriorityRequest) {
        this.totalRequests = totalRequests;
        this.categoryCounts = Collections.unmodifiableMap(new EnumMap<>(categoryCounts));
        this.statusCounts = Collections.unmodifiableMap(new EnumMap<>(statusCounts));
        this.averageEstimatedDays = averageEstimatedDays;
        this.highestPriorityRequest = highestPriorityRequest;
    }

    public int getTotalRequests() { return totalRequests; }
    /** Always contains all four categories, even with a count of 0. */
    public Map<RequestCategory, Integer> getCategoryCounts() { return categoryCounts; }
    /** Always contains all three statuses, even with a count of 0. */
    public Map<RequestStatus, Integer> getStatusCounts() { return statusCounts; }
    /** 0.0 when there are no requests. */
    public double getAverageEstimatedDays() { return averageEstimatedDays; }
    /** First entered request with the greatest priority, or null when there are no requests. */
    public ServiceRequest getHighestPriorityRequest() { return highestPriorityRequest; }
}
