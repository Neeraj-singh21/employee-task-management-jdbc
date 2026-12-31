// Author: Neeraj Singh

package com.neeraj.taskmanager.model;

import java.time.LocalDateTime;

/**
 * Represents one row from the employees table.
 */
public class Employee {

    private int id;
    private String name;
    private String email;
    private String department;
    private String role;
    private LocalDateTime createdAt;

    public Employee(int id, String name, String email, String department, String role, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.role = role;
        this.createdAt = createdAt;
    }

    public Employee(String name, String email, String department, String role) {
        this(0, name, email, department, role, null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s | Dept: %s | Role: %s",
                id, name, email, department, role);
    }
}
