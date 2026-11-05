package campusconnect_tsa2;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Lightweight regression and polymorphism tests; no external testing library is required. */
public final class TSA2TestRunner {
    private static int passed;
    private static int failed;

    private TSA2TestRunner() {
    }

    public static void main(String[] args) {
        run("TSA1-1 Normal enrollment request", TSA2TestRunner::testNormalEnrollment);
        run("TSA1-2 Blank student ID is rejected and re-prompted", TSA2TestRunner::testBlankStudentId);
        run("TSA1-3 Invalid priority is rejected and re-prompted", TSA2TestRunner::testInvalidPriority);
        run("TSA1-4 Category-specific estimate and priority floor", TSA2TestRunner::testCategoryRules);
        run("TSA1-5 Summary counts, highest priority, and average", TSA2TestRunner::testSummary);
        run("POLY-1 Mixed subtype array dispatches overridden estimates", TSA2TestRunner::testMixedSubtypeArray);
        run("POLY-2 Upcast reference dispatches to actual subtype", TSA2TestRunner::testUpcastDispatch);

        System.out.println("\nTest results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testNormalEnrollment() {
        ServiceRequest request = new EnrollmentRequest(
                new Student("202511656", "Maxine Leslie Robinos"), 1, "entrance scholarship");
        check(request.getCategory().equals("ENROLLMENT"), "category should be ENROLLMENT");
        check(request.estimateDays() == 3, "priority-1 enrollment should estimate 3 days");
        check(request.getTicketNumber().startsWith("CC-"), "ticket sequence should be generated");
    }

    private static void testBlankStudentId() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsolePrompts prompts = new ConsolePrompts(
                new Scanner("   \n202511656\n"), new PrintStream(bytes, true, StandardCharsets.UTF_8));
        String result = prompts.readRequiredText(
                "Student ID: ", "Student ID cannot be blank. Try again.");
        String output = bytes.toString(StandardCharsets.UTF_8);
        check(result.equals("202511656"), "prompt should recover the next valid ID");
        check(output.contains("Student ID cannot be blank. Try again."), "blank-ID error should be shown");
    }

    private static void testInvalidPriority() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsolePrompts prompts = new ConsolePrompts(
                new Scanner("0\n5\n"), new PrintStream(bytes, true, StandardCharsets.UTF_8));
        int result = prompts.readPriority();
        String output = bytes.toString(StandardCharsets.UTF_8);
        check(result == 5, "prompt should accept the valid priority after 0");
        check(output.contains("Priority must be between 1 and 5."), "priority error should be shown");
    }

    private static void testCategoryRules() {
        Student student = new Student("S-100", "Test Student");
        ServiceRequest advising = new AdvisingRequest(student, 5, "program advice");
        ServiceRequest payment = new PaymentConcern(student, 5, "payment posting");
        check(advising.estimateDays() == 3, "advising base 4 should reduce to 3 at priority 5");
        check(payment.estimateDays() == 1, "payment estimate must never fall below 1 day");
    }

    private static void testSummary() {
        RequestManager manager = sampleSummaryManager();
        Map<String, Integer> counts = manager.getCategoryCounts();
        check(counts.get("ENROLLMENT") == 2, "enrollment count should be 2");
        check(counts.get("DOCUMENT") == 1, "document count should be 1");
        check(counts.get("PAYMENT") == 1, "payment count should be 1");
        check(counts.get("ADVISING") == 1, "advising count should be 1");
        ServiceRequest highest = manager.getHighestPriorityRequest();
        check(highest != null && highest.getStudent().getStudentId().equals("202567665"),
                "highest-priority ID should be 202567665");
        check(Math.abs(manager.getAverageEstimatedDays() - 2.40) < 0.000001,
                "average estimated days should be 2.40");
    }

    private static void testMixedSubtypeArray() {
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
                    requests[i].getClass().getSimpleName() + " should dispatch to its override");
        }
    }

    private static void testUpcastDispatch() {
        Student student = new Student("S-300", "Upcast Student");
        ServiceRequest request = new AdvisingRequest(student, 1, "academic plan");
        check(request instanceof AdvisingRequest, "object should remain an AdvisingRequest after upcasting");
        check(request.estimateDays() == 4, "superclass reference should call AdvisingRequest override");
        check(request.isHighPriority() == false, "priority 1 should not be high priority");
    }

    private static RequestManager sampleSummaryManager() {
        RequestManager manager = new RequestManager();
        manager.addRequest(new EnrollmentRequest(
                new Student("202511656", "Maxine Leslie Robinos"), 1, "entrance scholarship"));
        manager.addRequest(new PaymentConcern(
                new Student("202509578", "Daniel B. Buenaseda"), 1, "downpayment"));
        manager.addRequest(new AdvisingRequest(
                new Student("202567665", "Justine Dhale T. Malalad"), 5, "program advice"));
        manager.addRequest(new DocumentRequest(
                new Student("202508785", "Justine Gilbert O. Obosa"), 2, "transcript of grades"));
        manager.addRequest(new EnrollmentRequest(
                new Student("202511567", "Andrew Jarala"), 1, "course adjustment"));
        return manager;
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS - " + name);
        } catch (Throwable exception) {
            failed++;
            System.out.println("FAIL - " + name + ": " + exception.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
