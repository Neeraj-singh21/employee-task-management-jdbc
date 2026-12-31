// Author: Neeraj Singh

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseConfig;
import com.neeraj.taskmanager.config.DatabaseConnection;
import com.neeraj.taskmanager.exception.DatabaseException;
import com.neeraj.taskmanager.exception.NotFoundException;
import com.neeraj.taskmanager.exception.ValidationException;
import com.neeraj.taskmanager.model.DashboardSummary;
import com.neeraj.taskmanager.model.Employee;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.model.TaskStatus;
import com.neeraj.taskmanager.repository.EmployeeRepository;
import com.neeraj.taskmanager.repository.JdbcEmployeeRepository;
import com.neeraj.taskmanager.repository.JdbcTaskRepository;
import com.neeraj.taskmanager.repository.TaskRepository;
import com.neeraj.taskmanager.service.EmployeeService;
import com.neeraj.taskmanager.service.TaskService;
import com.neeraj.taskmanager.util.ConsoleInput;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Application entry point. Checks database connectivity on startup,
 * wires repositories and services manually, and runs the 12-option menu.
 */
public class Main {

    private final EmployeeService employeeService;
    private final TaskService taskService;
    private final ConsoleInput input;

    public Main(EmployeeService employeeService, TaskService taskService, ConsoleInput input) {
        this.employeeService = employeeService;
        this.taskService = taskService;
        this.input = input;
    }

    public static void main(String[] args) {
        printBanner();

        DatabaseConnection databaseConnection;
        try {
            DatabaseConfig config = DatabaseConfig.loadFromDefaultFile();
            databaseConnection = new DatabaseConnection(config);
            System.out.println("Connecting to database...");
            databaseConnection.testConnection();
            System.out.println("Connected to: " + config.getJdbcUrl());
        } catch (DatabaseException exception) {
            printDatabaseError(exception);
            System.out.println("\nExiting. Fix the issue above and run the app again.");
            return;
        }

        // Manual wiring: services depend on repository interfaces, not JDBC classes
        EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
        TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);

        EmployeeService employeeService = new EmployeeService(employeeRepository, taskRepository);
        TaskService taskService = new TaskService(taskRepository, employeeRepository);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInput consoleInput = new ConsoleInput(scanner);
            Main app = new Main(employeeService, taskService, consoleInput);
            app.runMenuLoop();
        }
    }

    private void runMenuLoop() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choose an option (0-12): ");
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> handleAddEmployee();
                    case 2 -> handleListEmployees();
                    case 3 -> handleSearchEmployees();
                    case 4 -> handleUpdateEmployee();
                    case 5 -> handleDeleteEmployee();
                    case 6 -> handleAddTask();
                    case 7 -> handleListTasks();
                    case 8 -> handleSearchAndFilterTasks();
                    case 9 -> handleUpdateTaskStatus();
                    case 10 -> handleUpdateTask();
                    case 11 -> handleDeleteTask();
                    case 12 -> handleDashboard();
                    case 0 -> {
                        running = false;
                        System.out.println("Goodbye! - Author: Neeraj Singh");
                    }
                    default -> System.out.println("[!] Invalid option. Enter a number between 0 and 12.");
                }
            } catch (ValidationException | NotFoundException exception) {
                System.out.println("[Input / Rule Error] " + exception.getMessage());
            } catch (DatabaseException exception) {
                printDatabaseError(exception);
            } catch (Exception unexpectedException) {
                System.out.println("[Unexpected Error] " + unexpectedException.getMessage());
                System.out.println("Tip: See MASTERCLASS.md Chapter 9 for common troubleshooting steps.");
            }
        }
    }

    private static void printBanner() {
        System.out.println("============================================================");
        System.out.println("  EMPLOYEE TASK MANAGEMENT SYSTEM (PLAIN JDBC + MYSQL 8)");
        System.out.println("  Author: Neeraj Singh");
        System.out.println("============================================================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("----------------------- MAIN MENU -----------------------");
        System.out.println("  [Employees]");
        System.out.println("   1. Add employee");
        System.out.println("   2. View all employees");
        System.out.println("   3. Search employees (SQL LIKE)");
        System.out.println("   4. Update employee");
        System.out.println("   5. Delete employee (with task reassignment transaction)");
        System.out.println("  [Tasks]");
        System.out.println("   6. Add task");
        System.out.println("   7. View all tasks (owner name via SQL JOIN)");
        System.out.println("   8. Search / filter tasks (SQL WHERE)");
        System.out.println("   9. Update task status");
        System.out.println("  10. Update task");
        System.out.println("  11. Delete task");
        System.out.println("  [Summary]");
        System.out.println("  12. View dashboard (SQL COUNT + GROUP BY)");
        System.out.println("   0. Exit");
        System.out.println("---------------------------------------------------------");
    }

    private void handleAddEmployee() {
        System.out.println("--- Add Employee ---");
        String name = input.readRequiredLine("Name: ");
        String email = input.readRequiredLine("Email: ");
        String department = input.readRequiredLine("Department: ");
        String role = input.readRequiredLine("Role: ");

        Employee saved = employeeService.addEmployee(name, email, department, role);
        System.out.println("[OK] Employee saved with generated ID: " + saved.getId());
        System.out.println("  -> " + saved);
    }

    private void handleListEmployees() {
        System.out.println("--- All Employees ---");
        List<Employee> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees found in the database.");
            return;
        }
        for (Employee employee : employees) {
            System.out.println("  " + employee);
        }
        System.out.println("Total employees: " + employees.size());
    }

    private void handleSearchEmployees() {
        System.out.println("--- Search Employees (SQL WHERE + LIKE) ---");
        String keyword = input.readRequiredLine("Keyword (name / email / department / role): ");
        List<Employee> matches = employeeService.searchEmployees(keyword);
        if (matches.isEmpty()) {
            System.out.println("No employees matched '" + keyword + "'.");
            return;
        }
        for (Employee employee : matches) {
            System.out.println("  " + employee);
        }
        System.out.println("Matches found: " + matches.size());
    }

    private void handleUpdateEmployee() {
        System.out.println("--- Update Employee ---");
        int employeeId = input.readInt("Employee ID to update: ");
        Employee existing = employeeService.getEmployeeById(employeeId);
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep the existing value)");

        String name = input.readLineWithDefault("Name", existing.getName());
        String email = input.readLineWithDefault("Email", existing.getEmail());
        String department = input.readLineWithDefault("Department", existing.getDepartment());
        String role = input.readLineWithDefault("Role", existing.getRole());

        Employee updated = employeeService.updateEmployee(employeeId, name, email, department, role);
        System.out.println("[OK] Employee updated.");
        System.out.println("  -> " + updated);
    }

    /**
     * Blocks direct deletion if tasks exist, and offers a single-transaction
     * reassign-and-delete flow instead.
     */
    private void handleDeleteEmployee() {
        System.out.println("--- Delete Employee ---");
        int employeeId = input.readInt("Employee ID to delete: ");
        Employee existing = employeeService.getEmployeeById(employeeId);
        int assignedTasks = employeeService.countAssignedTasks(employeeId);

        System.out.println("Selected: " + existing);
        if (assignedTasks == 0) {
            if (input.readYesNo("Delete this employee?")) {
                employeeService.deleteEmployee(employeeId);
                System.out.println("[OK] Employee ID " + employeeId + " deleted.");
            } else {
                System.out.println("Deletion cancelled.");
            }
            return;
        }

        System.out.println("[Warning] This employee currently has " + assignedTasks + " assigned task(s).");
        System.out.println("Direct deletion is blocked by both the service rule and the foreign key constraint.");

        boolean wantTransferAndDelete = input.readYesNo(
                "Reassign all tasks to another employee and delete in a single transaction?"
        );
        if (!wantTransferAndDelete) {
            System.out.println("Deletion cancelled. No changes were made.");
            return;
        }

        System.out.println("\nOther available employees:");
        for (Employee employee : employeeService.getAllEmployees()) {
            if (employee.getId() != employeeId) {
                System.out.println("  " + employee);
            }
        }

        int targetEmployeeId = input.readInt("\nTarget Employee ID to receive tasks: ");
        int movedCount = employeeService.deleteEmployeeAndReassignTasks(employeeId, targetEmployeeId);
        System.out.println("[OK - COMMITTED] Reassigned " + movedCount + " task(s) to Employee ID "
                + targetEmployeeId + " and deleted Employee ID " + employeeId + ".");
    }

    private void handleAddTask() {
        System.out.println("--- Add Task ---");
        String title = input.readRequiredLine("Task title: ");
        String description = input.readRequiredLine("Description: ");
        int employeeId = input.readInt("Assign to Employee ID: ");
        Priority priority = input.readPriority("Priority");
        LocalDate dueDate = input.readDate("Due date");

        TaskItem saved = taskService.addTask(title, description, employeeId, priority, dueDate);
        System.out.println("[OK] Task saved with generated ID: " + saved.getId());
        System.out.println("  -> " + saved);
    }

    private void handleListTasks() {
        System.out.println("--- All Tasks (Owner Name via SQL JOIN) ---");
        List<TaskItem> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found in the database.");
            return;
        }
        for (TaskItem task : tasks) {
            System.out.println("  " + task);
            System.out.println("     Details: " + task.getDescription());
        }
        System.out.println("Total tasks: " + tasks.size());
    }

    private void handleSearchAndFilterTasks() {
        System.out.println("--- Search / Filter Tasks (SQL WHERE + LIKE) ---");
        System.out.println("(Press Enter to skip any filter)");

        String keyword = input.readOptionalLine("Keyword (title / description / owner name): ");
        TaskStatus status = input.readOptionalStatus("Status filter");
        Priority priority = input.readOptionalPriority("Priority filter");
        Integer employeeId = input.readOptionalInt("Employee ID filter (Enter to skip): ");

        List<TaskItem> results = taskService.searchAndFilterTasks(keyword, status, priority, employeeId);
        if (results.isEmpty()) {
            System.out.println("No tasks matched those filters.");
            return;
        }
        for (TaskItem task : results) {
            System.out.println("  " + task);
            System.out.println("     Details: " + task.getDescription());
        }
        System.out.println("Matches found: " + results.size());
    }

    private void handleUpdateTaskStatus() {
        System.out.println("--- Update Task Status ---");
        int taskId = input.readInt("Task ID: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Current: " + existing);

        TaskStatus newStatus = input.readStatus("New status");
        TaskItem updated = taskService.updateTaskStatus(taskId, newStatus);
        System.out.println("[OK] Status updated.");
        System.out.println("  -> " + updated);
    }

    private void handleUpdateTask() {
        System.out.println("--- Update Task ---");
        int taskId = input.readInt("Task ID to update: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep the existing value)");

        String title = input.readLineWithDefault("Title", existing.getTitle());
        String description = input.readLineWithDefault("Description", existing.getDescription());
        int employeeId = input.readIntWithDefault("Assigned Employee ID", existing.getEmployeeId());
        Priority priority = input.readPriorityWithDefault("Priority", existing.getPriority());
        TaskStatus status = input.readStatusWithDefault("Status", existing.getStatus());
        LocalDate dueDate = input.readDateWithDefault("Due date", existing.getDueDate());

        TaskItem updated = taskService.updateTask(taskId, title, description, employeeId, priority, status, dueDate);
        System.out.println("[OK] Task updated.");
        System.out.println("  -> " + updated);
    }

    private void handleDeleteTask() {
        System.out.println("--- Delete Task ---");
        int taskId = input.readInt("Task ID to delete: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Task: " + existing);

        if (input.readYesNo("Delete this task?")) {
            taskService.deleteTask(taskId);
            System.out.println("[OK] Task ID " + taskId + " deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void handleDashboard() {
        System.out.println("============== DASHBOARD (SQL COUNT / GROUP BY) ==============");
        DashboardSummary summary = taskService.getDashboardSummary();

        System.out.println("Total Employees : " + summary.getTotalEmployees());
        System.out.println("Total Tasks     : " + summary.getTotalTasks());
        System.out.println("Overdue Tasks   : " + summary.getOverdueTasks()
                + (summary.getOverdueTasks() > 0 ? "  <-- Needs attention" : ""));

        System.out.println("\nTasks by Status:");
        for (Map.Entry<TaskStatus, Integer> entry : summary.getTaskCountByStatus().entrySet()) {
            System.out.printf("  %-12s : %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nTasks by Priority:");
        for (Map.Entry<Priority, Integer> entry : summary.getTaskCountByPriority().entrySet()) {
            System.out.printf("  %-12s : %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nTasks by Employee:");
        if (summary.getTaskCountByEmployee().isEmpty()) {
            System.out.println("  No employees found.");
        } else {
            for (Map.Entry<String, Integer> entry : summary.getTaskCountByEmployee().entrySet()) {
                System.out.printf("  %-20s : %d task(s)%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println("==============================================================");
    }

    private static void printDatabaseError(DatabaseException exception) {
        System.out.println();
        System.out.println("[DATABASE ERROR] " + exception.getMessage());
        if (exception.getTroubleshootingTip() != null && !exception.getTroubleshootingTip().isEmpty()) {
            System.out.println("[What to check first] " + exception.getTroubleshootingTip());
        }
    }
}
