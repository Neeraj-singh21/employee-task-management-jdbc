// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * EmployeeService - saare Employee business rules yahan rehte hain.
 *
 * DHYAN SE DEKHO:
 * Is class me kahin bhi 'java.sql' ya 'JdbcEmployeeRepository' ka naam nahi hai!
 * Ye sirf EmployeeRepository aur TaskRepository interfaces par depend karti hai.
 * Isi wajah se Project 1 (FileStorage/InMemory) se Project 2 (MySQL JDBC) par aane par
 * service layer ko bilkul todna nahi pada!
 */
public class EmployeeService {

    // Simple aur reliable email validation pattern
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;

    public EmployeeService(EmployeeRepository employeeRepository, TaskRepository taskRepository) {
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
    }

    public Employee addEmployee(String name, String email, String department, String role) {
        String cleanName = validateRequiredText(name, "Employee ka naam", 100);
        String cleanEmail = validateEmail(email);
        String cleanDepartment = validateRequiredText(department, "Department", 80);
        String cleanRole = validateRequiredText(role, "Role", 80);

        // Rule 1: Do employee ka same email nahi ho sakta.
        // Note: Ye rule database ke UNIQUE constraint par bhi laga hai (double safety!).
        Optional<Employee> existing = employeeRepository.findByEmail(cleanEmail);
        if (existing.isPresent()) {
            throw new ValidationException(
                    "Email '" + cleanEmail + "' pehle se Employee ID " + existing.get().getId() + " ke paas hai."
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
                .orElseThrow(() -> new NotFoundException("Employee ID " + employeeId + " nahi mila."));
    }

    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ValidationException("Search keyword khaali nahi ho sakta.");
        }
        return employeeRepository.search(keyword.trim());
    }

    public Employee updateEmployee(int employeeId, String name, String email, String department, String role) {
        Employee existing = getEmployeeById(employeeId);

        String cleanName = validateRequiredText(name, "Employee ka naam", 100);
        String cleanEmail = validateEmail(email);
        String cleanDepartment = validateRequiredText(department, "Department", 80);
        String cleanRole = validateRequiredText(role, "Role", 80);

        // Agar email badla gaya hai to check karo ki kisi DOOSRE employee ka na ho.
        Optional<Employee> employeeWithSameEmail = employeeRepository.findByEmail(cleanEmail);
        if (employeeWithSameEmail.isPresent() && employeeWithSameEmail.get().getId() != employeeId) {
            throw new ValidationException(
                    "Email '" + cleanEmail + "' pehle se kisi doosre employee (ID "
                            + employeeWithSameEmail.get().getId() + ") ke paas hai."
            );
        }

        existing.setName(cleanName);
        existing.setEmail(cleanEmail);
        existing.setDepartment(cleanDepartment);
        existing.setRole(cleanRole);

        boolean updated = employeeRepository.update(existing);
        if (!updated) {
            throw new NotFoundException("Employee ID " + employeeId + " update nahi ho paya.");
        }
        return existing;
    }

    /**
     * Normal delete: agar employee ke naam par ek bhi task hai, to delete mana kar dega!
     * Ye rule Service me bhi hai aur database ke FOREIGN KEY (ON DELETE RESTRICT) me bhi.
     */
    public void deleteEmployee(int employeeId) {
        getEmployeeById(employeeId);

        int assignedTaskCount = taskRepository.countByEmployeeId(employeeId);
        if (assignedTaskCount > 0) {
            throw new ValidationException(
                    "Employee ID " + employeeId + " ko seedha delete nahi kar sakte kyunki uske naam par "
                            + assignedTaskCount + " task(s) hain. Pehle tasks kisi doosre employee ko transfer karein."
            );
        }

        boolean deleted = employeeRepository.deleteById(employeeId);
        if (!deleted) {
            throw new NotFoundException("Employee ID " + employeeId + " nahi mila.");
        }
    }

    /**
     * Transaction wala delete:
     * Employee ke saare tasks target employee ko transfer karta hai AUR employee ko delete karta hai.
     * Dono kaam ek hi atomic transaction me hote hain (commit / rollback).
     */
    public int deleteEmployeeAndReassignTasks(int employeeIdToDelete, int targetEmployeeId) {
        if (employeeIdToDelete == targetEmployeeId) {
            throw new ValidationException(
                    "Same employee ko tasks transfer nahi kar sakte! Koi doosra target employee chuno."
            );
        }

        // Source aur target dono ke exist karne ki jaanch (target DB transaction ke andar bhi check hota hai)
        getEmployeeById(employeeIdToDelete);
        getEmployeeById(targetEmployeeId);

        return employeeRepository.deleteAndReassignTasks(employeeIdToDelete, targetEmployeeId);
    }

    public int countAssignedTasks(int employeeId) {
        return taskRepository.countByEmployeeId(employeeId);
    }

    private String validateRequiredText(String value, String fieldName, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " khaali nahi ho sakta.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " " + maxLength + " aksharon se bada nahi ho sakta.");
        }
        return trimmed;
    }

    private String validateEmail(String email) {
        String cleanEmail = validateRequiredText(email, "Email", 150).toLowerCase();
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new ValidationException("Email '" + email + "' galat format me hai. Sahi example: name@company.com");
        }
        return cleanEmail;
    }
}
