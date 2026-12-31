<!-- Author: Neeraj Singh -->
# sql/schema.sql

Defines the `employees` and `tasks` tables, constraints, and indexes.

A few deliberate choices:
- `DROP TABLE IF EXISTS tasks;` runs before `employees` because `tasks` owns the foreign key.
- `email` has `UNIQUE` and `tasks.employee_id` uses `FOREIGN KEY ... ON DELETE RESTRICT`, backing up the Java validation rules directly in the database.
- `priority` and `status` use `VARCHAR(20)` + `CHECK` instead of MySQL's `ENUM` so the exact same script runs on both MySQL 8 and H2 tests.
- Indexes on `employee_id`, `status`, `priority`, and `due_date` cover the joins, filters, and overdue dashboard queries.

`CREATE DATABASE` is intentionally left out so the script works cleanly in Docker init and H2 tests. On local MySQL, run `USE task_manager_db;` first.
