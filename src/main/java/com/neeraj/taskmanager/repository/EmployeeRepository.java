// Author: Neeraj Singh

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Storage contract for employee records.
 * The service layer depends only on this interface, not on any JDBC class.
 */
public interface EmployeeRepository {

    Employee save(Employee employee);

    Optional<Employee> findById(int employeeId);

    Optional<Employee> findByEmail(String email);

    List<Employee> findAll();

    List<Employee> search(String keyword);

    boolean update(Employee employee);

    boolean deleteById(int employeeId);

    boolean existsById(int employeeId);

    /**
     * Transfers all tasks from one employee to another and deletes the original
     * employee inside a single database transaction (both commit or both roll back).
     *
     * @return number of reassigned tasks
     */
    int deleteAndReassignTasks(int employeeIdToDelete, int targetEmployeeId);
}
