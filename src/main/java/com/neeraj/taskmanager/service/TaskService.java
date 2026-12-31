// Author: Neeraj Singh

package com.neeraj.taskmanager.service;

import com.neeraj.taskmanager.exception.NotFoundException;
import com.neeraj.taskmanager.exception.ValidationException;
import com.neeraj.taskmanager.model.DashboardSummary;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.model.TaskStatus;
import com.neeraj.taskmanager.repository.EmployeeRepository;
import com.neeraj.taskmanager.repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Business rules for tasks.
 * Depends only on repository interfaces (no java.sql or JDBC imports).
 */
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public TaskService(TaskRepository taskRepository, EmployeeRepository employeeRepository) {
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    public TaskItem addTask(String title,
                            String description,
                            int employeeId,
                            Priority priority,
                            LocalDate dueDate) {
        String cleanTitle = validateRequiredText(title, "Task title", 150);
        String cleanDescription = validateRequiredText(description, "Task description", 500);
        validatePriority(priority);
        validateDueDateNotInPast(dueDate);
        ensureEmployeeExists(employeeId);

        // New tasks always start in TODO status
        TaskItem newTask = new TaskItem(
                cleanTitle,
                cleanDescription,
                employeeId,
                priority,
                TaskStatus.TODO,
                dueDate
        );
        return taskRepository.save(newTask);
    }

    public List<TaskItem> getAllTasks() {
        return taskRepository.findAll();
    }

    public TaskItem getTaskById(int taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task ID " + taskId + " was not found."));
    }

    public List<TaskItem> searchAndFilterTasks(String keyword,
                                               TaskStatus status,
                                               Priority priority,
                                               Integer employeeId) {
        if (employeeId != null && !employeeRepository.existsById(employeeId)) {
            throw new NotFoundException("Employee ID " + employeeId + " used in the filter does not exist.");
        }
        return taskRepository.searchAndFilter(keyword, status, priority, employeeId);
    }

    public TaskItem updateTaskStatus(int taskId, TaskStatus newStatus) {
        if (newStatus == null) {
            throw new ValidationException("Task status is required.");
        }
        getTaskById(taskId);

        boolean updated = taskRepository.updateStatus(taskId, newStatus);
        if (!updated) {
            throw new NotFoundException("Status for Task ID " + taskId + " could not be updated.");
        }
        return getTaskById(taskId);
    }

    public TaskItem updateTask(int taskId,
                               String title,
                               String description,
                               int employeeId,
                               Priority priority,
                               TaskStatus status,
                               LocalDate dueDate) {
        TaskItem existing = getTaskById(taskId);

        String cleanTitle = validateRequiredText(title, "Task title", 150);
        String cleanDescription = validateRequiredText(description, "Task description", 500);
        validatePriority(priority);
        if (status == null) {
            throw new ValidationException("Task status is required.");
        }
        validateDueDateNotInPast(dueDate);
        ensureEmployeeExists(employeeId);

        existing.setTitle(cleanTitle);
        existing.setDescription(cleanDescription);
        existing.setEmployeeId(employeeId);
        existing.setPriority(priority);
        existing.setStatus(status);
        existing.setDueDate(dueDate);

        boolean updated = taskRepository.update(existing);
        if (!updated) {
            throw new NotFoundException("Task ID " + taskId + " could not be updated.");
        }
        // Re-fetch with JOIN so employeeName reflects any owner change
        return getTaskById(taskId);
    }

    public void deleteTask(int taskId) {
        getTaskById(taskId);

        boolean deleted = taskRepository.deleteById(taskId);
        if (!deleted) {
            throw new NotFoundException("Task ID " + taskId + " could not be deleted.");
        }
    }

    public DashboardSummary getDashboardSummary() {
        return taskRepository.getDashboardSummary();
    }

    private void ensureEmployeeExists(int employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new NotFoundException(
                    "Employee ID " + employeeId + " does not exist. Tasks can only be assigned to an existing employee."
            );
        }
    }

    private void validatePriority(Priority priority) {
        if (priority == null) {
            throw new ValidationException("Priority is required (LOW, MEDIUM, HIGH, CRITICAL).");
        }
    }

    private void validateDueDateNotInPast(LocalDate dueDate) {
        if (dueDate == null) {
            throw new ValidationException("Due date cannot be empty.");
        }
        if (dueDate.isBefore(LocalDate.now())) {
            throw new ValidationException(
                    "Due date cannot be in the past. Use today (" + LocalDate.now() + ") or a later date."
            );
        }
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
}
