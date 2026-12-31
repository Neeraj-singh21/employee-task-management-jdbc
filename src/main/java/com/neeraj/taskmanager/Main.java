// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * Main class - Console Menu aur saari layers ko aapas me jodne (wiring) ka kaam yahi karti hai.
 *
 * Project 1 se sirf ye 3 lines badli hain (neeche main() me):
 * Pehle: InMemoryEmployeeRepository / FileStorage banate the.
 * Ab:    JdbcEmployeeRepository / JdbcTaskRepository banate hain!
 * Baaki menu aur services bilkul waisi ki waisi hain!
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

        // Step 1: Config aur Database connection initialize karo.
        DatabaseConnection databaseConnection;
        try {
            DatabaseConfig config = DatabaseConfig.loadFromDefaultFile();
            databaseConnection = new DatabaseConnection(config);
            System.out.println("Database se connect kar rahe hain...");
            databaseConnection.testConnection();
            System.out.println("Connection safal raha! URL: " + config.getJdbcUrl());
        } catch (DatabaseException exception) {
            printDatabaseError(exception);
            System.out.println("\nProgram abhi band ho raha hai. Upar diya step fix karke dubara chalao.");
            return;
        }

        // Step 2: Dependency Wiring (Manual Dependency Injection - Project 3 me yahi Spring karega!).
        // Dhyan do: left side par INTERFACE hai, right side par JDBC class.
        EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
        TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);

        EmployeeService employeeService = new EmployeeService(employeeRepository, taskRepository);
        TaskService taskService = new TaskService(taskRepository, employeeRepository);

        // Step 3: Console menu start karo.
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
            int choice = input.readInt("Apna option chuno (0-12): ");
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
                        System.out.println("Bye! Happy coding - Author: Neeraj Singh");
                    }
                    default -> System.out.println("[!] Galat option! Kripya 0 se 12 ke beech koi number dalo.");
                }
            } catch (ValidationException | NotFoundException exception) {
                System.out.println("[Rule / Input Error] " + exception.getMessage());
            } catch (DatabaseException exception) {
                printDatabaseError(exception);
            } catch (Exception unexpectedException) {
                // Beginner ko kabhi lamba raw stack trace nahi dikhate.
                System.out.println("[Unexpected Error] Kuch gadbad ho gayi: " + unexpectedException.getMessage());
                System.out.println("Tip: Agar ye database se judi dikkat hai, to MASTERCLASS.md Chapter 9 dekho.");
            }
        }
    }

    private static void printBanner() {
        System.out.println("============================================================");
        System.out.println("  EMPLOYEE TASK MANAGEMENT SYSTEM - PROJECT 2 (JDBC+MySQL)");
        System.out.println("  Author: Neeraj Singh");
        System.out.println("============================================================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("----------------------- MAIN MENU -----------------------");
        System.out.println("  [Employees]");
        System.out.println("   1. Employee Add karo");
        System.out.println("   2. Saare Employees dekho");
        System.out.println("   3. Employee Search karo (SQL LIKE)");
        System.out.println("   4. Employee Update karo");
        System.out.println("   5. Employee Delete karo (Reassign Transaction option ke saath)");
        System.out.println("  [Tasks]");
        System.out.println("   6. Task Add karo");
        System.out.println("   7. Saare Tasks dekho (Employee Naam - SQL JOIN)");
        System.out.println("   8. Task Search / Filter karo (SQL WHERE)");
        System.out.println("   9. Task Status Update karo");
        System.out.println("  10. Task Update karo");
        System.out.println("  11. Task Delete karo");
        System.out.println("  [Summary]");
        System.out.println("  12. Dashboard dekho (SQL COUNT + GROUP BY)");
        System.out.println("   0. Bahar niklo (Exit)");
        System.out.println("---------------------------------------------------------");
    }

    private void handleAddEmployee() {
        System.out.println("--- Naya Employee Add Karo ---");
        String name = input.readRequiredLine("Naam: ");
        String email = input.readRequiredLine("Email: ");
        String department = input.readRequiredLine("Department: ");
        String role = input.readRequiredLine("Role: ");

        Employee saved = employeeService.addEmployee(name, email, department, role);
        System.out.println("[SUCCESS] Employee save ho gaya! Database ne ID di hai: " + saved.getId());
        System.out.println("  -> " + saved);
    }

    private void handleListEmployees() {
        System.out.println("--- Saare Employees ---");
        List<Employee> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("Abhi database me koi employee nahi hai.");
            return;
        }
        for (Employee employee : employees) {
            System.out.println("  " + employee);
        }
        System.out.println("Total employees dikhaye gaye: " + employees.size());
    }

    private void handleSearchEmployees() {
        System.out.println("--- Employee Search (SQL WHERE + LIKE) ---");
        String keyword = input.readRequiredLine("Keyword (naam / email / department / role): ");
        List<Employee> matches = employeeService.searchEmployees(keyword);
        if (matches.isEmpty()) {
            System.out.println("'" + keyword + "' se milta koi employee nahi mila.");
            return;
        }
        for (Employee employee : matches) {
            System.out.println("  " + employee);
        }
        System.out.println("Total match mile: " + matches.size());
    }

    private void handleUpdateEmployee() {
        System.out.println("--- Employee Update Karo ---");
        int employeeId = input.readInt("Update karne wale Employee ki ID: ");
        Employee existing = employeeService.getEmployeeById(employeeId);
        System.out.println("Current: " + existing);
        System.out.println("(Purani value rakhni ho to seedha Enter dabao)");

        String name = input.readLineWithDefault("Naam", existing.getName());
        String email = input.readLineWithDefault("Email", existing.getEmail());
        String department = input.readLineWithDefault("Department", existing.getDepartment());
        String role = input.readLineWithDefault("Role", existing.getRole());

        Employee updated = employeeService.updateEmployee(employeeId, name, email, department, role);
        System.out.println("[SUCCESS] Employee update ho gaya!");
        System.out.println("  -> " + updated);
    }

    /**
     * Option 5 me dono cheezein sikhti hain:
     * 1. Agar tasks hain to normal delete mana ho jayega (Service + Foreign Key safety).
     * 2. Beginner chahe to tasks kisi doosre employee ko transfer karke EK HI TRANSACTION me delete kar sakta hai!
     */
    private void handleDeleteEmployee() {
        System.out.println("--- Employee Delete Karo ---");
        int employeeId = input.readInt("Delete karne wale Employee ki ID: ");
        Employee existing = employeeService.getEmployeeById(employeeId);
        int assignedTasks = employeeService.countAssignedTasks(employeeId);

        System.out.println("Chuna gaya employee: " + existing);
        if (assignedTasks == 0) {
            if (input.readYesNo("Kya aap pakka is employee ko delete karna chahte ho?")) {
                employeeService.deleteEmployee(employeeId);
                System.out.println("[SUCCESS] Employee ID " + employeeId + " delete ho gaya.");
            } else {
                System.out.println("Delete cancel kar diya gaya.");
            }
            return;
        }

        // Yahan Transaction ka real-world use case dikhaya jaata hai!
        System.out.println("[Warning] Is employee ke naam par abhi " + assignedTasks + " task(s) hain.");
        System.out.println("Rule: Jiske naam par task ho wo seedha delete nahi hota (Foreign Key rule).");

        boolean wantTransferAndDelete = input.readYesNo(
                "Kya aap uske saare tasks kisi doosre employee ko transfer karke (TRANSACTION me) delete karna chahte ho?"
        );
        if (!wantTransferAndDelete) {
            System.out.println("Delete cancel kar diya gaya. Data bilkul safe hai.");
            return;
        }

        System.out.println("\nAvailable doosre employees:");
        for (Employee employee : employeeService.getAllEmployees()) {
            if (employee.getId() != employeeId) {
                System.out.println("  " + employee);
            }
        }

        int targetEmployeeId = input.readInt("\nTasks kis Employee ID ko transfer karne hain? ");
        int movedCount = employeeService.deleteEmployeeAndReassignTasks(employeeId, targetEmployeeId);
        System.out.println("[SUCCESS - COMMITTED] " + movedCount + " task(s) Employee ID " + targetEmployeeId
                + " ko transfer ho gaye AUR Employee ID " + employeeId + " delete ho gaya!");
    }

    private void handleAddTask() {
        System.out.println("--- Naya Task Add Karo ---");
        String title = input.readRequiredLine("Task Title: ");
        String description = input.readRequiredLine("Description: ");
        int employeeId = input.readInt("Assign to Employee ID: ");
        Priority priority = input.readPriority("Priority");
        LocalDate dueDate = input.readDate("Due Date");

        TaskItem saved = taskService.addTask(title, description, employeeId, priority, dueDate);
        System.out.println("[SUCCESS] Task save ho gaya! Database ne ID di hai: " + saved.getId());
        System.out.println("  -> " + saved);
    }

    private void handleListTasks() {
        System.out.println("--- Saare Tasks (Employee naam SQL JOIN se) ---");
        List<TaskItem> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("Abhi database me koi task nahi hai.");
            return;
        }
        for (TaskItem task : tasks) {
            System.out.println("  " + task);
            System.out.println("     Details: " + task.getDescription());
        }
        System.out.println("Total tasks dikhaye gaye: " + tasks.size());
    }

    private void handleSearchAndFilterTasks() {
        System.out.println("--- Task Search / Filter (SQL WHERE + LIKE) ---");
        System.out.println("(Kisi filter ko skip karna ho to seedha Enter dabao)");

        String keyword = input.readOptionalLine("Keyword (title / description / employee name): ");
        TaskStatus status = input.readOptionalStatus("Status filter");
        Priority priority = input.readOptionalPriority("Priority filter");
        Integer employeeId = input.readOptionalInt("Employee ID filter (skip = Enter): ");

        List<TaskItem> results = taskService.searchAndFilterTasks(keyword, status, priority, employeeId);
        if (results.isEmpty()) {
            System.out.println("In filters ke saath koi task nahi mila.");
            return;
        }
        for (TaskItem task : results) {
            System.out.println("  " + task);
            System.out.println("     Details: " + task.getDescription());
        }
        System.out.println("Total filter matches: " + results.size());
    }

    private void handleUpdateTaskStatus() {
        System.out.println("--- Task Status Update Karo ---");
        int taskId = input.readInt("Task ID: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Current: " + existing);

        TaskStatus newStatus = input.readStatus("Naya Status");
        TaskItem updated = taskService.updateTaskStatus(taskId, newStatus);
        System.out.println("[SUCCESS] Status update ho gaya!");
        System.out.println("  -> " + updated);
    }

    private void handleUpdateTask() {
        System.out.println("--- Poora Task Update Karo ---");
        int taskId = input.readInt("Update karne wale Task ki ID: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Current: " + existing);
        System.out.println("(Purani value rakhni ho to seedha Enter dabao)");

        String title = input.readLineWithDefault("Title", existing.getTitle());
        String description = input.readLineWithDefault("Description", existing.getDescription());
        int employeeId = input.readIntWithDefault("Assigned Employee ID", existing.getEmployeeId());
        Priority priority = input.readPriorityWithDefault("Priority", existing.getPriority());
        TaskStatus status = input.readStatusWithDefault("Status", existing.getStatus());
        LocalDate dueDate = input.readDateWithDefault("Due Date", existing.getDueDate());

        TaskItem updated = taskService.updateTask(taskId, title, description, employeeId, priority, status, dueDate);
        System.out.println("[SUCCESS] Task update ho gaya!");
        System.out.println("  -> " + updated);
    }

    private void handleDeleteTask() {
        System.out.println("--- Task Delete Karo ---");
        int taskId = input.readInt("Delete karne wale Task ki ID: ");
        TaskItem existing = taskService.getTaskById(taskId);
        System.out.println("Task: " + existing);

        if (input.readYesNo("Kya aap pakka is task ko delete karna chahte ho?")) {
            taskService.deleteTask(taskId);
            System.out.println("[SUCCESS] Task ID " + taskId + " delete ho gaya.");
        } else {
            System.out.println("Delete cancel kar diya gaya.");
        }
    }

    private void handleDashboard() {
        System.out.println("============== DASHBOARD (SQL COUNT / GROUP BY) ==============");
        DashboardSummary summary = taskService.getDashboardSummary();

        System.out.println("Total Employees : " + summary.getTotalEmployees());
        System.out.println("Total Tasks     : " + summary.getTotalTasks());
        System.out.println("Overdue Tasks   : " + summary.getOverdueTasks()
                + (summary.getOverdueTasks() > 0 ? "  <-- Dhyan do!" : ""));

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
            System.out.println("  Koi employee nahi hai.");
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
            System.out.println("[Pehle Ye Check Karo] " + exception.getTroubleshootingTip());
        }
    }
}
