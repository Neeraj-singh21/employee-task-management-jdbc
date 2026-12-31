// Author: Neeraj Singh

package com.neeraj.taskmanager.service;

import com.neeraj.taskmanager.exception.NotFoundException;
import com.neeraj.taskmanager.exception.ValidationException;
import com.neeraj.taskmanager.model.Employee;
import com.neeraj.taskmanager.repository.EmployeeRepository;
import com.neeraj.taskmanager.repository.TaskRepository;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Business rules for employees.
 * Depends only on repository interfaces (no java.sql or JDBC imports).
 */
public class EmployeeService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;

    public EmployeeService(EmployeeRepository employeeRepository, TaskRepository taskRepository) {
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
    }

    public Employee addEmployee(String name, String email, String department, String role) {
        String cleanName = validateRequiredText(name, "Employee name", 100);
        String cleanEmail = validateEmail(email);
        String cleanDepartment = validateRequiredText(department, "Department", 80);
        String cleanRole = validateRequiredText(role, "Role", 80);

        // Checked here for quick feedback; the DB UNIQUE constraint backs it up
        Optional<Employee> existing = employeeRepository.findByEmail(cleanEmail);
        if (existing.isPresent()) {
            throw new ValidationException(
                    "Email '" + cleanEmail + "' is already assigned to Employee ID " + existing.get().getId() + "."
            );
        }

        Employee newEmployee = new Employee(cleanName, cleanEmail, cleanDepartment, cleanRole);
        return employeeRepository.save(newEmployee);
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(int employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee ID " + employeeId + " was not found."));
    }

    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ValidationException("Search keyword cannot be empty.");
        }
        return employeeRepository.search(keyword.trim());
    }

    public Employee updateEmployee(int employeeId, String name, String email, String department, String role) {
        Employee existing = getEmployeeById(employeeId);

        String cleanName = validateRequiredText(name, "Employee name", 100);
        String cleanEmail = validateEmail(email);
        String cleanDepartment = validateRequiredText(department, "Department", 80);
        String cleanRole = validateRequiredText(role, "Role", 80);

        // Allow keeping the employee's own email, reject emails owned by someone else
        Optional<Employee> employeeWithSameEmail = employeeRepository.findByEmail(cleanEmail);
        if (employeeWithSameEmail.isPresent() && employeeWithSameEmail.get().getId() != employeeId) {
            throw new ValidationException(
                    "Email '" + cleanEmail + "' is already used by Employee ID "
                            + employeeWithSameEmail.get().getId() + "."
            );
        }

        existing.setName(cleanName);
        existing.setEmail(cleanEmail);
        existing.setDepartment(cleanDepartment);
        existing.setRole(cleanRole);

        boolean updated = employeeRepository.update(existing);
        if (!updated) {
            throw new NotFoundException("Employee ID " + employeeId + " could not be updated.");
        }
        return existing;
    }

    /**
     * Deletes an employee directly only when no tasks are assigned to them.
     * The database foreign key (ON DELETE RESTRICT) enforces the same rule.
     */
    public void deleteEmployee(int employeeId) {
        getEmployeeById(employeeId);

        int assignedTaskCount = taskRepository.countByEmployeeId(employeeId);
        if (assignedTaskCount > 0) {
            throw new ValidationException(
                    "Cannot delete Employee ID " + employeeId + " directly because "
                            + assignedTaskCount + " task(s) are still assigned. Reassign those tasks first."
            );
        }

        boolean deleted = employeeRepository.deleteById(employeeId);
        if (!deleted) {
            throw new NotFoundException("Employee ID " + employeeId + " was not found.");
        }
    }

    /**
     * Reassigns all tasks to targetEmployeeId and deletes employeeIdToDelete
     * inside a single atomic transaction.
     */
    public int deleteEmployeeAndReassignTasks(int employeeIdToDelete, int targetEmployeeId) {
        if (employeeIdToDelete == targetEmployeeId) {
            throw new ValidationException(
                    "Cannot reassign tasks to the same employee being deleted. Pick a different employee."
            );
        }

        getEmployeeById(employeeIdToDelete);
        getEmployeeById(targetEmployeeId);

        return employeeRepository.deleteAndReassignTasks(employeeIdToDelete, targetEmployeeId);
    }

    public int countAssignedTasks(int employeeId) {
        return taskRepository.countByEmployeeId(employeeId);
    }

    private String validateRequiredText(String value, String fieldName, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " cannot exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    private String validateEmail(String email) {
        String cleanEmail = validateRequiredText(email, "Email", 150).toLowerCase();
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new ValidationException("Email '" + email + "' is not in a valid format (example: name@company.com).");
        }
        return cleanEmail;
    }
}
