<!-- Author: Neeraj Singh -->
# Employee Task Management System — JDBC & MySQL 8 Masterclass

These notes walk through every piece of the codebase — why the architecture looks the way it does, how plain JDBC talks to MySQL 8, what each SQL query actually returns, and where to look first when something breaks.

Keep the source files open side by side as you read through the chapters.

---

## Chapter 1: Why Use a Real Database Instead of Files?

Flat text files work fine for quick prototypes, but they fall apart quickly once real requirements show up:

| Flat File / In-Memory Storage | MySQL 8 Database |
|---|---|
| Reads and rewrites the whole file on updates | Reads or updates only the matching rows |
| Concurrent writes can overwrite each other | Transactions and row locks keep writes consistent |
| Searching requires loading everything and looping in Java | SQL `WHERE`, `LIKE`, and indexes filter at the DB engine |
| Uniqueness and references depend purely on Java code | `UNIQUE`, `FOREIGN KEY`, and `CHECK` guard data directly |
| Mid-operation crashes can leave half-written data | `COMMIT` and `ROLLBACK` keep multi-step writes atomic |

### Keeping Services Decoupled
Look at `Main.java`:
```java
EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);
```
The left side uses **interfaces**, the right side uses **JDBC classes**. Neither `EmployeeService` nor `TaskService` imports `java.sql.*` or references any `Jdbc*` class. If you ever swap storage layers (in-memory, plain JDBC, or an ORM), the business rules stay untouched.

### Why Enforce Key Rules in Two Places?
Both email uniqueness and employee-delete protection live in the service layer **and** in the database schema:
- **Service check:** catches the mistake early and gives the user a clean message without wasting a bad write.
- **Database constraint (`UNIQUE`, `FOREIGN KEY`):** acts as the final safety net if another tool, script, or concurrent request tries to insert bad data directly.

---

## Chapter 2: Relational Database Basics

Think of a database like an office filing cabinet:

- **Database (`task_manager_db`)**: the cabinet holding related tables.
- **Table (`employees`, `tasks`)**: a single sheet or register inside it.
- **Column (`id`, `name`, `email`)**: the named field every row shares.
- **Row (record)**: one employee or one task.
- **Primary Key (`id`)**: unique identifier for each row; never null, never duplicated. `AUTO_INCREMENT` lets MySQL assign `1, 2, 3...`.
- **Foreign Key (`tasks.employee_id -> employees.id`)**: instead of copying the employee's name, email, and department into every task row, you store just `employee_id`. The foreign key guarantees that ID actually exists in `employees`.

### `employees` Table
- `id` — `INT AUTO_INCREMENT PRIMARY KEY`
- `name` — `VARCHAR(100) NOT NULL`
- `email` — `VARCHAR(150) NOT NULL UNIQUE`
- `department` — `VARCHAR(80) NOT NULL`
- `role` — `VARCHAR(80) NOT NULL`
- `created_at` — `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

### `tasks` Table
- `id` — `INT AUTO_INCREMENT PRIMARY KEY`
- `title` — `VARCHAR(150) NOT NULL`
- `description` — `VARCHAR(500) NOT NULL`
- `employee_id` — `INT NOT NULL` (`FOREIGN KEY -> employees.id ON DELETE RESTRICT`)
- `priority` — `VARCHAR(20) NOT NULL` (`CHECK` limits values to `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`)
- `status` — `VARCHAR(20) NOT NULL` (`CHECK` limits values to `TODO`, `IN_PROGRESS`, `DONE`)
- `due_date` — `DATE NOT NULL`
- `created_at` — `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

---

## Chapter 3: How JDBC Works

JDBC (Java Database Connectivity) is Java's standard API for talking to relational databases. Since Java and MySQL speak different wire protocols, the **MySQL JDBC driver** (`mysql-connector-j`) sits in between and translates.

```mermaid
flowchart LR
    A["Java App (Main / Service / Repo)"] --> B["JDBC API (java.sql.*)"]
    B --> C["MySQL Driver (mysql-connector-j)"]
    C --> D["MySQL 8 Server (port 3306)"]
    D --> C
    C --> B
    B --> A
```

Four core types you see across the repositories:
1. **Driver (`com.mysql.cj.jdbc.Driver`)**: speaks the MySQL network protocol.
2. **Connection (`DriverManager.getConnection(...)`)**: the open session with the database. Always close it with `try-with-resources`.
3. **PreparedStatement**: a pre-parsed SQL template using `?` placeholders for parameters.
4. **ResultSet**: rows returned by a `SELECT` query. Iterate with `while (resultSet.next())` and map each row into a Java object.

Quick rule of thumb:
- `SELECT` uses `executeQuery()` and returns a `ResultSet`.
- `INSERT`, `UPDATE`, `DELETE` use `executeUpdate()` and return an `int` row count.

---

## Chapter 4: Tracing One Request End to End

Follow **Option 6 (Add task)** from the terminal down to MySQL and back:

```text
1. Main.handleAddTask()
   Reads title, description, employeeId, priority, and dueDate via ConsoleInput.
      |
      v
2. TaskService.addTask()
   Checks required fields, max lengths, non-past due date, and employee existence.
   Sets initial status to TODO.
      |
      v
3. TaskRepository -> JdbcTaskRepository.save()
   Opens a Connection in try-with-resources.
   Binds parameters 1..6 on PreparedStatement (with RETURN_GENERATED_KEYS).
   Calls executeUpdate().
      |
      v
4. MySQL 8 Server
   Validates NOT NULL, CHECK, and FOREIGN KEY rules.
   Writes the row and assigns the next auto-increment ID (say, 6).
      |
      v
5. JdbcTaskRepository.save()
   Reads ID 6 from getGeneratedKeys().
   Calls findById(6) with INNER JOIN so employeeName and createdAt come back.
   Closes ResultSet, PreparedStatement, and Connection automatically.
      |
      v
6. Main.handleAddTask()
   Prints: [OK] Task saved with generated ID: 6
```

---

## Chapter 5: Role of Every Class

| Class | Purpose | What breaks without it |
|---|---|---|
| `DatabaseConfig` | Reads URL, username, password from `database.properties` | Credentials end up hardcoded in source files |
| `DatabaseConnection` | Driver check, `openConnection()`, `testConnection()`, `closeQuietly()` | `DriverManager` boilerplate spreads into every repo |
| `DatabaseErrorTranslator` | Maps `SQLException` codes to readable messages and tips | Users see raw 40-line stack traces and numeric codes |
| `ValidationException` | Signals invalid input or a broken business rule | Input mistakes get mixed up with DB failures |
| `NotFoundException` | Signals a missing employee or task ID | Returning `null` risks `NullPointerException` |
| `DatabaseException` | Unchecked wrapper carrying a troubleshooting tip | Checked `SQLException` leaks into the service layer |
| `Priority` / `TaskStatus` | Enums for allowed values | String typos slip into queries and filters |
| `Employee` / `TaskItem` | Plain row models (`TaskItem` also holds joined `employeeName`) | Raw `ResultSet` objects leak across layers |
| `DashboardSummary` | Bundles all 6 dashboard stats into one object | Multiple awkward return values |
| `EmployeeRepository` / `TaskRepository` | Storage interface contracts | Service layer becomes tightly coupled to JDBC |
| `JdbcEmployeeRepository` | Employee SQL CRUD, `LIKE` search, reassign+delete transaction | No employee persistence |
| `JdbcTaskRepository` | Task SQL CRUD, `INNER JOIN`, dynamic filter, dashboard queries | No task persistence |
| `EmployeeService` / `TaskService` | All business rules and validation | Rules scatter across UI and SQL code |
| `ConsoleInput` | Safe `nextLine()` input helper | `nextInt()` newline bugs and crashes on typos |
| `Main` | Wires dependencies and runs the 12-option menu | No application entry point |

---

## Chapter 6: Every SQL Query Explained Line by Line

### 1. Insert Employee
```sql
INSERT INTO employees (name, email, department, role) VALUES (?, ?, ?, ?)
```
`id` and `created_at` are omitted because MySQL fills both automatically. Passing `Statement.RETURN_GENERATED_KEYS` lets us read the new ID via `getGeneratedKeys()`.

### 2. Case-Insensitive Email Lookup
```sql
SELECT id, name, email, department, role, created_at
FROM employees
WHERE LOWER(email) = LOWER(?)
```
Lowercasing both sides treats `Aarav@Company.com` and `aarav@company.com` as duplicates.

### 3. Employee Search
```sql
SELECT id, name, email, department, role, created_at
FROM employees
WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(department) LIKE ? OR LOWER(role) LIKE ?
ORDER BY id ASC
```
The `%` wildcards are wrapped in Java (`"%" + keyword.toLowerCase() + "%"`) and bound as a parameter.

### 4. Tasks With Owner Name (`INNER JOIN`)
```sql
SELECT t.id, t.title, t.description, t.employee_id, e.name AS employee_name,
       t.priority, t.status, t.due_date, t.created_at
FROM tasks t
INNER JOIN employees e ON t.employee_id = e.id
ORDER BY t.due_date ASC, t.id ASC
```
Table aliases (`t`, `e`) keep it readable. `e.name AS employee_name` brings back the owner's name in the same round trip.

### 5. Dynamic Safe Task Filter
```sql
SELECT ... FROM tasks t INNER JOIN employees e ON t.employee_id = e.id
WHERE 1 = 1
  AND (LOWER(t.title) LIKE ? OR LOWER(t.description) LIKE ? OR LOWER(e.name) LIKE ?)
  AND t.status = ?
  AND t.priority = ?
  AND t.employee_id = ?
ORDER BY t.due_date ASC, t.id ASC
```
Starting with `WHERE 1 = 1` lets each optional filter append `AND ...` cleanly. Only hardcoded SQL fragments and `?` placeholders are appended — user values go straight into `PreparedStatement.setObject()`.

### 6. Overdue Task Count
```sql
SELECT COUNT(*) AS total
FROM tasks
WHERE status <> 'DONE' AND due_date < CURRENT_DATE
```
`<>` means not equal. Any unfinished task whose due date is before today counts as overdue.

### 7. Counts by Status / Priority
```sql
SELECT status, COUNT(*) AS total FROM tasks GROUP BY status
```
`GROUP BY` groups rows sharing the same status and counts each bucket on the database side.

### 8. Tasks per Employee (`LEFT JOIN`)
```sql
SELECT e.name AS employee_name, COUNT(t.id) AS total
FROM employees e
LEFT JOIN tasks t ON e.id = t.employee_id
GROUP BY e.id, e.name
ORDER BY total DESC, e.name ASC
```
`LEFT JOIN` ensures employees with zero tasks still appear on the dashboard. Using `COUNT(t.id)` instead of `COUNT(*)` is important: when `t` has no matching row, `t.id` is `NULL`, so `COUNT(t.id)` accurately returns `0` instead of `1`.

---

## Chapter 7: `PreparedStatement` and SQL Injection

### Unsafe Pattern (Never Do This)
```java
String sql = "SELECT * FROM employees WHERE email = '" + userInput + "'";
```
If someone types `' OR '1'='1`, the query turns into:
```sql
SELECT * FROM employees WHERE email = '' OR '1'='1'
```
Because `'1'='1'` is always true, the filter breaks and returns every row in the table.

### Safe Pattern (`PreparedStatement`)
```java
String sql = "SELECT * FROM employees WHERE email = ?";
PreparedStatement statement = connection.prepareStatement(sql);
statement.setString(1, userInput);
```
The SQL structure is compiled first with a placeholder; `userInput` is sent strictly as data. Even `' OR '1'='1` is searched literally as an email string and matches nothing.

---

## Chapter 8: Transactions, `COMMIT`, and `ROLLBACK`

Think of transferring money between two bank accounts:
1. Subtract $100 from Account A.
2. Add $100 to Account B.

If step 1 succeeds and the app crashes before step 2, the money disappears. A transaction groups both statements so either **both succeed (`COMMIT`)** or **neither takes effect (`ROLLBACK`)**.

### How This App Uses a Transaction (`JdbcEmployeeRepository.deleteAndReassignTasks`)
1. `connection.setAutoCommit(false);` — pause auto-saving each query immediately.
2. Confirm `targetEmployeeId` exists.
3. Run `UPDATE tasks SET employee_id = ? WHERE employee_id = ?`.
4. Run `DELETE FROM employees WHERE id = ?`.
5. Call `connection.commit();` once both succeed.
6. In any `catch` block, call `connection.rollback();` so nothing is left half-done.
7. In `finally`, restore `connection.setAutoCommit(true);` and close the connection.

You can try this interactively via **Option 5**, and see it verified automatically in `EmployeeServiceTest` (tests 8 and 9).

---

## Chapter 9: Common Errors and First Checks

| Error / Code | Meaning | First thing to check |
|---|---|---|
| `Communications link failure` / `Connection refused` | Server is stopped or wrong port | Run `docker compose ps` (or check local MySQL service) and verify port `3306` in `database.properties`. |
| `Access denied for user` (`1045`) | Wrong username or password | Compare `database.properties` against `docker-compose.yml` or your local MySQL user. |
| `Unknown database 'task_manager_db'` (`1049`) | Database hasn't been created | Run `CREATE DATABASE task_manager_db;` and check `db.url`. |
| `Table ... doesn't exist` (`1146`) | Schema script hasn't run | Run `sql/schema.sql` (Docker: `docker compose down -v` then `docker compose up -d`). |
| `Foreign key constraint fails` (`1451` / `1452`) | Invalid `employee_id` or deleting an employee with tasks | Verify the target employee ID exists, or reassign tasks first. |
| `Duplicate entry ... for key 'email'` (`1062`) | Email already exists | Use a unique email address. |
| `No suitable driver` / `ClassNotFoundException` | MySQL driver missing from classpath | Check `pom.xml`, run `mvn clean package`, launch the shaded JAR. |
| `Config file 'database.properties' was not found` | Local config file not created yet | Copy `database.properties.example` to `database.properties`. |

---

## Chapter 10: Practice Exercises (Easy to Hard)

1. Add yourself as a 4th employee in `sql/seed.sql` and assign one task to see it on the dashboard.
2. Try inserting a duplicate email from the app (service error), then directly via SQL (database `UNIQUE` error).
3. Design a change to add an optional `phone VARCHAR(20)` column to `employees`. List every file you would update.
4. Add a rule in `TaskService`: `CRITICAL` tasks must have a due date within 7 days. Write a JUnit 5 test for it.
5. Add `findOverdueTasks()` to `TaskRepository` and `JdbcTaskRepository` using SQL `WHERE status <> 'DONE' AND due_date < CURRENT_DATE`.
6. Format the employee list output as aligned columns instead of pipe-separated lines.
7. Add a `task_history` table tracking status changes and update `updateStatus()` to write both rows in one transaction.
8. Add pagination (`LIMIT ? OFFSET ?`) to `JdbcEmployeeRepository.search()`.
9. Add an optional `db.debug=true` flag in `database.properties` to log query execution times in milliseconds.
10. Write a temporary `InMemoryEmployeeRepository` implementing `EmployeeRepository` and swap it in `Main.java` to confirm `EmployeeService` still works unchanged.

---

## Chapter 11: 10 Interview Questions & Answers

1. **What is JDBC and what does a JDBC driver do?**  
   JDBC is Java's standard database API. The driver translates Java calls into the target database's wire protocol.

2. **Difference between `Statement` and `PreparedStatement`?**  
   `PreparedStatement` compiles SQL separately from parameters using `?` placeholders, protecting against SQL injection and improving readability. `Statement` executes raw SQL strings and is unsafe with concatenated user input.

3. **What is SQL injection and how do you prevent it?**  
   Injecting untrusted input into a SQL string so it changes query logic (e.g., `' OR '1'='1`). Prevent it by always using parameterized queries (`PreparedStatement`).

4. **Why is `try-with-resources` important with JDBC?**  
   `Connection`, `PreparedStatement`, and `ResultSet` hold external resources. `try-with-resources` guarantees they close even when exceptions occur, preventing leaks.

5. **`executeQuery()` vs `executeUpdate()`?**  
   `executeQuery()` is for `SELECT` statements and returns a `ResultSet`. `executeUpdate()` is for `INSERT`, `UPDATE`, and `DELETE` and returns the affected row count.

6. **How do you get the auto-generated primary key after an `INSERT`?**  
   Pass `Statement.RETURN_GENERATED_KEYS` to `prepareStatement(...)`, execute the insert, then read the key from `statement.getGeneratedKeys()`.

7. **What is a transaction and why call `setAutoCommit(false)`?**  
   A transaction executes multiple SQL statements atomically. Disabling auto-commit delays persistence until `commit()` is called, allowing `rollback()` if anything fails midway.

8. **`INNER JOIN` vs `LEFT JOIN` in this codebase?**  
   Task listings use `INNER JOIN` because every task belongs to an existing employee. The dashboard's employee breakdown uses `LEFT JOIN` so employees with 0 tasks still appear.

9. **Why filter and count in SQL instead of looping in Java?**  
   Databases use indexes and avoid transferring thousands of rows over the network just to discard or count them in application memory.

10. **Why validate unique email in both Java and SQL?**  
    Java gives immediate, user-friendly feedback. The SQL `UNIQUE` constraint protects data integrity against race conditions and external writes.

---

## Chapter 12: Quick Readiness Checklist

- [ ] Can explain tables, rows, columns, primary keys, and foreign keys clearly
- [ ] Can start MySQL 8 via Docker Compose or locally and load `schema.sql` and `seed.sql`
- [ ] Never hardcodes credentials; loads them from `database.properties`
- [ ] Closes JDBC resources safely with `try-with-resources`
- [ ] Can explain why repository interfaces keep services decoupled from JDBC
- [ ] Uses `PreparedStatement` and `getGeneratedKeys()` consistently
- [ ] Reads and writes `WHERE`, `LIKE`, `INNER JOIN`, `LEFT JOIN`, `COUNT`, and `GROUP BY`
- [ ] Writes real transactions using `setAutoCommit(false)`, `commit()`, and `rollback()`
- [ ] Runs and writes JUnit 5 tests backed by H2 in MySQL mode
- [ ] Recognizes common MySQL errors (`1045`, `1049`, `1146`, `1062`, `1451`, connection refused)
