// Author: Neeraj Singh

package com.neeraj.taskmanager.model;

/**
 * Allowed task priorities. Matches the CHECK constraint in sql/schema.sql.
 */
public enum Priority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
