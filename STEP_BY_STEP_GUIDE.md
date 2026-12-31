<!-- Author: Neeraj Singh -->
# Step-by-Step Guide (Clone to Local Run)

If you just cloned this repo and want to run it locally without guesswork, follow these steps in order. Works with either a local MySQL 8 server or Docker Desktop.

---

## 1. Check Prerequisites

Run these in your terminal or PowerShell:

```powershell
java -version
mvn -version
git --version
```

- **Java:** JDK 17 or 21+ (`pom.xml` targets `21`; change it to `17` if needed).
- **Maven:** Apache Maven 3.8+.
- **Database (pick one):**
  - Local **MySQL 8** server, or
  - **Docker Desktop** running (no local MySQL install required).

---

## 2. Clone the Repository

```powershell
git clone https://github.com/Neeraj-singh21/employee-task-management-jdbc.git
cd employee-task-management-jdbc
```

Verify you see `pom.xml`, `database.properties.example`, `sql/schema.sql`, `sql/seed.sql`, `docker-compose.yml`, `run.bat`, and `run.sh`.

---

## 3. Create `database.properties`

The real `database.properties` file is in `.gitignore` so credentials never get pushed to GitHub. Copy the example file first:

**Windows CMD:**
```cmd
copy database.properties.example database.properties
```

**Windows PowerShell:**
```powershell
Copy-Item database.properties.example database.properties
```

**Linux / macOS / Git Bash:**
```bash
cp database.properties.example database.properties
```

---

## 4. Set Up MySQL (Choose Option A or B)

### Option A: Local MySQL 8

1. Start your local MySQL 8 server (Services, MySQL Workbench, or XAMPP).
2. Create the database (and optionally a dedicated user) in MySQL Workbench or the MySQL CLI:
   ```sql
   CREATE DATABASE task_manager_db;
   CREATE USER 'task_user'@'localhost' IDENTIFIED BY 'task_password_123';
   GRANT ALL PRIVILEGES ON task_manager_db.* TO 'task_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
   *(If you prefer using `root`, just run `CREATE DATABASE task_manager_db;`.)*
3. Load `sql/schema.sql` first, then `sql/seed.sql`:
   - **From CMD / Bash:**
     ```bash
     mysql -u task_user -p task_manager_db < sql/schema.sql
     mysql -u task_user -p task_manager_db < sql/seed.sql
     ```
   - **From Windows PowerShell** (`<` redirection is not supported in PowerShell 5.1):
     ```cmd
     cmd /c "mysql -u task_user -p task_manager_db < sql\schema.sql"
     cmd /c "mysql -u task_user -p task_manager_db < sql\seed.sql"
     ```
   - **From MySQL Workbench:** select `task_manager_db`, open `sql/schema.sql` and run it, then open `sql/seed.sql` and run it.
4. Edit `database.properties` with your actual host, port (default `3306`), username, and password:
   ```properties
   db.url=jdbc:mysql://localhost:3306/task_manager_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   db.username=root
   db.password=YOUR_LOCAL_PASSWORD
   ```

### Option B: Docker Compose

1. Start Docker Desktop, then run:
   ```bash
   docker compose up -d
   ```
2. Wait 10–20 seconds and verify the container is healthy:
   ```bash
   docker compose ps
   ```
   *(Docker runs `sql/schema.sql` and `sql/seed.sql` automatically on first startup.)*
3. Put these matching values in `database.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/task_manager_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   db.username=task_user
   db.password=task_password_123
   ```

---

## 5. Run the Automated Tests (Optional)

Tests use an H2 in-memory database in MySQL mode, so they run without starting MySQL:

```bash
mvn test
```

Expected result:
```text
Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 6. Build and Launch the App

**Windows:**
```powershell
.\run.bat
```

**Linux / macOS / Git Bash:**
```bash
chmod +x run.sh
./run.sh
```

Or run the commands manually:
```bash
mvn clean package -DskipTests
java -jar target/employee-task-management-jdbc-2.0.0.jar
```

When everything is wired correctly, you will see `Connected to: jdbc:mysql://...` followed by the 12-option menu.

---

## 7. Quick Smoke-Check Flow

1. Choose **Option 12 (Dashboard)** — expect `Total Employees: 3`, `Total Tasks: 5`, `Overdue Tasks: 1`.
2. Choose **Option 7 (View all tasks)** — confirm owner names appear via SQL `INNER JOIN` and one task shows `[OVERDUE]`.
3. Try adding an employee with `aarav.sharma@company.com` (**Option 1**) — blocked by the unique email rule.
4. Try adding a task with a past due date or invalid employee ID (**Option 6**) — blocked with a clear message.
5. Try deleting an employee who still owns tasks (**Option 5**) — direct delete is blocked and the app offers a single-transaction reassign-and-delete option.
6. Choose **Option 0** to exit cleanly.

---

## 8. Common Issues

| Error | What to check first |
|---|---|
| `database.properties not found` | Copy `database.properties.example` to `database.properties`. |
| `could not connect to the database server` | Verify MySQL is running (`docker compose ps` or local service) and port `3306` matches your URL. |
| `invalid database username or password` | Recheck `db.username` and `db.password` in `database.properties`. |
| `database not found` | Create `task_manager_db` and double-check the name in `db.url`. |
| `required table is missing` | Run `sql/schema.sql`. On Docker: `docker compose down -v` then `docker compose up -d`. |
| `mvn` is not recognized | Install Maven, add its `bin` folder to `PATH`, and open a new terminal. |

See [MASTERCLASS.md](MASTERCLASS.md) Chapter 9 for a deeper troubleshooting breakdown.
