package campusconnect.service;

import campusconnect.exception.NotFoundException;
import campusconnect.exception.RequestException;
import campusconnect.exception.RuleViolationException;
import campusconnect.exception.ValidationException;
import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import campusconnect.model.Validator;
import campusconnect.repository.RequestRepository;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * All CampusConnect business rules live here. Screens and tests call this class;
 * it talks to storage only through RequestRepository (no SQL, no Swing).
 *
 * Rules kept from TSA1/TSA2: categories, priority 1-5, estimate days (priority 5 removes one day
 * when the base is above 1, never below 1), the first entered request wins a priority tie.
 *
 * Rules added here (TENTATIVE until confirmed): statuses PENDING -> IN_PROGRESS -> COMPLETED,
 * Process Next takes the PENDING request with the highest priority (earliest entered on a tie)
 * and moves it to IN_PROGRESS, and deleting is allowed in any status.
 */
public final class RequestService {
    private static final Pattern TICKET = Pattern.compile("^CC-(\\d{1,18})$");

    private final RequestRepository repository;

    public RequestService(RequestRepository repository) {
        if (repository == null) throw new IllegalArgumentException("Repository is required.");
        this.repository = repository;
    }

    // ------------------------------------------------------------------ add

    /**
     * Stores a new PENDING request. The student is created if the ID is new. If the ID already exists
     * with a different name, the request is rejected so a name cannot change silently.
     * Everything is checked before anything is stored, so a rejected request leaves no trace.
     */
    public ServiceRequest submitRequest(String studentId, String studentName, String category,
                                        int priority, String description) throws RequestException {
        Student typed = new Student(studentId, studentName);
        ServiceRequest request = ServiceRequest.create(typed, category, priority, description);

        final ServiceRequest checked = request;
        // One transaction: a new student and the request are stored together, or neither is stored.
        return repository.inTransaction(() -> {
            ServiceRequest toStore = checked;
            Optional<Student> existing = repository.findStudent(typed.getStudentId());
            if (existing.isPresent()) {
                if (!existing.get().getName().equalsIgnoreCase(typed.getName())) {
                    throw new RuleViolationException("Student ID " + typed.getStudentId() + " is already registered as \""
                            + existing.get().getName() + "\".");
                }
                // Use the stored student so the same person is always the same object.
                toStore = ServiceRequest.create(existing.get(), category, priority, description);
            } else {
                repository.saveStudent(typed);
            }
            return repository.saveRequest(toStore);
        });
    }

    // ------------------------------------------------------------------ find, search, list

    /** Finds a request by ticket text such as CC-0001 (letter case and spaces do not matter). */
    public ServiceRequest findByTicket(String ticket) throws RequestException {
        String clean = Validator.requireText(ticket, "Ticket number").toUpperCase(Locale.ROOT);
        Matcher matcher = TICKET.matcher(clean);
        if (!matcher.matches()) {
            throw new ValidationException("Ticket number must look like CC-0001.");
        }
        long id = Long.parseLong(matcher.group(1));
        return repository.findRequest(id)
                .orElseThrow(() -> new NotFoundException("Ticket " + ServiceRequest.formatTicket(id) + " was not found."));
    }

    /** Requests whose ticket, student ID, student name or description contains the keyword. Blank = all. */
    public List<ServiceRequest> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return repository.findAllRequests().stream()
                .filter(r -> key.isEmpty()
                        || r.getTicketNumber().toLowerCase(Locale.ROOT).contains(key)
                        || r.getStudent().getStudentId().toLowerCase(Locale.ROOT).contains(key)
                        || r.getStudent().getName().toLowerCase(Locale.ROOT).contains(key)
                        || r.getDescription().toLowerCase(Locale.ROOT).contains(key))
                .sorted(RequestSort.TICKET.comparator())
                .collect(Collectors.toList());
    }

    /** Lists requests. A null status or category means "any". A null sort means oldest first. */
    public List<ServiceRequest> list(RequestStatus status, RequestCategory category, RequestSort sort) {
        RequestSort order = (sort == null) ? RequestSort.TICKET : sort;
        return repository.findAllRequests().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> category == null || r.getCategory() == category)
                .sorted(order.comparator())
                .collect(Collectors.toList());
    }

    /**
     * Search, filter and sort in one call (what the Requests screen needs).
     * A blank keyword, null status or null category means "any"; a null sort means oldest first.
     */
    public List<ServiceRequest> find(String keyword, RequestStatus status, RequestCategory category,
                                     RequestSort sort) {
        RequestSort order = (sort == null) ? RequestSort.TICKET : sort;
        return search(keyword).stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> category == null || r.getCategory() == category)
                .sorted(order.comparator())
                .collect(Collectors.toList());
    }

    public List<Student> listStudents() {
        return repository.findAllStudents().stream()
                .sorted(Comparator.comparing((Student s) -> s.getName().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ status, process, delete

    /** Moves a request to the next status. Only PENDING -> IN_PROGRESS -> COMPLETED is allowed. */
    public ServiceRequest updateStatus(String ticket, RequestStatus newStatus) throws RequestException {
        if (newStatus == null) throw new ValidationException("Status is required.");
        ServiceRequest request = findByTicket(ticket);
        request.moveTo(newStatus);
        repository.saveRequest(request);
        return request;
    }

    /**
     * Process Next: picks the PENDING request with the highest priority (earliest entered on a tie)
     * and moves it to IN_PROGRESS. IN_PROGRESS and COMPLETED requests are never picked again.
     */
    public ProcessResult processNext() throws RequestException {
        return repository.inTransaction(this::pickNext);
    }

    private ProcessResult pickNext() throws RequestException {
        Optional<ServiceRequest> next = repository.findAllRequests().stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING)
                .min(RequestSort.PRIORITY_HIGH_FIRST.comparator());
        if (!next.isPresent()) return ProcessResult.nothingWaiting();
        ServiceRequest request = next.get();
        request.moveTo(RequestStatus.IN_PROGRESS);
        repository.saveRequest(request);
        return ProcessResult.processed(request);
    }

    /** Deletes a request in any status. The ticket number is never reused. The student record stays. */
    public ServiceRequest deleteRequest(String ticket) throws RequestException {
        ServiceRequest request = findByTicket(ticket);
        if (!repository.deleteRequest(request.getRequestId())) {
            throw new NotFoundException("Ticket " + request.getTicketNumber() + " was not found.");
        }
        return request;
    }

    // ------------------------------------------------------------------ summary

    public RequestSummary getSummary() {
        List<ServiceRequest> all = repository.findAllRequests();
        Map<RequestCategory, Integer> categories = new EnumMap<>(RequestCategory.class);
        for (RequestCategory c : RequestCategory.values()) categories.put(c, 0);
        Map<RequestStatus, Integer> statuses = new EnumMap<>(RequestStatus.class);
        for (RequestStatus s : RequestStatus.values()) statuses.put(s, 0);

        int totalDays = 0;
        ServiceRequest highest = null;
        for (ServiceRequest r : all) {
            categories.merge(r.getCategory(), 1, Integer::sum);
            statuses.merge(r.getStatus(), 1, Integer::sum);
            totalDays += r.estimateDays();
            // strictly greater, so the first entered request wins a tie (TSA1 behavior)
            if (highest == null || r.getPriority() > highest.getPriority()) highest = r;
        }
        double average = all.isEmpty() ? 0.0 : (double) totalDays / all.size();
        return new RequestSummary(all.size(), categories, statuses, average, highest);
    }
}
