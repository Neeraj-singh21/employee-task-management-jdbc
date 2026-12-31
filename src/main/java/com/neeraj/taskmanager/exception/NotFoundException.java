// Author: Neeraj Singh

package com.neeraj.taskmanager.exception;

/**
 * Thrown when a requested employee or task does not exist in the database.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
