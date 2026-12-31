<!-- Author: Neeraj Singh -->
# Employee Task Management System (Plain JDBC + MySQL 8)

**Author:** Neeraj Singh  
**Tech Stack:** Java 21 (JDK 17+ compatible) • Maven • MySQL 8 • Plain JDBC • JUnit 5 • H2 (tests) • Docker Compose

A console-based Employee Task Management System built with **plain JDBC and MySQL 8** — no Spring, Hibernate, or JPA. It demonstrates layered architecture, parameterized SQL with `PreparedStatement`, `INNER JOIN` / `LEFT JOIN` queries, atomic JDBC transactions (`COMMIT` / `ROLLBACK`), externalized database configuration, friendly error translation, and automated testing with H2.

- **New here?** Follow [STEP_BY_STEP_GUIDE.md](STEP_BY_STEP_GUIDE.md) to clone, configure, and run it locally.
- **Want to trace the codebase in order?** Open [PROJECT_FLOW_0_TO_END.md](PROJECT_FLOW_0_TO_END.md) (every file also has a short `<filename>.md` note right underneath it).
- **Deep dive notes:** Read [MASTERCLASS.md](MASTERCLASS.md) for SQL breakdowns, JDBC diagrams, transactions, troubleshooting, exercises, and interview Q&A *(written in Hinglish)*.

---

## Features (12 Console Menu Options)

1. **Add Employee** — saves to MySQL and returns the auto-generated ID (`getGeneratedKeys()`).
2. **View All Employees** — lists all records from `employees`.
3. **Search Employees** — case-insensitive SQL `WHERE` + `LIKE` search across name, email, department, and role.
4. **Update Employee** — keeps existing values when you press Enter; blocks duplicate emails used by another employee.
5. **Delete Employee** — blocks direct deletion if tasks are assigned; offers an **atomic JDBC transaction** option to reassign all tasks to another employee and delete in one unit of work.
6. **Add Task** — validates that the assigned employee exists and the due date is not in the past.
7. **View All Tasks** — fetches owner names via SQL `INNER JOIN` and flags overdue tasks with `[OVERDUE]`.
8. **Search / Filter Tasks** — combines optional keyword, status, priority, and employee ID filters safely in SQL.
9. **Update Task Status** — transitions between `TODO`, `IN_PROGRESS`, and `DONE`.
10. **Update Task** — edit any field; refreshes the owner name via JOIN afterward.
11. **Delete Task** — confirmation prompt before removing the row.
12. **Dashboard** — calculates totals, overdue count, status/priority breakdowns, and tasks per employee entirely in SQL (`COUNT`, `GROUP BY`, and `LEFT JOIN`).

---

## Folder Structure

```text
employee-task-management-jdbc/
├── pom.xml                                  # Maven config (MySQL driver, JUnit 5, H2, shaded JAR)
├── docker-compose.yml                       # MySQL 8 container with automatic schema/seed initialization
├── database.properties.example              # Config template committed to Git
├── run.bat                                  # Windows build + run script
├── run.sh                                   # Linux / macOS / Git Bash build + run script
├── STEP_BY_STEP_GUIDE.md                    # Beginner setup guide (clone to local run)
├── PROJECT_FLOW_0_TO_END.md                 # End-to-end file execution order and diagram
├── MASTERCLASS.md                           # 12-chapter JDBC & SQL guide (Hinglish)
├── README.md                                # Project overview and setup
├── sql/
│   ├── schema.sql                           # employees & tasks tables, PK, FK, UNIQUE, CHECK, indexes
│   └── seed.sql                             # 3 sample employees + 5 tasks (includes 1 overdue task)
└── src/
    ├── main/java/com/neeraj/taskmanager/
    │   ├── Main.java                        # Entry point, manual wiring, 12-option menu
    │   ├── config/
    │   │   ├── DatabaseConfig.java          # Reads database.properties (no hardcoded passwords)
    │   │   ├── DatabaseConnection.java      # Driver check, open / validate / safe close helpers
    │   │   └── DatabaseErrorTranslator.java # Converts SQLException codes into clear messages
    │   ├── exception/
    │   │   ├── DatabaseException.java
    │   │   ├── NotFoundException.java
    │   │   └── ValidationException.java
    │   ├── model/
    │   │   ├── DashboardSummary.java
    │   │   ├── Employee.java
    │   │   ├── Priority.java
    │   │   ├── TaskItem.java
    │   │   └── TaskStatus.java
    │   ├── repository/
    │   │   ├── EmployeeRepository.java      # Interface contract (+ transactional reassign/delete)
    │   │   ├── TaskRepository.java          # Interface contract
    │   │   ├── JdbcEmployeeRepository.java  # Plain JDBC + PreparedStatement + Transaction
    │   │   └── JdbcTaskRepository.java      # Plain JDBC + JOIN + dynamic filter + COUNT/GROUP BY
    │   ├── service/
    │   │   ├── EmployeeService.java         # Employee business rules (zero JDBC imports)
    │   │   └── TaskService.java             # Task business rules (zero JDBC imports)
    │   └── util/
    │       └── ConsoleInput.java            # Safe Scanner wrapper (avoids nextInt newline bugs)
    └── test/java/com/neeraj/taskmanager/
        ├── TestDatabaseSupport.java         # Fresh H2 (MySQL mode) + schema.sql loader
        ├── EmployeeServiceTest.java         # 9 JUnit 5 tests (includes COMMIT & ROLLBACK)
        ├── TaskServiceTest.java             # 9 JUnit 5 tests (JOIN, filters, dashboard, seed.sql)
        └── DatabaseErrorTranslatorTest.java # 3 JUnit 5 error-translation tests
```

> Local `database.properties` and `target/` are listed in `.gitignore` so credentials and build artifacts are never pushed to GitHub. Each file above also has a matching `<filename>.md` note right beside it.

---

## Running with Docker Compose (Recommended)

1. **Start MySQL 8:**
   ```bash
   docker compose up -d
   ```
   On first startup, Docker automatically runs `sql/schema.sql` and `sql/seed.sql`. Check status with:
   ```bash
   docker compose ps
   ```

2. **Create your local config file:**
   - Windows CMD: `copy database.properties.example database.properties`
   - Windows PowerShell: `Copy-Item database.properties.example database.properties`
   - Linux / macOS / Git Bash: `cp database.properties.example database.properties`

   Use the credentials matching `docker-compose.yml`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/task_manager_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   db.username=task_user
   db.password=task_password_123
   ```

3. **Build and run the application:**
   - Windows: `.\run.bat`
   - Linux / macOS / Git Bash: `chmod +x run.sh && ./run.sh`

**Useful Docker commands:**
```bash
# Stop container (keeps your data)
docker compose down

# Wipe volume and re-run schema.sql + seed.sql fresh
docker compose down -v
docker compose up -d
```

---

## Running with Local MySQL 8 (Without Docker)

1. Install and start your local MySQL 8 server.
2. Create the database and user in MySQL Workbench or the MySQL CLI:
   ```sql
   CREATE DATABASE task_manager_db;
   CREATE USER 'task_user'@'localhost' IDENTIFIED BY 'task_password_123';
   GRANT ALL PRIVILEGES ON task_manager_db.* TO 'task_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. Run the schema and seed scripts:
   ```bash
   mysql -u task_user -p task_manager_db < sql/schema.sql
   mysql -u task_user -p task_manager_db < sql/seed.sql
   ```
4. Copy `database.properties.example` to `database.properties` and fill in your local URL, port, username, and password.
5. Launch the app using `.\run.bat` (Windows) or `./run.sh` (Linux / macOS / Git Bash).

---

## Running Automated Tests (No MySQL Required)

All **21 JUnit 5 tests** run against an H2 in-memory database in MySQL mode and execute the real `sql/schema.sql` and `sql/seed.sql` files:

```bash
mvn test
```

If you are using JDK 17 instead of JDK 21, change `<maven.compiler.release>21</maven.compiler.release>` in `pom.xml` to `17`.
