// Author: Neeraj Singh

package com.neeraj.taskmanager.util;

import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Safe console input wrapper. Always reads via nextLine() before parsing
 * to avoid Scanner's nextInt() newline bug and bad-input crashes.
 */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readRequiredLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  [!] This field cannot be empty. Please try again.");
        }
    }

    public String readOptionalLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Used on update prompts: pressing Enter keeps the existing value.
     */
    public String readLineWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? defaultValue : line;
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException exception) {
                System.out.println("  [!] Please enter a valid whole number (e.g. 1, 2, 3).");
            }
        }
    }

    public Integer readOptionalInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException exception) {
                System.out.println("  [!] Enter a valid number or press Enter to skip.");
            }
        }
    }

    public int readIntWithDefault(String prompt, int defaultValue) {
        while (true) {
            System.out.print(prompt + " [" + defaultValue + "]: ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException exception) {
                System.out.println("  [!] Enter a valid number or press Enter to keep the current value.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + " (YYYY-MM-DD): ");
            String raw = scanner.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException exception) {
                System.out.println("  [!] Invalid date format. Example: 2027-01-25");
            }
        }
    }

    public LocalDate readDateWithDefault(String prompt, LocalDate defaultDate) {
        while (true) {
            System.out.print(prompt + " (YYYY-MM-DD) [" + defaultDate + "]: ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                return defaultDate;
            }
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException exception) {
                System.out.println("  [!] Invalid date format. Example: 2027-01-25, or press Enter to keep current.");
            }
        }
    }

    public Priority readPriority(String prompt) {
        while (true) {
            System.out.print(prompt + " (LOW / MEDIUM / HIGH / CRITICAL): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            try {
                return Priority.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid priority. Enter LOW, MEDIUM, HIGH, or CRITICAL.");
            }
        }
    }

    public Priority readOptionalPriority(String prompt) {
        while (true) {
            System.out.print(prompt + " (LOW / MEDIUM / HIGH / CRITICAL, Enter to skip): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return Priority.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid priority. Press Enter to skip.");
            }
        }
    }

    public Priority readPriorityWithDefault(String prompt, Priority defaultPriority) {
        while (true) {
            System.out.print(prompt + " (LOW/MEDIUM/HIGH/CRITICAL) [" + defaultPriority + "]: ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return defaultPriority;
            }
            try {
                return Priority.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid priority. Press Enter to keep current.");
            }
        }
    }

    public TaskStatus readStatus(String prompt) {
        while (true) {
            System.out.print(prompt + " (TODO / IN_PROGRESS / DONE): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            try {
                return TaskStatus.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid status. Enter TODO, IN_PROGRESS, or DONE.");
            }
        }
    }

    public TaskStatus readOptionalStatus(String prompt) {
        while (true) {
            System.out.print(prompt + " (TODO / IN_PROGRESS / DONE, Enter to skip): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return TaskStatus.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid status. Press Enter to skip.");
            }
        }
    }

    public TaskStatus readStatusWithDefault(String prompt, TaskStatus defaultStatus) {
        while (true) {
            System.out.print(prompt + " (TODO/IN_PROGRESS/DONE) [" + defaultStatus + "]: ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return defaultStatus;
            }
            try {
                return TaskStatus.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Invalid status. Press Enter to keep current.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String raw = scanner.nextLine().trim().toLowerCase();
            if ("y".equals(raw) || "yes".equals(raw)) {
                return true;
            }
            if ("n".equals(raw) || "no".equals(raw)) {
                return false;
            }
            System.out.println("  [!] Please enter 'y' or 'n'.");
        }
    }
}
