<!-- Author: Neeraj Singh -->
# Employee Task Management System — Project 2 (Plain JDBC + MySQL 8)

**Author:** Neeraj Singh  
**Series:** Java Beginner Series (Project 2 of 3)  
**Tech Stack:** Java 21 (JDK 17+ compatible) • Maven • MySQL 8 • Plain JDBC • JUnit 5 • H2 (tests) • Docker Compose

Project 1 me yahi console app text file (`FileStorage`) aur in-memory lists par chalta tha. Project 2 me humne **file storage hata kar asli MySQL 8 database** joda hai — **bina Spring, Hibernate, ya JPA ke**, taaki beginner ko JDBC aur SQL ki asli buniyad crystal clear ho jaye!

> **Beginner Quick Guide:** GitHub se clone karke zero se chalane ke liye [STEP_BY_STEP_GUIDE.md](STEP_BY_STEP_GUIDE.md) padho!  
> **0 se End Flow + Har File Ke Niche Uski `.md` Guide:** [PROJECT_FLOW_0_TO_END.md](PROJECT_FLOW_0_TO_END.md) kholo (aur kisi bhi folder me har file ke just niche `<file>.md` rakhi hai!).  
> **Master Class zaroor padho:** Har class, har SQL query, JDBC diagram, transactions, troubleshooting, exercises aur interview Q&A ke liye [MASTERCLASS.md](MASTERCLASS.md) kholo.

---

## Features (Wahi 12 Console Menu Options)

1. Employee Add karo (auto-generated ID wapas aati hai)
2. Saare Employees dekho
3. Employee Search karo (SQL `WHERE` + `LIKE`)
4. Employee Update karo
5. Employee Delete karo (tasks hon to direct delete block + **Transaction** se tasks transfer karke delete karne ka option!)
6. Task Add karo (non-existent employee aur past due date blocked)
7. Saare Tasks dekho (employee ka naam SQL `INNER JOIN` se)
8. Task Search / Filter karo (keyword, status, priority, employeeId — SQL me)
9. Task Status Update karo (`TODO`, `IN_PROGRESS`, `DONE`)
10. Task Update karo
11. Task Delete karo
12. Dashboard dekho (SQL `COUNT`, `GROUP BY`, `LEFT JOIN`, aur overdue count)

---

## Folder Structure

```text
e:\java projects
├── pom.xml                                  # Maven config (MySQL driver, JUnit 5, H2, Shade JAR)
├── docker-compose.yml                       # Ek command me MySQL 8 + auto schema/seed load
├── database.properties.example              # Safe config template (Git ke liye)
├── database.properties                      # Local dev DB config (.gitignore me hai)
├── run.bat                                  # Windows build + run script
├── run.sh                                   # Linux/macOS/Git Bash build + run script
├── MASTERCLASS.md                           # 12-chapter complete Hinglish master class
├── README.md                                # Setup & project guide
├── sql/
│   ├── schema.sql                           # employees & tasks tables, PK, FK, UNIQUE, CHECK, indexes
│   └── seed.sql                             # 3 employees + 5 tasks (1 overdue task shamil)
└── src/
    ├── main/java/com/neeraj/taskmanager/
    │   ├── Main.java                        # App entry point, manual wiring, 12-option menu
    │   ├── config/
    │   │   ├── DatabaseConfig.java          # database.properties reader
    │   │   ├── DatabaseConnection.java      # JDBC Connection open / validate / safe close
    │   │   └── DatabaseErrorTranslator.java # SQLException -> beginner-friendly Hinglish tips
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
    │   │   ├── EmployeeRepository.java      # Wahi purana interface (+ transaction method)
    │   │   ├── TaskRepository.java          # Wahi purana interface
    │   │   ├── JdbcEmployeeRepository.java  # Plain JDBC + PreparedStatement + Transaction
    │   │   └── JdbcTaskRepository.java      # Plain JDBC + JOIN + Filter + COUNT/GROUP BY
    │   ├── service/
    │   │   ├── EmployeeService.java         # Business rules (zero JDBC imports!)
    │   │   └── TaskService.java             # Business rules (zero JDBC imports!)
    │   └── util/
    │       └── ConsoleInput.java            # Safe Scanner wrapper
    └── test/java/com/neeraj/taskmanager/
        ├── TestDatabaseSupport.java         # Fresh H2 (MySQL mode) + schema.sql loader
        ├── EmployeeServiceTest.java         # 9 JUnit 5 tests (COMMIT & ROLLBACK shamil)
        ├── TaskServiceTest.java             # 9 JUnit 5 tests (JOIN, filter, dashboard, seed.sql)
        └── DatabaseErrorTranslatorTest.java # 3 JUnit 5 error-translation tests
```

---

## Chalane Ke Steps (Option A: Docker Compose — Sabse Aasan!)

1. **Docker se MySQL 8 start karo:**
   ```bash
   docker compose up -d
   ```
   Pehli baar start hone par Docker apne aap `sql/schema.sql` aur `sql/seed.sql` chala deta hai! Status check karne ke liye:
   ```bash
   docker compose ps
   ```
2. **Config file check karo:**  
   `database.properties` pehle se `docker-compose.yml` ke values se match karti hai (`task_user` / `task_password_123`). Agar nahi hai to copy karo:
   - Windows CMD: `copy database.properties.example database.properties`
   - Linux/Mac/Git Bash: `cp database.properties.example database.properties`
3. **Program chalao:**
   - Windows: `run.bat`
   - Linux/Mac/Git Bash: `chmod +x run.sh && ./run.sh`

MySQL container band karne ke liye (data safe rahega):
```bash
docker compose down
```
Fresh reset karna ho (tables + seed dobara load karne ke liye):
```bash
docker compose down -v
docker compose up -d
```

---

## Bina Docker Ke Local MySQL 8 Use Karna Ho To

1. Local MySQL 8 install aur start karo.
2. MySQL terminal / Workbench me database aur user banao:
   ```sql
   CREATE DATABASE task_manager_db;
   CREATE USER 'task_user'@'localhost' IDENTIFIED BY 'task_password_123';
   GRANT ALL PRIVILEGES ON task_manager_db.* TO 'task_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. Schema aur seed data chalao:
   ```bash
   mysql -u task_user -p task_manager_db < sql/schema.sql
   mysql -u task_user -p task_manager_db < sql/seed.sql
   ```
4. `database.properties` me apna exact username/password daalo (agar alag rakha ho).
5. `run.bat` (Windows) ya `./run.sh` (Linux/Mac) chalao!

---

## Tests Chalana (MySQL Ke Bina Bhi Chalega!)

Saare JUnit 5 tests **H2 in-memory database (MySQL mode)** par chalte hain aur asli `sql/schema.sql` aur `sql/seed.sql` ko verify karte hain:
```bash
mvn test
```

---

## Project 3 Me Aage Kya Aayega?

Project 3 me hum isi **Employee Task Management System** ko real production backend me badlenge: **Spring Boot REST API**, proper layered architecture, Spring Data JPA / ORM, automated testing, Docker packaging, aur deployment.
