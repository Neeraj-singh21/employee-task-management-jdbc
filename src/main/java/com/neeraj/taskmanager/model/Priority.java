// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.model;

/**
 * Task ki priority dikhane wala enum.
 * Enum ka faayda: sirf 4 fixed valid values hi allow hoti hain, typo nahi ho sakta.
 */
public enum Priority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
