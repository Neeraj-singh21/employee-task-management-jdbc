// Author: Neeraj Singh

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.model.DashboardSummary;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.model.TaskStatus;

import java.util.List;
import java.util.Optional;

/**
 * Storage contract for task records.
 * Keeps SQL filtering and dashboard aggregation behind an interface.
 */
public interface TaskRepository {

    TaskItem save(TaskItem task);

    Optional<TaskItem> findById(int taskId);

    List<TaskItem> findAll();

    List<TaskItem> searchAndFilter(String keyword, TaskStatus status, Priority priority, Integer employeeId);

    boolean update(TaskItem task);

    boolean updateStatus(int taskId, TaskStatus newStatus);

    boolean deleteById(int taskId);

    int countByEmployeeId(int employeeId);

    DashboardSummary getDashboardSummary();
}
