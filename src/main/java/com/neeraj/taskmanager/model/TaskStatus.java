// Author: Neeraj Singh

package com.neeraj.taskmanager.model;

/**
 * Allowed task states. Matches the CHECK constraint in sql/schema.sql.
 */
public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}
