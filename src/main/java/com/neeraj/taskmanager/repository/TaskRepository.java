// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.model.DashboardSummary;
import com.neeraj.taskmanager.model.Priority;
import com.neeraj.taskmanager.model.TaskItem;
import com.neeraj.taskmanager.model.TaskStatus;

import java.util.List;
import java.util.Optional;

/**
 * TaskRepository interface - Project 1 wala wahi contract hai!
 * Isse TaskService ko farak nahi padta ki data memory me rakha hai ya MySQL 8 database me.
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
