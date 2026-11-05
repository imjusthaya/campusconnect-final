package campusconnect_tsa2;

import java.io.PrintStream;
import java.util.Scanner;

/** Handles console prompts and repeat-until-valid input; domain classes do not perform I/O. */
final class ConsolePrompts {
    private final Scanner scanner;
    private final PrintStream out;

    ConsolePrompts(Scanner scanner, PrintStream out) {
        if (scanner == null || out == null) {
            throw new IllegalArgumentException("Scanner and output stream are required.");
        }
        this.scanner = scanner;
        this.out = out;
    }

    String readRequiredText(String prompt, String errorMessage) {
        while (true) {
            out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            out.println(errorMessage);
        }
    }

    String readCategory() {
        while (true) {
            out.print("Service Category (ENROLLMENT/DOCUMENT/PAYMENT/ADVISING): ");
            String value = scanner.nextLine().trim().toUpperCase();
            if (value.equals("ENROLLMENT") || value.equals("DOCUMENT")
                    || value.equals("PAYMENT") || value.equals("ADVISING")) {
                return value;
            }
            out.println("Invalid category. Please enter one of the listed options.");
        }
    }

    int readPriority() {
        while (true) {
            out.print("Priority (1-5): ");
            String value = scanner.nextLine().trim();
            try {
                int priority = Integer.parseInt(value);
                if (priority >= ServiceRequest.MIN_PRIORITY && priority <= ServiceRequest.MAX_PRIORITY) {
                    return priority;
                }
                out.println("Priority must be between " + ServiceRequest.MIN_PRIORITY
                        + " and " + ServiceRequest.MAX_PRIORITY + ".");
            } catch (NumberFormatException exception) {
                out.println("Please enter a whole number for priority.");
            }
        }
    }
}
