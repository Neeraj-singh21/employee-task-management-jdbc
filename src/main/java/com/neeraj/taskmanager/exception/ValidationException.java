// Author: Neeraj Singh
// Project 2: Employee Task Management System (JDBC + MySQL 8)

package com.neeraj.taskmanager.exception;

/**
 * Ye exception tab throw hoti hai jab user galat input deta hai ya koi business rule toot-ta hai.
 * Jaise: galat email format, duplicate email, ya purani due date.
 * Iska faayda: console menu ko pata chal jata hai ki galti database ki nahi, input/rule ki hai.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
