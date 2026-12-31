// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.exception;

/**
 * Ye exception tab throw hoti hai jab koi Employee ya Task database me nahi milta.
 * Jaise: galat ID search karne par, ya non-existent employee ko task assign karne par.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
