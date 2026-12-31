// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * EmployeeService aur JdbcEmployeeRepository ke JUnit 5 tests (H2 in-memory DB ke saath).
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
    @DisplayName("1. Sahi employee add karne par database se generated ID aur createdAt milti hai")
    void shouldAddValidEmployeeAndReturnGeneratedId() {
        Employee saved = employeeService.addEmployee(
                "Neha Gupta", "NEHA@COMPANY.COM", "Engineering", "Java Developer"
        );

        assertTrue(saved.getId() > 0);
        assertEquals("neha@company.com", saved.getEmail());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    @DisplayName("2. Do employee ka same email nahi ho sakta (ValidationException)")
    void shouldRejectDuplicateEmail() {
        employeeService.addEmployee("Amit", "amit@company.com", "QA", "Tester");

        assertThrows(
                ValidationException.class,
                () -> employeeService.addEmployee("Amit Duplicate", "AMIT@company.com", "HR", "Recruiter")
        );
    }

    @Test
    @DisplayName("3. Galat email format reject hona chahiye")
    void shouldRejectInvalidEmailFormat() {
        assertThrows(
                ValidationException.class,
                () -> employeeService.addEmployee("Rahul", "rahul-galat-email", "Engineering", "Intern")
        );
    }

    @Test
    @DisplayName("4. SQL LIKE search case-insensitive tarike se matching employees laata hai")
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
    @DisplayName("5. Employee update karne par apna purana email allow hai, doosre ka nahi")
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
    @DisplayName("6. Bina task wala employee seedha delete ho sakta hai")
    void shouldDeleteEmployeeWithoutTasks() {
        Employee employee = employeeService.addEmployee("Temp User", "temp@company.com", "Ops", "Support");

        employeeService.deleteEmployee(employee.getId());

        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeById(employee.getId()));
    }

    @Test
    @DisplayName("7. Jiske naam par task hai wo employee seedha delete nahi hoga")
    void shouldBlockDeletingEmployeeWithAssignedTasks() {
        Employee owner = employeeService.addEmployee("Vikram", "vikram@company.com", "Engineering", "Dev");
        taskService.addTask("API fix", "Login timeout fix karo", owner.getId(), Priority.HIGH, LocalDate.now().plusDays(3));

        assertThrows(ValidationException.class, () -> employeeService.deleteEmployee(owner.getId()));
        assertEquals(1, employeeService.getAllEmployees().size());
    }

    @Test
    @DisplayName("8. Transaction COMMIT: tasks naye employee ko transfer hote hain aur purana employee delete hota hai")
    void shouldReassignTasksAndDeleteEmployeeInTransaction() {
        Employee leaving = employeeService.addEmployee("Rohan", "rohan@company.com", "Design", "Designer");
        Employee receiver = employeeService.addEmployee("Meera", "meera@company.com", "Design", "Lead Designer");

        TaskItem task1 = taskService.addTask("Logo update", "Header logo polish karo", leaving.getId(), Priority.MEDIUM, LocalDate.now().plusDays(2));
        TaskItem task2 = taskService.addTask("Icon set", "Naye menu icons banao", leaving.getId(), Priority.LOW, LocalDate.now().plusDays(4));

        int movedCount = employeeService.deleteEmployeeAndReassignTasks(leaving.getId(), receiver.getId());

        assertEquals(2, movedCount);
        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeById(leaving.getId()));
        assertEquals(receiver.getId(), taskService.getTaskById(task1.getId()).getEmployeeId());
        assertEquals("Meera", taskService.getTaskById(task1.getId()).getEmployeeName());
        assertEquals(receiver.getId(), taskService.getTaskById(task2.getId()).getEmployeeId());
    }

    @Test
    @DisplayName("9. Transaction ROLLBACK: agar target employee na ho to na task transfer honge na delete hoga")
    void shouldRollbackTransactionWhenTargetEmployeeDoesNotExist() {
        Employee leaving = employeeService.addEmployee("Sonia", "sonia@company.com", "QA", "QA Engineer");
        TaskItem task = taskService.addTask("Smoke test", "Core menu check karo", leaving.getId(), Priority.HIGH, LocalDate.now().plusDays(1));

        // Direct repository call taaki transaction ke andar ka rollback seedha test ho sake!
        assertThrows(NotFoundException.class, () -> employeeRepository.deleteAndReassignTasks(leaving.getId(), 9999));

        // Verify: kuch bhi nahi badla!
        assertEquals("Sonia", employeeService.getEmployeeById(leaving.getId()).getName());
        assertEquals(leaving.getId(), taskService.getTaskById(task.getId()).getEmployeeId());
    }
}
