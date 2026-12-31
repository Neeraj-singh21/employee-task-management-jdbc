// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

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
 * TaskService - saare Task business rules yahan rehte hain.
 * Isme bhi koi JDBC ya MySQL import nahi hai - sirf repository interfaces use hote hain.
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

        // Naya task hamesha TODO status se shuru hota hai.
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
                .orElseThrow(() -> new NotFoundException("Task ID " + taskId + " nahi mila."));
    }

    public List<TaskItem> searchAndFilterTasks(String keyword,
                                               TaskStatus status,
                                               Priority priority,
                                               Integer employeeId) {
        if (employeeId != null && !employeeRepository.existsById(employeeId)) {
            throw new NotFoundException("Filter ke liye diya gaya Employee ID " + employeeId + " nahi mila.");
        }
        return taskRepository.searchAndFilter(keyword, status, priority, employeeId);
    }

    public TaskItem updateTaskStatus(int taskId, TaskStatus newStatus) {
        if (newStatus == null) {
            throw new ValidationException("Task status chunnna zaroori hai.");
        }
        getTaskById(taskId);

        boolean updated = taskRepository.updateStatus(taskId, newStatus);
        if (!updated) {
            throw new NotFoundException("Task ID " + taskId + " ka status update nahi ho paya.");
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
            throw new ValidationException("Task status chunnna zaroori hai.");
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
            throw new NotFoundException("Task ID " + taskId + " update nahi ho paya.");
        }
        // Wapas JOIN ke saath laate hain taaki employeeName bhi naya update ho kar aaye.
        return getTaskById(taskId);
    }

    public void deleteTask(int taskId) {
        getTaskById(taskId);

        boolean deleted = taskRepository.deleteById(taskId);
        if (!deleted) {
            throw new NotFoundException("Task ID " + taskId + " delete nahi ho paya.");
        }
    }

    public DashboardSummary getDashboardSummary() {
        return taskRepository.getDashboardSummary();
    }

    private void ensureEmployeeExists(int employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new NotFoundException(
                    "Employee ID " + employeeId + " database me nahi mila. Task sirf asli employee ko hi diya ja sakta hai."
            );
        }
    }

    private void validatePriority(Priority priority) {
        if (priority == null) {
            throw new ValidationException("Priority chunnna zaroori hai (LOW, MEDIUM, HIGH, CRITICAL).");
        }
    }

    private void validateDueDateNotInPast(LocalDate dueDate) {
        if (dueDate == null) {
            throw new ValidationException("Due date khaali nahi ho sakti.");
        }
        if (dueDate.isBefore(LocalDate.now())) {
            throw new ValidationException(
                    "Due date peeche ki nahi ho sakti! Aaj ya aage ki date dalo (aaj: " + LocalDate.now() + ")."
            );
        }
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
}
