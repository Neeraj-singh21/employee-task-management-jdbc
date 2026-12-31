<!-- Author: Neeraj Singh -->
# Project Flow — 0 se End Tak

Repo me har file ke just niche uski ek chhoti `.md` note rakhi hai (jaise `Main.java` ke niche `Main.java.md`), taaki code padhte waqt alag tab na kholna pade.

Agar poora flow ek jagah order me dekhna hai — shuru se end tak — to neeche wala diagram aur table follow karo.

---

## Visual Flow Diagram (0 → End)

```mermaid
flowchart TD
    S0["0. pom.xml (Build & Drivers)"] --> S1["1. docker-compose.yml / Local MySQL"]
    S1 --> S2["2. sql/schema.sql (Tables) -> sql/seed.sql (Demo Data)"]
    S2 --> S3["3. database.properties (from .example)"]
    S3 --> S4["4. run.bat / run.sh -> Main.java"]
    S4 --> S5["5. DatabaseConfig -> DatabaseConnection"]
    S5 --> S6["6. ConsoleInput (User Input)"]
    S6 --> S7["7. EmployeeService / TaskService (Business Rules)"]
    S7 --> S8["8. EmployeeRepository / TaskRepository (Interfaces)"]
    S8 --> S9["9. JdbcEmployeeRepository / JdbcTaskRepository (SQL)"]
    S9 --> S10["10. MySQL 8 DB (ResultSet / Error -> DatabaseErrorTranslator)"]
    S10 --> S11["11. Model Objects (Employee / TaskItem / DashboardSummary)"]
    S11 --> S4
```

---

## Step-by-Step File Map (Exact Execution Order)

| Step | File | Just Niche Uski Guide | Zaroorat (1 Line Me) |
|---|---|---|---|
| **0** | [pom.xml](pom.xml) | [pom.xml.md](pom.xml.md) | Maven dependencies (MySQL driver, JUnit 5, H2) aur executable JAR build |
| **1** | [docker-compose.yml](docker-compose.yml) | [docker-compose.yml.md](docker-compose.yml.md) | Ek command me MySQL 8 container start karne ke liye |
| **1.1** | [sql/schema.sql](sql/schema.sql) | [sql/schema.sql.md](sql/schema.sql.md) | `employees` & `tasks` tables, PK, FK, UNIQUE, CHECK, indexes |
| **1.2** | [sql/seed.sql](sql/seed.sql) | [sql/seed.sql.md](sql/seed.sql.md) | 3 demo employees + 5 tasks (1 overdue) |
| **2** | [database.properties.example](database.properties.example) | [database.properties.example.md](database.properties.example.md) | Safe DB config template (real password GitHub par nahi jaata) |
| **3A** | [run.bat](run.bat) | [run.bat.md](run.bat.md) | Windows one-command build & run script |
| **3B** | [run.sh](run.sh) | [run.sh.md](run.sh.md) | Linux/macOS/Git Bash one-command build & run script |
| **4** | [Main.java](src/main/java/com/neeraj/taskmanager/Main.java) | [Main.java.md](src/main/java/com/neeraj/taskmanager/Main.java.md) | App entry point, layer wiring, aur 12-option console menu |
| **5.1** | [DatabaseConfig.java](src/main/java/com/neeraj/taskmanager/config/DatabaseConfig.java) | [DatabaseConfig.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseConfig.java.md) | `database.properties` padhkar URL/user/pass load karta hai |
| **5.2** | [DatabaseConnection.java](src/main/java/com/neeraj/taskmanager/config/DatabaseConnection.java) | [DatabaseConnection.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseConnection.java.md) | Driver check aur JDBC `Connection` kholna/band karna |
| **5.3** | [DatabaseErrorTranslator.java](src/main/java/com/neeraj/taskmanager/config/DatabaseErrorTranslator.java) | [DatabaseErrorTranslator.java.md](src/main/java/com/neeraj/taskmanager/config/DatabaseErrorTranslator.java.md) | Technical `SQLException` ko simple Hinglish tip me badalta hai |
| **6** | [ConsoleInput.java](src/main/java/com/neeraj/taskmanager/util/ConsoleInput.java) | [ConsoleInput.java.md](src/main/java/com/neeraj/taskmanager/util/ConsoleInput.java.md) | Safe terminal input (galat type karne par crash nahi hota) |
| **7.1** | [EmployeeService.java](src/main/java/com/neeraj/taskmanager/service/EmployeeService.java) | [EmployeeService.java.md](src/main/java/com/neeraj/taskmanager/service/EmployeeService.java.md) | Employee business rules (zero JDBC imports!) |
| **7.2** | [TaskService.java](src/main/java/com/neeraj/taskmanager/service/TaskService.java) | [TaskService.java.md](src/main/java/com/neeraj/taskmanager/service/TaskService.java.md) | Task business rules (zero JDBC imports!) |
| **8.1** | [EmployeeRepository.java](src/main/java/com/neeraj/taskmanager/repository/EmployeeRepository.java) | [EmployeeRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/EmployeeRepository.java.md) | Interface contract (loose coupling ka sabse bada lesson) |
| **8.2** | [TaskRepository.java](src/main/java/com/neeraj/taskmanager/repository/TaskRepository.java) | [TaskRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/TaskRepository.java.md) | Task interface contract |
| **9.1** | [JdbcEmployeeRepository.java](src/main/java/com/neeraj/taskmanager/repository/JdbcEmployeeRepository.java) | [JdbcEmployeeRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/JdbcEmployeeRepository.java.md) | Plain JDBC CRUD, `LIKE` search, aur real Transaction |
| **9.2** | [JdbcTaskRepository.java](src/main/java/com/neeraj/taskmanager/repository/JdbcTaskRepository.java) | [JdbcTaskRepository.java.md](src/main/java/com/neeraj/taskmanager/repository/JdbcTaskRepository.java.md) | Plain JDBC `INNER JOIN`, dynamic filter, `COUNT`/`GROUP BY` |
| **10A** | [ValidationException.java](src/main/java/com/neeraj/taskmanager/exception/ValidationException.java) | [ValidationException.java.md](src/main/java/com/neeraj/taskmanager/exception/ValidationException.java.md) | Business rule / input error signal |
| **10B** | [NotFoundException.java](src/main/java/com/neeraj/taskmanager/exception/NotFoundException.java) | [NotFoundException.java.md](src/main/java/com/neeraj/taskmanager/exception/NotFoundException.java.md) | Missing record signal |
| **10C** | [DatabaseException.java](src/main/java/com/neeraj/taskmanager/exception/DatabaseException.java) | [DatabaseException.java.md](src/main/java/com/neeraj/taskmanager/exception/DatabaseException.java.md) | Hinglish DB error + troubleshooting tip |
| **11A** | [Priority.java](src/main/java/com/neeraj/taskmanager/model/Priority.java) | [Priority.java.md](src/main/java/com/neeraj/taskmanager/model/Priority.java.md) | Fixed priority enum values |
| **11B** | [TaskStatus.java](src/main/java/com/neeraj/taskmanager/model/TaskStatus.java) | [TaskStatus.java.md](src/main/java/com/neeraj/taskmanager/model/TaskStatus.java.md) | Fixed task status enum values |
| **11C** | [Employee.java](src/main/java/com/neeraj/taskmanager/model/Employee.java) | [Employee.java.md](src/main/java/com/neeraj/taskmanager/model/Employee.java.md) | `employees` row ka Java object |
| **11D** | [TaskItem.java](src/main/java/com/neeraj/taskmanager/model/TaskItem.java) | [TaskItem.java.md](src/main/java/com/neeraj/taskmanager/model/TaskItem.java.md) | `tasks` row + JOIN wala `employeeName` |
| **11E** | [DashboardSummary.java](src/main/java/com/neeraj/taskmanager/model/DashboardSummary.java) | [DashboardSummary.java.md](src/main/java/com/neeraj/taskmanager/model/DashboardSummary.java.md) | Dashboard SQL counts ka DTO |
| **T1** | [TestDatabaseSupport.java](src/test/java/com/neeraj/taskmanager/TestDatabaseSupport.java) | [TestDatabaseSupport.java.md](src/test/java/com/neeraj/taskmanager/TestDatabaseSupport.java.md) | Fresh H2 MySQL-mode DB + `schema.sql` runner |
| **T2** | [EmployeeServiceTest.java](src/test/java/com/neeraj/taskmanager/EmployeeServiceTest.java) | [EmployeeServiceTest.java.md](src/test/java/com/neeraj/taskmanager/EmployeeServiceTest.java.md) | 9 Employee + Transaction JUnit 5 tests |
| **T3** | [TaskServiceTest.java](src/test/java/com/neeraj/taskmanager/TaskServiceTest.java) | [TaskServiceTest.java.md](src/test/java/com/neeraj/taskmanager/TaskServiceTest.java.md) | 9 Task + JOIN + Dashboard + `seed.sql` tests |
| **T4** | [DatabaseErrorTranslatorTest.java](src/test/java/com/neeraj/taskmanager/DatabaseErrorTranslatorTest.java) | [DatabaseErrorTranslatorTest.java.md](src/test/java/com/neeraj/taskmanager/DatabaseErrorTranslatorTest.java.md) | 3 error-translation JUnit 5 tests |

> **Setup chahiye?** [STEP_BY_STEP_GUIDE.md](STEP_BY_STEP_GUIDE.md) kholo.  
> **Deep seekhna hai?** [MASTERCLASS.md](MASTERCLASS.md) kholo.
