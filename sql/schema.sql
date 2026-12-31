-- Author: Neeraj Singh
-- Employee Task Management System (Plain JDBC + MySQL 8)
-- Creates the database tables and constraints.
-- On local MySQL, select your database first (USE task_manager_db;).
-- Docker Compose handles database selection automatically via MYSQL_DATABASE.

-- Drop child table first because tasks holds a foreign key to employees
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS employees;

-- ============================================================
-- Table: employees
-- Stores one row per employee.
-- ============================================================
CREATE TABLE employees (
    -- Integer auto-increment key: compact, fast for joins, assigned by the DB
    id INT AUTO_INCREMENT PRIMARY KEY,

    -- Variable-length name; cannot be left empty
    name VARCHAR(100) NOT NULL,

    -- UNIQUE enforces one email per employee at the database level as well
    email VARCHAR(150) NOT NULL UNIQUE,

    -- Short label such as Engineering, QA, HR, or Design
    department VARCHAR(80) NOT NULL,

    -- Job title such as Backend Developer or QA Engineer
    role VARCHAR(80) NOT NULL,

    -- Filled in automatically when the row is inserted
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- Table: tasks
-- Stores tasks assigned to an existing employee.
-- ============================================================
CREATE TABLE tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,

    title VARCHAR(150) NOT NULL,

    -- 500 chars keeps task descriptions focused and easy to validate
    description VARCHAR(500) NOT NULL,

    -- References employees.id; ON DELETE RESTRICT blocks deleting employees
    -- who still have tasks assigned to them.
    employee_id INT NOT NULL,

    -- VARCHAR + CHECK matches Java's Priority enum and runs cleanly on both MySQL 8 and H2
    priority VARCHAR(20) NOT NULL,

    -- VARCHAR + CHECK matches Java's TaskStatus enum and avoids vendor-specific ENUM syntax
    status VARCHAR(20) NOT NULL,

    -- Date only (no time component needed for due dates)
    due_date DATE NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_tasks_employee
        FOREIGN KEY (employee_id) REFERENCES employees(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_tasks_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),

    CONSTRAINT chk_tasks_status
        CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE'))
);

-- Indexes for joins, filters, and overdue queries
CREATE INDEX idx_tasks_employee_id ON tasks(employee_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
