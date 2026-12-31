<!-- Author: Neeraj Singh -->
# End-to-End File Flow

Every file in this repo has a short `<filename>.md` note right beside it so you can read what it does without switching tabs. If you want to follow the full flow from start to finish in one place, use the diagram and table below.

```mermaid
flowchart TD
    S0["0. pom.xml (Build & Drivers)"] --> S1["1. docker-compose.yml or Local MySQL"]
    S1 --> S2["2. sql/schema.sql -> sql/seed.sql"]
    S2 --> S3["3. database.properties (from .example)"]
    S3 --> S4["4. run.bat / run.sh -> Main.java"]
    S4 --> S5["5. DatabaseConfig -> DatabaseConnection"]
    S5 --> S6["6. ConsoleInput (User Input)"]
    S6 --> S7["7. EmployeeService / TaskService (Business Rules)"]
    S7 --> S8["8. EmployeeRepository / TaskRepository (Interfaces)"]
    S8 --> S9["9. JdbcEmployeeRepository / JdbcTaskRepository (SQL)"]
    S9 --> S10["10. MySQL 8 (ResultSet or Error -> DatabaseErrorTranslator)"]
    S10 --> S11["11. Models (Employee / TaskItem / DashboardSummary)"]
    S11 --> S4
```

| Order | File | Side Note | Role |
|---|---|---|---|
| 0 | [pom.xml](pom.xml) | [pom.xml.md](pom.xml.md) | Maven dependencies, compiler target, and shaded JAR setup |
| 1 | [docker-compose.yml](docker-compose.yml) | [docker-compose.yml.md](docker-compose.yml.md) | Starts MySQL 8 and loads initial SQL scripts |
| 1.1 | [sql/schema.sql](sql/schema.sql) | [sql/schema.sql.md](sql/schema.sql.md) | `employees` and `tasks` tables, PK, FK, UNIQUE, CHECK, indexes |
| 1.2 | [sql/seed.sql](sql/seed.sql) | [sql/seed.sql.md](sql/seed.sql.md) | 3 sample employees and 5 tasks (1 overdue) |
| 2 | [database.properties.example](database.properties.example) | [database.properties.example.md](database.properties.example.md) | Config template committed safely without credentials |
| 3A | [run.bat](run.bat) | [run.bat.md](run.bat.md) | Windows build and launch helper |
| 3B | [run.sh](run.sh) | [run.sh.md](run.sh.md) | Linux / macOS / Git Bash build and launch helper |
| 4 | [Main.java](src/main/java/com/neeraj/taskmanager/Main.java) | [Main.java.md](src/main/java/com/neeraj/taskmanager/Main.java.md) | Entry point, manual wiring, and 12-option menu |
| 5.1 | [DatabaseConfig.java](src/main/java/com/neeraj/taskmanager/config/DatabaseConfig.java) | [DatabaseConfig.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseConfig.java.md) | Loads URL, username, and password from `database.properties` |
| 5.2 | [DatabaseConnection.java](src/main/java/com/neeraj/taskmanager/config/DatabaseConnection.java) | [DatabaseConnection.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseConnection.java.md) | Driver check, opening connections, startup ping, safe close |
| 5.3 | [DatabaseErrorTranslator.java](src/main/java/com/neeraj/taskmanager/config/DatabaseErrorTranslator.java) | [DatabaseErrorTranslator.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseErrorTranslator.java.md) | Maps SQLState/error codes to readable messages and tips |
| 6 | [ConsoleInput.java](src/main/java/com/neeraj/taskmanager/util/ConsoleInput.java) | [ConsoleInput.java.md](src/main/java/com/neeraj/taskmanager/util/ConsoleInput.java.md) | Safe `nextLine()` input parsing |
| 7.1 | [EmployeeService.java](src/main/java/com/neeraj/taskmanager/service/EmployeeService.java) | [EmployeeService.java.md](src/main/java/com/neeraj/taskmanager/service/EmployeeService.java.md) | Employee validation and rules (zero JDBC imports) |
| 7.2 | [TaskService.java](src/main/java/com/neeraj/taskmanager/service/TaskService.java) | [TaskService.java.md](src/main/java/com/neeraj/taskmanager/service/TaskService.java.md) | Task validation and rules (zero JDBC imports) |
| 8.1 | [EmployeeRepository.java](src/main/java/com/neeraj/taskmanager/repository/EmployeeRepository.java) | [EmployeeRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/EmployeeRepository.java.md) | Employee storage interface (including transaction method) |
| 8.2 | [TaskRepository.java](src/main/java/com/neeraj/taskmanager/repository/TaskRepository.java) | [TaskRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/TaskRepository.java.md) | Task storage interface |
| 9.1 | [JdbcEmployeeRepository.java](src/main/java/com/neeraj/taskmanager/repository/JdbcEmployeeRepository.java) | [JdbcEmployeeRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/JdbcEmployeeRepository.java.md) | JDBC CRUD, SQL `LIKE` search, and reassign+delete transaction |
| 9.2 | [JdbcTaskRepository.java](src/main/java/com/neeraj/taskmanager/repository/JdbcTaskRepository.java) | [JdbcTaskRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/JdbcTaskRepository.java.md) | JDBC `INNER JOIN`, dynamic filter, and dashboard aggregates |
| 10A | [ValidationException.java](src/main/java/com/neeraj/taskmanager/exception/ValidationException.java) | [ValidationException.java.md](src/main/java/com/neeraj/taskmanager/exception/ValidationException.java.md) | Input and business rule error |
| 10B | [NotFoundException.java](src/main/java/com/neeraj/taskmanager/exception/NotFoundException.java) | [NotFoundException.java.md](src/main/java/com/neeraj/taskmanager/exception/NotFoundException.java.md) | Missing employee or task ID |
| 10C | [DatabaseException.java](src/main/java/com/neeraj/taskmanager/exception/DatabaseException.java) | [DatabaseException.java.md](src/main/java/com/neeraj/taskmanager/exception/DatabaseException.java.md) | Unchecked wrapper carrying a troubleshooting tip |
| 11A | [Priority.java](src/main/java/com/neeraj/taskmanager/model/Priority.java) | [Priority.java.md](src/main/java/com/neeraj/taskmanager/model/Priority.java.md) | Fixed priority enum |
| 11B | [TaskStatus.java](src/main/java/com/neeraj/taskmanager/model/TaskStatus.java) | [TaskStatus.java.md](src/main/java/com/neeraj/taskmanager/model/TaskStatus.java.md) | Fixed task status enum |
| 11C | [Employee.java](src/main/java/com/neeraj/taskmanager/model/Employee.java) | [Employee.java.md](src/main/java/com/neeraj/taskmanager/model/Employee.java.md) | Row model for `employees` |
| 11D | [TaskItem.java](src/main/java/com/neeraj/taskmanager/model/TaskItem.java) | [TaskItem.java.md](src/main/java/com/neeraj/taskmanager/model/TaskItem.java.md) | Row model for `tasks` plus joined `employeeName` |
| 11E | [DashboardSummary.java](src/main/java/com/neeraj/taskmanager/model/DashboardSummary.java) | [DashboardSummary.java.md](src/main/java/com/neeraj/taskmanager/model/DashboardSummary.java.md) | Immutable DTO holding dashboard SQL counts |
| T1 | [TestDatabaseSupport.java](src/test/java/com/neeraj/taskmanager/TestDatabaseSupport.java) | [TestDatabaseSupport.java.md](src/test/java/com/neeraj/taskmanager/TestDatabaseSupport.java.md) | Creates isolated H2 MySQL-mode DBs and loads `schema.sql` |
| T2 | [EmployeeServiceTest.java](src/test/java/com/neeraj/taskmanager/EmployeeServiceTest.java) | [EmployeeServiceTest.java.md](src/test/java/com/neeraj/taskmanager/EmployeeServiceTest.java.md) | 9 tests including COMMIT and ROLLBACK |
| T3 | [TaskServiceTest.java](src/test/java/com/neeraj/taskmanager/TaskServiceTest.java) | [TaskServiceTest.java.md](src/test/java/com/neeraj/taskmanager/TaskServiceTest.java.md) | 9 tests covering JOIN, filters, dashboard, and `seed.sql` |
| T4 | [DatabaseErrorTranslatorTest.java](src/test/java/com/neeraj/taskmanager/DatabaseErrorTranslatorTest.java) | [DatabaseErrorTranslatorTest.java.md](src/test/java/com/neeraj/taskmanager/DatabaseErrorTranslatorTest.java.md) | 3 tests for error message translation |
