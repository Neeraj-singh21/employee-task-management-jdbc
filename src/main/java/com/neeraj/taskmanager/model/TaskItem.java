// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * TaskItem model class - database ke 'tasks' table ki ek row ko Java object ke roop me dikhati hai.
 *
 * Khas baat (Project 2 me):
 * 'employeeName' column tasks table me nahi hai! Wo SQL JOIN ke through
 * employees table se laaya jata hai taaki user ko sirf ID nahi, asli naam bhi dikhe.
 */
public class TaskItem {

    private int id;
    private String title;
    private String description;
    private int employeeId;
    private String employeeName;
    private Priority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;

    public TaskItem(int id,
                    String title,
                    String description,
                    int employeeId,
                    String employeeName,
                    Priority priority,
                    TaskStatus status,
                    LocalDate dueDate,
                    LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
    }

    public TaskItem(String title,
                    String description,
                    int employeeId,
                    Priority priority,
                    TaskStatus status,
                    LocalDate dueDate) {
        this(0, title, description, employeeId, null, priority, status, dueDate, null);
    }

    public boolean isOverdue() {
        return status != TaskStatus.DONE && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        String overdueTag = isOverdue() ? " [OVERDUE]" : "";
        String assignedDisplay = employeeName != null
                ? employeeName + " (ID: " + employeeId + ")"
                : "Employee ID: " + employeeId;
        return String.format("ID: %d | %s | Owner: %s | Priority: %s | Status: %s | Due: %s%s",
                id, title, assignedDisplay, priority, status, dueDate, overdueTag);
    }
}
