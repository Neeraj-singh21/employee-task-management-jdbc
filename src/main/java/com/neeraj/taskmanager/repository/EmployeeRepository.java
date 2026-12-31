// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.repository;

import com.neeraj.taskmanager.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * EmployeeRepository interface - Project 1 wala wahi contract hai!
 *
 * Is project ka sabse bada lesson:
 * Service layer sirf is interface ko jaanti hai. Peeche InMemory list ho, text file ho,
 * ya asli MySQL database (JdbcEmployeeRepository) - service layer ka code nahi badalta!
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
     * TRANSACTION method:
     * Ek employee ke saare tasks kisi doosre employee ko transfer karta hai
     * AUR us employee ko delete karta hai - dono kaam ek hi transaction me!
     * Dono safal honge (COMMIT), ya koi bhi fail hua to dono undo ho jayenge (ROLLBACK).
     *
     * @return kitne tasks transfer kiye gaye
     */
    int deleteAndReassignTasks(int employeeIdToDelete, int targetEmployeeId);
}
