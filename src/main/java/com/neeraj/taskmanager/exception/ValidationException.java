// Author: Neeraj Singh

package com.neeraj.taskmanager.exception;

/**
 * Thrown when user input is invalid or a business rule is violated
 * (for example, malformed email, duplicate email, or a past due date).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
