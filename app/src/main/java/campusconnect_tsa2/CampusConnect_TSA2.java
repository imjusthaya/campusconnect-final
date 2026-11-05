package campusconnect_tsa2;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console entry point for CampusConnect TSA2. */
public final class CampusConnect_TSA2 {
    private static final int TOTAL_REQUESTS = 5;

    private CampusConnect_TSA2() {
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ConsolePrompts prompts = new ConsolePrompts(scanner, System.out);
        RequestManager manager = new RequestManager();

        System.out.println("=== CampusConnect Service Request Intake ===");
        for (int i = 0; i < TOTAL_REQUESTS; i++) {
            System.out.println("\n--- Request " + (i + 1) + " of " + TOTAL_REQUESTS + " ---");

            String studentId = prompts.readRequiredText(
                    "Student ID: ", "Student ID cannot be blank. Try again.");
            String studentName = prompts.readRequiredText(
                    "Student Name: ", "Student name cannot be blank. Try again.");
            String category = prompts.readCategory();
            int priority = prompts.readPriority();
            String description = prompts.readRequiredText(
                    "Concern Description: ", "Description cannot be blank. Try again.");

            Student student = new Student(studentId, studentName);
            ServiceRequest request = createRequest(student, category, priority, description);
            manager.addRequest(request);
            printTicket(request);
        }

        ServiceRequest[] requestArray = manager.getRequests().toArray(new ServiceRequest[0]);
        printPolymorphicEstimates(requestArray);
        printSummary(manager, requestArray);
        scanner.close();
    }

    static ServiceRequest createRequest(Student student, String category, int priority, String description) {
        switch (category) {
            case "ENROLLMENT":
                return new EnrollmentRequest(student, priority, description);
            case "DOCUMENT":
                return new DocumentRequest(student, priority, description);
            case "PAYMENT":
                return new PaymentConcern(student, priority, description);
            case "ADVISING":
                return new AdvisingRequest(student, priority, description);
            default:
                throw new IllegalArgumentException("Unsupported category: " + category);
        }
    }

    private static void printTicket(ServiceRequest request) {
        System.out.println("\n[TICKET]");
        System.out.println("Ticket Number: " + request.getTicketNumber());
        System.out.println("ID: " + request.getStudent().getStudentId());
        System.out.println("Name: " + request.getStudent().getName());
        System.out.println("Category: " + request.getCategory());
        System.out.println("Priority: " + request.getPriority());
        System.out.println("Concern: " + request.getDescription());
        System.out.println("Estimated Completion: " + request.estimateDays() + " working day(s)");
    }

    private static void printPolymorphicEstimates(ServiceRequest[] requests) {
        System.out.println("\n=== Polymorphic Estimate Check ===");
        for (ServiceRequest request : requests) {
            // The actual request subtype selects the overridden estimateDays() implementation.
            System.out.println(request.getCategory() + " (" + request.getClass().getSimpleName()
                    + "): " + request.estimateDays() + " working day(s)");
        }
    }

    private static void printSummary(RequestManager manager, ServiceRequest[] requests) {
        System.out.println("\n=== Summary ===");
        for (Map.Entry<String, Integer> entry : manager.getCategoryCounts().entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }

        ServiceRequest highest = manager.getHighestPriorityRequest();
        if (highest != null) {
            System.out.println("Highest Priority Request: " + highest.getStudent().getStudentId()
                    + " (Priority " + highest.getPriority() + ")");
        } else {
            System.out.println("Highest Priority Request: None");
        }

        int totalDays = 0;
        for (ServiceRequest request : requests) {
            totalDays += request.estimateDays();
        }
        double average = requests.length == 0 ? 0.0 : (double) totalDays / requests.length;
        System.out.printf("Average Estimated Days: %.2f%n", average);
    }
}
