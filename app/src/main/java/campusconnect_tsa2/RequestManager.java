package campusconnect_tsa2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Coordinates request objects and provides summary data without printing to the console. */
public final class RequestManager {
    private final List<ServiceRequest> requests = new ArrayList<>();

    public void addRequest(ServiceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }
        requests.add(request);
    }

    public List<ServiceRequest> getRequests() {
        return Collections.unmodifiableList(new ArrayList<>(requests));
    }

    public int getRequestCount() {
        return requests.size();
    }

    public Map<String, Integer> getCategoryCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("ENROLLMENT", 0);
        counts.put("DOCUMENT", 0);
        counts.put("PAYMENT", 0);
        counts.put("ADVISING", 0);
        for (ServiceRequest request : requests) {
            counts.put(request.getCategory(), counts.get(request.getCategory()) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    /** Returns the first request with the greatest priority, matching TSA1 tie behavior. */
    public ServiceRequest getHighestPriorityRequest() {
        if (requests.isEmpty()) {
            return null;
        }
        ServiceRequest highest = requests.get(0);
        for (int i = 1; i < requests.size(); i++) {
            ServiceRequest candidate = requests.get(i);
            if (candidate.getPriority() > highest.getPriority()) {
                highest = candidate;
            }
        }
        return highest;
    }

    public double getAverageEstimatedDays() {
        if (requests.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (ServiceRequest request : requests) {
            total += request.estimateDays();
        }
        return (double) total / requests.size();
    }
}
