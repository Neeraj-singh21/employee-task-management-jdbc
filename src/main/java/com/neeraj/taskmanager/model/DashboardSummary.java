// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.model;

import java.util.Map;

/**
 * DashboardSummary ek simple data holder class (DTO) hai.
 * Isme rakhe saare numbers SQL COUNT aur GROUP BY queries se aate hain -
 * Java me poori list laakar loop se count nahi kiya jata!
 */
public class DashboardSummary {

    private final int totalEmployees;
    private final int totalTasks;
    private final int overdueTasks;
    private final Map<TaskStatus, Integer> taskCountByStatus;
    private final Map<Priority, Integer> taskCountByPriority;
    private final Map<String, Integer> taskCountByEmployee;

    public DashboardSummary(int totalEmployees,
                            int totalTasks,
                            int overdueTasks,
                            Map<TaskStatus, Integer> taskCountByStatus,
                            Map<Priority, Integer> taskCountByPriority,
                            Map<String, Integer> taskCountByEmployee) {
        this.totalEmployees = totalEmployees;
        this.totalTasks = totalTasks;
        this.overdueTasks = overdueTasks;
        this.taskCountByStatus = taskCountByStatus;
        this.taskCountByPriority = taskCountByPriority;
        this.taskCountByEmployee = taskCountByEmployee;
    }

    public int getTotalEmployees() {
        return totalEmployees;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getOverdueTasks() {
        return overdueTasks;
    }

    public Map<TaskStatus, Integer> getTaskCountByStatus() {
        return taskCountByStatus;
    }

    public Map<Priority, Integer> getTaskCountByPriority() {
        return taskCountByPriority;
    }

    public Map<String, Integer> getTaskCountByEmployee() {
        return taskCountByEmployee;
    }
}
