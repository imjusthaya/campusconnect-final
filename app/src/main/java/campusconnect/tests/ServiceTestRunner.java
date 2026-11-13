package campusconnect.tests;

import campusconnect.exception.NotFoundException;
import campusconnect.exception.RuleViolationException;
import campusconnect.exception.ValidationException;
import campusconnect.model.AdvisingRequest;
import campusconnect.model.DocumentRequest;
import campusconnect.model.EnrollmentRequest;
import campusconnect.model.PaymentConcern;
import campusconnect.model.Prioritizable;
import campusconnect.model.RequestCategory;
import campusconnect.model.RequestStatus;
import campusconnect.model.ServiceRequest;
import campusconnect.model.Student;
import campusconnect.repository.InMemoryRequestRepository;
import campusconnect.service.ProcessResult;
import campusconnect.service.RequestService;
import campusconnect.service.RequestSort;
import campusconnect.service.RequestSummary;
import java.util.List;

/**
 * Dependency-free tests for the CampusConnect service layer (no JUnit needed).
 * Each test builds its own empty service, so tests cannot affect each other.
 * Run this file in NetBeans: right-click ServiceTestRunner.java > Run File.
 */
public final class ServiceTestRunner {
    private static int passed;
    private static int failed;

    private ServiceTestRunner() { }

    /** A test body that may throw any exception. */
    private interface Body { void run() throws Exception; }

    public static void main(String[] args) {
        // --- TSA1/TSA2 rules carried over to the new service ---
        run("REG-1 normal enrollment request: CC-0001, PENDING, 3 days", ServiceTestRunner::normalEnrollment);
        run("REG-2 blank student ID / name / description rejected, nothing stored", ServiceTestRunner::blankFieldsRejected);
        run("REG-3 priority 0 and 6 rejected; 1 and 5 accepted", ServiceTestRunner::priorityBounds);
        run("REG-4 estimates per category, priority 5 reduction, one-day floor", ServiceTestRunner::categoryRules);
        run("REG-5 summary: counts 2/1/1/1, average 2.40, highest 202567665", ServiceTestRunner::summaryMatchesTsa2);
        run("REG-6 equal highest priority: first entered request wins", ServiceTestRunner::summaryTieFirstWins);
        run("POLY-1 mixed subtype array dispatches each estimate", ServiceTestRunner::mixedSubtypeArray);
        run("POLY-2 upcast reference and Prioritizable interface dispatch correctly", ServiceTestRunner::upcastDispatch);
        // --- validation ---
        run("VAL-1 unknown or blank category rejected; any letter case accepted", ServiceTestRunner::categoryParsing);
        run("VAL-2 text is trimmed", ServiceTestRunner::textTrimmed);
        run("VAL-3 student ID reused: same name shares the student, different name rejected",
                ServiceTestRunner::studentIdReuse);
        // --- tickets ---
        run("TKT-1 tickets are sequential CC-0001, CC-0002 and never reused after delete", ServiceTestRunner::ticketNumbers);
        // --- search, list, sort ---
        run("SRCH-1 search by ticket, student ID, name, description; found and not found", ServiceTestRunner::searchWorks);
        run("SRCH-2 search, status filter, category filter and sort work together", ServiceTestRunner::combinedFind);
        run("LIST-1 list shows everything; refresh after changes shows the current state", ServiceTestRunner::listAndRefresh);
        run("LIST-2 filter by category and status", ServiceTestRunner::filters);
        run("LIST-3 sort by priority, student name, shortest estimate", ServiceTestRunner::sorting);
        // --- status ---
        run("STAT-1 allowed changes: PENDING -> IN_PROGRESS -> COMPLETED", ServiceTestRunner::allowedTransitions);
        run("STAT-2 forbidden changes rejected and nothing changes", ServiceTestRunner::forbiddenTransitions);
        run("STAT-3 unknown or badly formatted ticket", ServiceTestRunner::unknownTickets);
        // --- delete ---
        run("DEL-1 delete removes the request; repeat and unknown delete rejected", ServiceTestRunner::deleteWorks);
        run("DEL-2 delete works in every status; student record stays", ServiceTestRunner::deleteAnyStatus);
        // --- process next ---
        run("PN-1 Process Next takes the highest priority first", ServiceTestRunner::processHighestPriority);
        run("PN-2 equal priority: earliest entered goes first", ServiceTestRunner::processTieEarliest);
        run("PN-3 empty queue gives a message, not an error", ServiceTestRunner::processEmptyQueue);
        run("PN-4 repeated processing works through the queue then stops", ServiceTestRunner::processRepeated);
        run("PN-5 only PENDING requests are picked", ServiceTestRunner::processSkipsNonPending);
        // --- summary, safety ---
        run("RPT-1 summary tracks status counts after changes", ServiceTestRunner::summaryStatusCounts);
        run("RPT-2 summary of an empty system", ServiceTestRunner::summaryEmpty);
        run("SEC-1 quotes and SQL-like text are stored as plain data", ServiceTestRunner::quoteLikeText);

        System.out.println("\nTest results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    // ================================================================== tests

    private static void normalEnrollment() throws Exception {
        RequestService s = newService();
        ServiceRequest r = s.submitRequest("202511656", "Maxine Leslie Robinos", "ENROLLMENT", 1, "entrance scholarship");
        check(r.getCategory() == RequestCategory.ENROLLMENT, "category should be ENROLLMENT");
        check(r.estimateDays() == 3, "priority-1 enrollment should estimate 3 days");
        check(r.getTicketNumber().equals("CC-0001"), "first ticket should be CC-0001");
        check(r.getStatus() == RequestStatus.PENDING, "a new request starts PENDING");
    }

    private static void blankFieldsRejected() throws Exception {
        RequestService s = newService();
        expect(ValidationException.class, () -> s.submitRequest("   ", "Ana", "DOCUMENT", 2, "transcript"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "", "DOCUMENT", 2, "transcript"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "DOCUMENT", 2, "  "));
        expect(ValidationException.class, () -> s.submitRequest(null, "Ana", "DOCUMENT", 2, "transcript"));
        check(s.search("").isEmpty() && s.listStudents().isEmpty(), "rejected requests must leave no trace");
    }

    private static void priorityBounds() throws Exception {
        RequestService s = newService();
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "PAYMENT", 0, "x"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "PAYMENT", 6, "x"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "PAYMENT", -3, "x"));
        check(s.listStudents().isEmpty(), "a failed request must not register the student");
        s.submitRequest("S1", "Ana", "PAYMENT", 1, "x");
        s.submitRequest("S1", "Ana", "PAYMENT", 5, "y");
        check(s.search("").size() == 2, "priorities 1 and 5 are accepted");
    }

    private static void categoryRules() throws Exception {
        RequestService s = newService();
        int[][] expected = {{3, 3, 3, 3, 2}, {2, 2, 2, 2, 1}, {1, 1, 1, 1, 1}, {4, 4, 4, 4, 3}};
        String[] categories = {"ENROLLMENT", "DOCUMENT", "PAYMENT", "ADVISING"};
        for (int c = 0; c < categories.length; c++) {
            for (int p = 1; p <= 5; p++) {
                ServiceRequest r = s.submitRequest("S" + c + p, "Student " + c + p, categories[c], p, "test");
                check(r.estimateDays() == expected[c][p - 1], categories[c] + " priority " + p
                        + " should be " + expected[c][p - 1] + " but was " + r.estimateDays());
            }
        }
    }

    private static void summaryMatchesTsa2() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        RequestSummary sum = s.getSummary();
        check(sum.getTotalRequests() == 5, "5 requests");
        check(sum.getCategoryCounts().get(RequestCategory.ENROLLMENT) == 2, "2 enrollment");
        check(sum.getCategoryCounts().get(RequestCategory.DOCUMENT) == 1, "1 document");
        check(sum.getCategoryCounts().get(RequestCategory.PAYMENT) == 1, "1 payment");
        check(sum.getCategoryCounts().get(RequestCategory.ADVISING) == 1, "1 advising");
        check(sum.getHighestPriorityRequest().getStudent().getStudentId().equals("202567665"), "highest-priority student");
        check(Math.abs(sum.getAverageEstimatedDays() - 2.40) < 0.000001, "average should be 2.40");
    }

    private static void summaryTieFirstWins() throws Exception {
        RequestService s = newService();
        s.submitRequest("A", "First", "DOCUMENT", 4, "one");
        s.submitRequest("B", "Second", "PAYMENT", 4, "two");
        s.submitRequest("C", "Low", "PAYMENT", 1, "three");
        check(s.getSummary().getHighestPriorityRequest().getStudent().getStudentId().equals("A"),
                "first entered of the equal priorities should win");
    }

    private static void mixedSubtypeArray() throws Exception {
        Student student = new Student("S-200", "Polymorphism Student");
        ServiceRequest[] requests = {
            new EnrollmentRequest(student, 1, "enrollment"),
            new PaymentConcern(student, 5, "payment"),
            new AdvisingRequest(student, 5, "advising"),
            new DocumentRequest(student, 5, "document")
        };
        int[] expected = {3, 1, 3, 1};
        for (int i = 0; i < requests.length; i++) {
            check(requests[i].estimateDays() == expected[i],
                    requests[i].getClass().getSimpleName() + " should dispatch to its own estimate");
        }
    }

    private static void upcastDispatch() throws Exception {
        ServiceRequest request = new AdvisingRequest(new Student("S-300", "Upcast Student"), 1, "academic plan");
        check(request instanceof AdvisingRequest, "object stays an AdvisingRequest after upcasting");
        check(request.estimateDays() == 4, "superclass reference calls the AdvisingRequest estimate");
        Prioritizable p = request;
        check(!p.isHighPriority() && p.getPriority() == 1, "interface reference reports priority 1, not high");
    }

    private static void categoryParsing() throws Exception {
        RequestService s = newService();
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "LIBRARY", 2, "x"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", "  ", 2, "x"));
        expect(ValidationException.class, () -> s.submitRequest("S1", "Ana", null, 2, "x"));
        check(s.submitRequest("S1", "Ana", " advising ", 2, "x").getCategory() == RequestCategory.ADVISING,
                "lower case with spaces is accepted");
    }

    private static void textTrimmed() throws Exception {
        RequestService s = newService();
        ServiceRequest r = s.submitRequest("  S1  ", "  Ana Cruz  ", "DOCUMENT", 2, "  transcript  ");
        check(r.getStudent().getStudentId().equals("S1"), "ID trimmed");
        check(r.getStudent().getName().equals("Ana Cruz"), "name trimmed");
        check(r.getDescription().equals("transcript"), "description trimmed");
    }

    private static void studentIdReuse() throws Exception {
        RequestService s = newService();
        ServiceRequest a = s.submitRequest("S1", "Ana Cruz", "DOCUMENT", 2, "transcript");
        ServiceRequest b = s.submitRequest("S1", "ana cruz", "PAYMENT", 3, "fee");
        check(a.getStudent() == b.getStudent(), "the same student object is shared");
        check(s.listStudents().size() == 1, "one student record");
        expect(RuleViolationException.class, () -> s.submitRequest("S1", "Someone Else", "PAYMENT", 3, "fee"));
        check(s.search("").size() == 2, "the rejected request was not stored");
    }

    private static void ticketNumbers() throws Exception {
        RequestService s = newService();
        ServiceRequest a = s.submitRequest("S1", "Ana", "DOCUMENT", 2, "a");
        ServiceRequest b = s.submitRequest("S2", "Ben", "DOCUMENT", 2, "b");
        check(a.getTicketNumber().equals("CC-0001") && b.getTicketNumber().equals("CC-0002"), "sequential tickets");
        s.deleteRequest("CC-0002");
        ServiceRequest c = s.submitRequest("S3", "Cy", "DOCUMENT", 2, "c");
        check(c.getTicketNumber().equals("CC-0003"), "a deleted ticket number is not reused");
    }

    private static void searchWorks() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        check(s.search("cc-0003").size() == 1, "search by ticket, any letter case");
        check(s.search("202509578").get(0).getStudent().getName().equals("Daniel B. Buenaseda"), "search by student ID");
        check(s.search("MALALAD").size() == 1, "search by name part, any letter case");
        check(s.search("transcript").size() == 1, "search by description");
        check(s.search("nothing like this").isEmpty(), "not found gives an empty list, not an error");
        check(s.search("").size() == 5 && s.search(null).size() == 5, "blank search lists everything");
    }

    private static void combinedFind() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS);
        check(s.find("", null, null, null).size() == 5, "no conditions lists everything");
        check(s.find("justine", null, null, null).size() == 2, "keyword matches two students");
        List<ServiceRequest> advisingJustine = s.find("justine", null, RequestCategory.ADVISING, null);
        check(advisingJustine.size() == 1 && advisingJustine.get(0).getTicketNumber().equals("CC-0003"),
                "keyword plus category narrows to CC-0003");
        check(s.find("", RequestStatus.IN_PROGRESS, RequestCategory.ENROLLMENT, null).size() == 1,
                "status plus category");
        check(s.find("maxine", RequestStatus.PENDING, null, null).isEmpty(), "Maxine's request is IN_PROGRESS, not PENDING");
        check(s.find("", null, null, RequestSort.PRIORITY_HIGH_FIRST).get(0).getPriority() == 5, "sort applies after filtering");
    }

    private static void listAndRefresh() throws Exception {
        RequestService s = newService();
        check(s.list(null, null, null).isEmpty(), "empty at the start");
        loadTsa2Sample(s);
        check(s.list(null, null, null).size() == 5, "5 listed");
        s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS);
        s.deleteRequest("CC-0002");
        List<ServiceRequest> fresh = s.list(null, null, null);
        check(fresh.size() == 4, "list reflects the delete");
        check(fresh.get(0).getStatus() == RequestStatus.IN_PROGRESS, "list reflects the status change");
        check(fresh.get(0).getTicketNumber().equals("CC-0001"), "default order is oldest first");
    }

    private static void filters() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS);
        check(s.list(null, RequestCategory.ENROLLMENT, null).size() == 2, "2 enrollment");
        check(s.list(RequestStatus.IN_PROGRESS, null, null).size() == 1, "1 in progress");
        check(s.list(RequestStatus.PENDING, RequestCategory.ENROLLMENT, null).size() == 1, "1 pending enrollment");
        check(s.list(RequestStatus.COMPLETED, null, null).isEmpty(), "none completed");
    }

    private static void sorting() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        check(s.list(null, null, RequestSort.PRIORITY_HIGH_FIRST).get(0).getStudent().getStudentId().equals("202567665"),
                "priority 5 first");
        check(s.list(null, null, RequestSort.STUDENT_NAME).get(0).getStudent().getName().equals("Andrew Jarala"),
                "student names A-Z");
        List<ServiceRequest> shortest = s.list(null, null, RequestSort.SHORTEST_ESTIMATE);
        check(shortest.get(0).estimateDays() == 1 && shortest.get(shortest.size() - 1).estimateDays() == 3,
                "shortest estimate first");
        check(shortest.get(0).getTicketNumber().equals("CC-0002"), "equal estimates keep entry order");
    }

    private static void allowedTransitions() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "a");
        check(s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS).getStatus() == RequestStatus.IN_PROGRESS, "to IN_PROGRESS");
        check(s.updateStatus("cc-0001", RequestStatus.COMPLETED).getStatus() == RequestStatus.COMPLETED, "to COMPLETED");
    }

    private static void forbiddenTransitions() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "a");
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.COMPLETED)); // skip
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.PENDING));   // same
        check(s.findByTicket("CC-0001").getStatus() == RequestStatus.PENDING, "unchanged after rejections");
        s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS);
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.PENDING));   // backward
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS)); // repeat
        s.updateStatus("CC-0001", RequestStatus.COMPLETED);
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.PENDING));
        expect(RuleViolationException.class, () -> s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS));
        expect(ValidationException.class, () -> s.updateStatus("CC-0001", null));
    }

    private static void unknownTickets() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "a");
        expect(NotFoundException.class, () -> s.updateStatus("CC-0099", RequestStatus.IN_PROGRESS));
        expect(NotFoundException.class, () -> s.findByTicket("CC-0099"));
        expect(NotFoundException.class, () -> s.deleteRequest("CC-0099"));
        expect(ValidationException.class, () -> s.findByTicket("12"));
        expect(ValidationException.class, () -> s.findByTicket("CC-ABC"));
        expect(ValidationException.class, () -> s.findByTicket("  "));
        expect(ValidationException.class, () -> s.findByTicket(null));
    }

    private static void deleteWorks() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "a");
        s.submitRequest("S2", "Ben", "DOCUMENT", 2, "b");
        ServiceRequest gone = s.deleteRequest("CC-0001");
        check(gone.getTicketNumber().equals("CC-0001"), "the deleted request is returned");
        check(s.search("").size() == 1, "one left");
        expect(NotFoundException.class, () -> s.deleteRequest("CC-0001"));
        expect(NotFoundException.class, () -> s.findByTicket("CC-0001"));
    }

    private static void deleteAnyStatus() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "pending one");
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "progress one");
        s.submitRequest("S1", "Ana", "DOCUMENT", 2, "done one");
        s.updateStatus("CC-0002", RequestStatus.IN_PROGRESS);
        s.updateStatus("CC-0003", RequestStatus.IN_PROGRESS);
        s.updateStatus("CC-0003", RequestStatus.COMPLETED);
        s.deleteRequest("CC-0001");
        s.deleteRequest("CC-0002");
        s.deleteRequest("CC-0003");
        check(s.search("").isEmpty(), "all deleted");
        check(s.listStudents().size() == 1, "the student record stays");
    }

    private static void processHighestPriority() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "Low", "DOCUMENT", 1, "a");
        s.submitRequest("S2", "High", "DOCUMENT", 5, "b");
        s.submitRequest("S3", "Mid", "DOCUMENT", 3, "c");
        ProcessResult r = s.processNext();
        check(r.isProcessed(), "something was processed");
        check(r.getRequest().getStudent().getStudentId().equals("S2"), "priority 5 goes first");
        check(r.getRequest().getStatus() == RequestStatus.IN_PROGRESS, "moved to IN_PROGRESS");
        check(s.findByTicket("CC-0002").getStatus() == RequestStatus.IN_PROGRESS, "stored status matches");
        check(s.findByTicket("CC-0001").getStatus() == RequestStatus.PENDING, "others untouched");
    }

    private static void processTieEarliest() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "First", "DOCUMENT", 4, "a");
        s.submitRequest("S2", "Second", "PAYMENT", 4, "b");
        check(s.processNext().getRequest().getStudent().getStudentId().equals("S1"), "earliest entered wins the tie");
    }

    private static void processEmptyQueue() throws Exception {
        RequestService s = newService();
        ProcessResult r = s.processNext();
        check(!r.isProcessed() && r.getRequest() == null, "nothing processed");
        check(r.getMessage().contains("No PENDING"), "clear message expected");
    }

    private static void processRepeated() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "A", "DOCUMENT", 2, "a");
        s.submitRequest("S2", "B", "DOCUMENT", 5, "b");
        s.submitRequest("S3", "C", "DOCUMENT", 2, "c");
        String[] order = {"S2", "S1", "S3"};
        for (String id : order) {
            check(s.processNext().getRequest().getStudent().getStudentId().equals(id), "order should reach " + id);
        }
        check(!s.processNext().isProcessed(), "queue is now empty");
        check(!s.processNext().isProcessed(), "processing again still does nothing");
        check(s.list(RequestStatus.IN_PROGRESS, null, null).size() == 3, "all three are IN_PROGRESS, none repeated");
    }

    private static void processSkipsNonPending() throws Exception {
        RequestService s = newService();
        s.submitRequest("S1", "A", "DOCUMENT", 5, "already started");
        s.submitRequest("S2", "B", "DOCUMENT", 1, "waiting");
        s.updateStatus("CC-0001", RequestStatus.IN_PROGRESS);
        check(s.processNext().getRequest().getTicketNumber().equals("CC-0002"),
                "the IN_PROGRESS request is skipped even with higher priority");
        s.updateStatus("CC-0001", RequestStatus.COMPLETED);
        check(!s.processNext().isProcessed(), "completed and in-progress requests are never picked");
    }

    private static void summaryStatusCounts() throws Exception {
        RequestService s = newService();
        loadTsa2Sample(s);
        s.processNext();                                  // CC-0003 (priority 5) -> IN_PROGRESS
        s.updateStatus("CC-0003", RequestStatus.COMPLETED);
        s.processNext();                                  // CC-0004 (priority 2) -> IN_PROGRESS
        RequestSummary sum = s.getSummary();
        check(sum.getStatusCounts().get(RequestStatus.PENDING) == 3, "3 pending");
        check(sum.getStatusCounts().get(RequestStatus.IN_PROGRESS) == 1, "1 in progress");
        check(sum.getStatusCounts().get(RequestStatus.COMPLETED) == 1, "1 completed");
        s.deleteRequest("CC-0005");
        check(s.getSummary().getTotalRequests() == 4, "delete lowers the total");
    }

    private static void summaryEmpty() throws Exception {
        RequestSummary sum = newService().getSummary();
        check(sum.getTotalRequests() == 0, "no requests");
        check(sum.getAverageEstimatedDays() == 0.0, "average is 0.0, not an error");
        check(sum.getHighestPriorityRequest() == null, "no highest-priority request");
        check(sum.getCategoryCounts().size() == 4 && sum.getStatusCounts().size() == 3, "all categories and statuses listed");
    }

    private static void quoteLikeText() throws Exception {
        RequestService s = newService();
        String name = "O'Brien \"Bob\"; DROP TABLE students;--";
        String text = "It's a \"Test\"; SELECT * FROM service_requests;";
        ServiceRequest r = s.submitRequest("S'1", name, "DOCUMENT", 2, text);
        check(r.getStudent().getName().equals(name) && r.getDescription().equals(text), "text kept exactly");
        check(s.search("drop table").size() == 1 && s.search("select *").size() == 1, "found by quote-like text");
        s.updateStatus(r.getTicketNumber(), RequestStatus.IN_PROGRESS);
    }

    // ================================================================== helpers

    private static RequestService newService() {
        return new RequestService(new InMemoryRequestRepository());
    }

    /** The same five requests as the TSA2 sample summary: counts 2/1/1/1 and average 2.40. */
    private static void loadTsa2Sample(RequestService s) throws Exception {
        s.submitRequest("202511656", "Maxine Leslie Robinos", "ENROLLMENT", 1, "entrance scholarship");
        s.submitRequest("202509578", "Daniel B. Buenaseda", "PAYMENT", 1, "downpayment");
        s.submitRequest("202567665", "Justine Dhale T. Malalad", "ADVISING", 5, "program advice");
        s.submitRequest("202508785", "Justine Gilbert O. Obosa", "DOCUMENT", 2, "transcript of grades");
        s.submitRequest("202511567", "Andrew Jarala", "ENROLLMENT", 1, "course adjustment");
    }

    private static void run(String name, Body test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("FAIL: " + name + " - " + ex);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    /** Passes only if the body throws the given exception type. */
    private static void expect(Class<? extends Throwable> type, Body body) {
        try {
            body.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + ex);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
