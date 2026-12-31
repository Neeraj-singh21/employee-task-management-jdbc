// Author: Neeraj Singh

package com.neeraj.taskmanager.model;

import java.util.Map;

/**
 * Holds dashboard totals computed in SQL using COUNT, GROUP BY, and LEFT JOIN.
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
