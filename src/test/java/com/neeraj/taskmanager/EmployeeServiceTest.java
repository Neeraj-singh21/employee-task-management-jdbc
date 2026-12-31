// Author: Neeraj Singh

package com.neeraj.taskmanager;

import com.neeraj.taskmanager.config.DatabaseConnection;
import com.neeraj.taskmanager.exception.NotFoundException;
import com.neeraj.taskmanager.exception.ValidationException;
import com.neeraj.taskmanager.model.Employee;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.repository.EmployeeRepository;
import com.neeraj.taskmanager.repository.JdbcEmployeeRepository;
import com.neeraj.taskmanager.repository.JdbcTaskRepository;
import com.neeraj.taskmanager.repository.TaskRepository;
import com.neeraj.taskmanager.service.EmployeeService;
import com.neeraj.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for EmployeeService and JdbcEmployeeRepository using H2 in MySQL mode.
 */
class EmployeeServiceTest {

    private static final AtomicInteger DB_COUNTER = new AtomicInteger(1);

    private EmployeeService employeeService;
    private TaskService taskService;
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setUp() {
        DatabaseConnection dbConnection = TestDatabaseSupport.createFreshH2Database(
                "employee_test_" + DB_COUNTER.getAndIncrement()
        );
        employeeRepository = new JdbcEmployeeRepository(dbConnection);
        TaskRepository taskRepository = new JdbcTaskRepository(dbConnection);
        employeeService = new EmployeeService(employeeRepository, taskRepository);
        taskService = new TaskService(taskRepository, employeeRepository);
    }

    @Test
    @DisplayName("1. Adds a valid employee and returns generated ID and createdAt")
    void shouldAddValidEmployeeAndReturnGeneratedId() {
        Employee saved = employeeService.addEmployee(
                "Neha Gupta", "NEHA@COMPANY.COM", "Engineering", "Java Developer"
        );

        assertTrue(saved.getId() > 0);
        assertEquals("neha@company.com", saved.getEmail());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    @DisplayName("2. Rejects duplicate email across employees")
    void shouldRejectDuplicateEmail() {
        employeeService.addEmployee("Amit", "amit@company.com", "QA", "Tester");

        assertThrows(
                ValidationException.class,
                () -> employeeService.addEmployee("Amit Duplicate", "AMIT@company.com", "HR", "Recruiter")
        );
    }

    @Test
    @DisplayName("3. Rejects invalid email format")
    void shouldRejectInvalidEmailFormat() {
        assertThrows(
                ValidationException.class,
                () -> employeeService.addEmployee("Rahul", "rahul-invalid-email", "Engineering", "Intern")
        );
    }

    @Test
    @DisplayName("4. Searches employees case-insensitively with SQL LIKE")
    void shouldSearchEmployeesByKeywordUsingSql() {
        employeeService.addEmployee("Aarav Sharma", "aarav@company.com", "Engineering", "Backend Dev");
        employeeService.addEmployee("Priya Verma", "priya@company.com", "QA", "QA Engineer");
        employeeService.addEmployee("Karan Singh", "karan@company.com", "Engineering", "DevOps");

        List<Employee> engMatches = employeeService.searchEmployees("engineering");
        assertEquals(2, engMatches.size());

        List<Employee> nameMatches = employeeService.searchEmployees("pri");
        assertEquals(1, nameMatches.size());
        assertEquals("Priya Verma", nameMatches.get(0).getName());
    }

    @Test
    @DisplayName("5. Allows keeping own email on update but blocks another employee's email")
    void shouldUpdateEmployeeAndEnforceUniqueEmail() {
        Employee first = employeeService.addEmployee("Aarav", "aarav@company.com", "Engineering", "Dev");
        employeeService.addEmployee("Priya", "priya@company.com", "QA", "Tester");

        Employee updated = employeeService.updateEmployee(
                first.getId(), "Aarav Sharma", "aarav@company.com", "Platform", "Senior Dev"
        );
        assertEquals("Aarav Sharma", updated.getName());
        assertEquals("Platform", updated.getDepartment());

        assertThrows(
                ValidationException.class,
                () -> employeeService.updateEmployee(
                        first.getId(), "Aarav", "priya@company.com", "Platform", "Senior Dev"
                )
        );
    }

    @Test
    @DisplayName("6. Deletes an employee with no assigned tasks")
    void shouldDeleteEmployeeWithoutTasks() {
        Employee employee = employeeService.addEmployee("Temp User", "temp@company.com", "Ops", "Support");

        employeeService.deleteEmployee(employee.getId());

        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeById(employee.getId()));
    }

    @Test
    @DisplayName("7. Blocks direct delete when employee still has assigned tasks")
    void shouldBlockDeletingEmployeeWithAssignedTasks() {
        Employee owner = employeeService.addEmployee("Vikram", "vikram@company.com", "Engineering", "Dev");
        taskService.addTask("API fix", "Fix login timeout", owner.getId(), Priority.HIGH, LocalDate.now().plusDays(3));

        assertThrows(ValidationException.class, () -> employeeService.deleteEmployee(owner.getId()));
        assertEquals(1, employeeService.getAllEmployees().size());
    }

    @Test
    @DisplayName("8. Transaction COMMIT: reassigns tasks and deletes the old employee together")
    void shouldReassignTasksAndDeleteEmployeeInTransaction() {
        Employee leaving = employeeService.addEmployee("Rohan", "rohan@company.com", "Design", "Designer");
        Employee receiver = employeeService.addEmployee("Meera", "meera@company.com", "Design", "Lead Designer");

        TaskItem task1 = taskService.addTask("Logo update", "Polish header logo", leaving.getId(), Priority.MEDIUM, LocalDate.now().plusDays(2));
        TaskItem task2 = taskService.addTask("Icon set", "Update menu icons", leaving.getId(), Priority.LOW, LocalDate.now().plusDays(4));

        int movedCount = employeeService.deleteEmployeeAndReassignTasks(leaving.getId(), receiver.getId());

        assertEquals(2, movedCount);
        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeById(leaving.getId()));
        assertEquals(receiver.getId(), taskService.getTaskById(task1.getId()).getEmployeeId());
        assertEquals("Meera", taskService.getTaskById(task1.getId()).getEmployeeName());
        assertEquals(receiver.getId(), taskService.getTaskById(task2.getId()).getEmployeeId());
    }

    @Test
    @DisplayName("9. Transaction ROLLBACK: leaves tasks and employee unchanged when target is missing")
    void shouldRollbackTransactionWhenTargetEmployeeDoesNotExist() {
        Employee leaving = employeeService.addEmployee("Sonia", "sonia@company.com", "QA", "QA Engineer");
        TaskItem task = taskService.addTask("Smoke test", "Verify core menu flows", leaving.getId(), Priority.HIGH, LocalDate.now().plusDays(1));

        // Call repository directly so the rollback path inside the transaction is exercised
        assertThrows(NotFoundException.class, () -> employeeRepository.deleteAndReassignTasks(leaving.getId(), 9999));

        assertEquals("Sonia", employeeService.getEmployeeById(leaving.getId()).getName());
        assertEquals(leaving.getId(), taskService.getTaskById(task.getId()).getEmployeeId());
    }
}
