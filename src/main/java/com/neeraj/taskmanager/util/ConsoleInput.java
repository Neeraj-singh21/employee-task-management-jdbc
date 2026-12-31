// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.util;

import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * ConsoleInput helper class - user se safely input lene ke liye.
 *
 * Kyun banayi:
 * Seedha scanner.nextInt() use karne par newline (\n) ki problem aur NumberFormatException
 * se program crash ho jata hai. Yahan har input nextLine() se padhkar safely parse karte hain.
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
            System.out.println("  [!] Ye khaali nahi chhod sakte. Dobara likho.");
        }
    }

    public String readOptionalLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Update screen ke liye: agar user Enter daba de to purani value hi rakhte hain.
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
                System.out.println("  [!] Kripya ek sahi poora number likho (jaise 1, 2, 3).");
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
                System.out.println("  [!] Sahi number likho ya skip karne ke liye sirf Enter dabao.");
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
                System.out.println("  [!] Sahi number likho ya purani value ke liye Enter dabao.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + " (format YYYY-MM-DD): ");
            String raw = scanner.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException exception) {
                System.out.println("  [!] Galat date format! Sahi example: 2027-01-25");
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
                System.out.println("  [!] Galat date format! Example: 2027-01-25 ya Enter dabao.");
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
                System.out.println("  [!] Galat priority! Sirf LOW, MEDIUM, HIGH, ya CRITICAL likho.");
            }
        }
    }

    public Priority readOptionalPriority(String prompt) {
        while (true) {
            System.out.print(prompt + " (LOW / MEDIUM / HIGH / CRITICAL, skip = Enter): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return Priority.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Galat priority! Skip karne ke liye Enter dabao.");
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
                System.out.println("  [!] Galat priority! Purani value rakhne ke liye Enter dabao.");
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
                System.out.println("  [!] Galat status! Sirf TODO, IN_PROGRESS, ya DONE likho.");
            }
        }
    }

    public TaskStatus readOptionalStatus(String prompt) {
        while (true) {
            System.out.print(prompt + " (TODO / IN_PROGRESS / DONE, skip = Enter): ");
            String raw = scanner.nextLine().trim().toUpperCase();
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return TaskStatus.valueOf(raw);
            } catch (IllegalArgumentException exception) {
                System.out.println("  [!] Galat status! Skip karne ke liye Enter dabao.");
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
                System.out.println("  [!] Galat status! Purani value rakhne ke liye Enter dabao.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String raw = scanner.nextLine().trim().toLowerCase();
            if ("y".equals(raw) || "yes".equals(raw) || "haan".equals(raw)) {
                return true;
            }
            if ("n".equals(raw) || "no".equals(raw) || "nahi".equals(raw)) {
                return false;
            }
            System.out.println("  [!] Kripya 'y' (haan) ya 'n' (nahi) likho.");
        }
    }
}
