// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseConnection;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TaskService aur JdbcTaskRepository ke JUnit 5 tests (H2 in-memory DB ke saath).
 */
class TaskServiceTest {

    private static final AtomicInteger DB_COUNTER = new AtomicInteger(1);

    private DatabaseConnection dbConnection;
    private EmployeeService employeeService;
    private TaskService taskService;
    private Employee aarav;
    private Employee priya;

    @BeforeEach
    void setUp() {
        dbConnection = TestDatabaseSupport.createFreshH2Database(
                "task_test_" + DB_COUNTER.getAndIncrement()
        );
        EmployeeRepository employeeRepository = new JdbcEmployeeRepository(dbConnection);
        TaskRepository taskRepository = new JdbcTaskRepository(dbConnection);
        employeeService = new EmployeeService(employeeRepository, taskRepository);
        taskService = new TaskService(taskRepository, employeeRepository);

        aarav = employeeService.addEmployee("Aarav Sharma", "aarav@company.com", "Engineering", "Backend Dev");
        priya = employeeService.addEmployee("Priya Verma", "priya@company.com", "QA", "QA Engineer");
    }

    @Test
    @DisplayName("1. Sahi task save karne par JOIN se employeeName bhi wapas milta hai")
    void shouldAddTaskAndPopulateEmployeeNameViaJoin() {
        TaskItem saved = taskService.addTask(
                "Build JDBC repo",
                "PreparedStatement ke saath CRUD likho",
                aarav.getId(),
                Priority.HIGH,
                LocalDate.now().plusDays(5)
        );

        assertTrue(saved.getId() > 0);
        assertEquals(TaskStatus.TODO, saved.getStatus());
        assertEquals("Aarav Sharma", saved.getEmployeeName());
    }

    @Test
    @DisplayName("2. Non-existent employee ID par task assign karne se NotFoundException aata hai")
    void shouldRejectTaskForMissingEmployee() {
        assertThrows(
                NotFoundException.class,
                () -> taskService.addTask("Ghost task", "Details", 999, Priority.LOW, LocalDate.now().plusDays(2))
        );
    }

    @Test
    @DisplayName("3. Peeche ki (past) due date reject honi chahiye")
    void shouldRejectPastDueDate() {
        assertThrows(
                ValidationException.class,
                () -> taskService.addTask("Late task", "Details", aarav.getId(), Priority.MEDIUM, LocalDate.now().minusDays(1))
        );
    }

    @Test
    @DisplayName("4. SQL WHERE + LIKE search aur multi-filter sahi results dete hain")
    void shouldSearchAndFilterTasksInSql() {
        TaskItem t1 = taskService.addTask("Fix payment bug", "Checkout error", aarav.getId(), Priority.CRITICAL, LocalDate.now().plusDays(1));
        taskService.addTask("Write UI tests", "Login screen tests", priya.getId(), Priority.HIGH, LocalDate.now().plusDays(3));
        taskService.addTask("Update docs", "Masterclass polish", aarav.getId(), Priority.LOW, LocalDate.now().plusDays(7));
        taskService.updateTaskStatus(t1.getId(), TaskStatus.IN_PROGRESS);

        List<TaskItem> byKeyword = taskService.searchAndFilterTasks("payment", null, null, null);
        assertEquals(1, byKeyword.size());

        List<TaskItem> byEmployeeNameKeyword = taskService.searchAndFilterTasks("priya", null, null, null);
        assertEquals(1, byEmployeeNameKeyword.size());

        List<TaskItem> combined = taskService.searchAndFilterTasks(null, TaskStatus.IN_PROGRESS, Priority.CRITICAL, aarav.getId());
        assertEquals(1, combined.size());
        assertEquals("Fix payment bug", combined.get(0).getTitle());
    }

    @Test
    @DisplayName("5. Task status update TODO -> IN_PROGRESS -> DONE kaam karta hai")
    void shouldUpdateTaskStatus() {
        TaskItem task = taskService.addTask("Schema check", "Foreign keys check karo", priya.getId(), Priority.MEDIUM, LocalDate.now().plusDays(2));

        TaskItem inProgress = taskService.updateTaskStatus(task.getId(), TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, inProgress.getStatus());

        TaskItem done = taskService.updateTaskStatus(task.getId(), TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, done.getStatus());
    }

    @Test
    @DisplayName("6. Poora task update karne par naya owner name JOIN se refresh hota hai")
    void shouldUpdateTaskDetailsAndReassignOwner() {
        TaskItem task = taskService.addTask("Old title", "Old desc", aarav.getId(), Priority.LOW, LocalDate.now().plusDays(2));

        TaskItem updated = taskService.updateTask(
                task.getId(),
                "New title",
                "New desc",
                priya.getId(),
                Priority.CRITICAL,
                TaskStatus.IN_PROGRESS,
                LocalDate.now().plusDays(6)
        );

        assertEquals("New title", updated.getTitle());
        assertEquals("Priya Verma", updated.getEmployeeName());
        assertEquals(Priority.CRITICAL, updated.getPriority());
    }

    @Test
    @DisplayName("7. Task delete karne ke baad findById NotFoundException throw karta hai")
    void shouldDeleteTask() {
        TaskItem task = taskService.addTask("Delete me", "Temp task", aarav.getId(), Priority.LOW, LocalDate.now().plusDays(1));

        taskService.deleteTask(task.getId());

        assertThrows(NotFoundException.class, () -> taskService.getTaskById(task.getId()));
    }

    @Test
    @DisplayName("8. Dashboard SQL COUNT / GROUP BY totals aur overdue task sahi ginta hai")
    void shouldComputeDashboardSummaryWithSqlIncludingOverdue() throws Exception {
        taskService.addTask("Normal task", "On time", aarav.getId(), Priority.HIGH, LocalDate.now().plusDays(4));
        TaskItem doneTask = taskService.addTask("Finished task", "Complete", aarav.getId(), Priority.LOW, LocalDate.now().plusDays(2));
        taskService.updateTaskStatus(doneTask.getId(), TaskStatus.DONE);

        // Overdue task seedha SQL se insert kar rahe hain (kyunki Service past due date block karti hai)
        try (Connection connection = dbConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO tasks (title, description, employee_id, priority, status, due_date) VALUES (?, ?, ?, ?, ?, ?)"
             )) {
            statement.setString(1, "Overdue bug fix");
            statement.setString(2, "Purani date wala task");
            statement.setInt(3, priya.getId());
            statement.setString(4, "CRITICAL");
            statement.setString(5, "IN_PROGRESS");
            statement.setDate(6, Date.valueOf(LocalDate.now().minusDays(3)));
            statement.executeUpdate();
        }

        DashboardSummary summary = taskService.getDashboardSummary();
        assertEquals(2, summary.getTotalEmployees());
        assertEquals(3, summary.getTotalTasks());
        assertEquals(1, summary.getOverdueTasks());
        assertEquals(1, summary.getTaskCountByStatus().get(TaskStatus.TODO));
        assertEquals(1, summary.getTaskCountByStatus().get(TaskStatus.IN_PROGRESS));
        assertEquals(1, summary.getTaskCountByStatus().get(TaskStatus.DONE));
        assertEquals(1, summary.getTaskCountByPriority().get(Priority.CRITICAL));
        assertEquals(2, summary.getTaskCountByEmployee().get("Aarav Sharma"));
        assertEquals(1, summary.getTaskCountByEmployee().get("Priya Verma"));
    }

    @Test
    @DisplayName("9. Asli sql/seed.sql file bhi H2 MySQL-mode me bina error ke chalti hai aur overdue task rakhti hai")
    void shouldLoadSeedSqlSuccessfully() {
        DatabaseConnection seedDb = TestDatabaseSupport.createFreshH2Database("seed_verify_db");
        TestDatabaseSupport.executeSqlFile(seedDb, Path.of("sql/seed.sql"));

        TaskService seedTaskService = new TaskService(
                new JdbcTaskRepository(seedDb),
                new JdbcEmployeeRepository(seedDb)
        );

        DashboardSummary summary = seedTaskService.getDashboardSummary();
        assertEquals(3, summary.getTotalEmployees());
        assertEquals(5, summary.getTotalTasks());
        assertTrue(summary.getOverdueTasks() >= 1);
    }
}
