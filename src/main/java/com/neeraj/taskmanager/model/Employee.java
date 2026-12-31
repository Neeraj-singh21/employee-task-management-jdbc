// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.model;

import java.time.LocalDateTime;

/**
 * Employee model class - database ke 'employees' table ki ek row ko Java object ke roop me dikhati hai.
 * Project 1 me bhi yahi class thi; bas createdAt field DB ke TIMESTAMP se automatic aati hai.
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
        return String.format("ID: %d | Naam: %s | Email: %s | Dept: %s | Role: %s",
                id, name, email, department, role);
    }
}
