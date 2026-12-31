<!-- Author: Neeraj Singh -->
# Employee Task Management System — Project 2 Masterclass (Plain JDBC + MySQL 8)

Project 1 me humne console app banaya tha text file ke saath. Ab usi project ko aage badha kar asli MySQL 8 database lagaya hai — bina Spring, bina Hibernate/JPA.

Ye notes aaram se, code side me khol kar padhna. Chapter 1 se 12 tak har concept Hinglish me likha hai, sidhi bhasha me.

---

## Chapter 1: Project 1 se Project 2 tak — Kya Badla aur Kyun Badla?

Project 1 me humara program ek text file (`FileStorage`) aur memory (`InMemory*Repository`) use karta tha. Chhote demo ke liye wo badhiya tha, lekin asli company apps text file par nahi chal sakti!

| Problem (Project 1 - Text File) | Solution (Project 2 - MySQL Database) |
|---|---|
| Poori file har baar read/write karni padti hai | Database sirf zaroori 1 row ya filtered rows laata hai |
| Do log ek saath save karein to data overwrite ho sakta hai | MySQL safe concurrent access aur locks deta hai |
| Search/filter Java loop me karna padta hai | SQL `WHERE`, `LIKE`, aur indexes millisecond me dhoondhte hain |
| Galat `employee_id` ya duplicate email sirf Java rok sakta tha | Database bhi `FOREIGN KEY`, `UNIQUE`, aur `CHECK` se rokta hai |
| Beech me program crash ho to aadha kaam save ho sakta tha | Transactions (`COMMIT` / `ROLLBACK`) poora kaam ya to 100% karte hain ya 0% |

### Sabse Bada Lesson (Yaad Rakhna!)
Project 2 me **humne `EmployeeService` aur `TaskService` ko haath tak nahi lagaya!** Kyun?

Kyunki Project 1 me bhi humne **Interface** banaya tha:
```java
EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);
```
Dekho left side par **interface** hai (`EmployeeRepository`), aur right side par **implementation** (`JdbcEmployeeRepository`). Service layer ko sirf interface ke methods pata hain (`save`, `findById`, `findAll`, ...). Usse bilkul matlab nahi ki peeche data RAM me hai, file me hai, ya MySQL database me.

Isi ko asli duniya me **Loose Coupling** aur **Dependency Inversion** kehte hain. Project 3 (Spring Boot) me yahi kaam framework automatic karega, par foundation yahi hai!

### Ek hi Rule 2 Jagah Kyun Lagaya? (Email Unique + Delete Protection)
- **Service layer** me check: taaki user ko turant pyaara Hinglish message mile bina database tak bekar query bheje.
- **Database layer** me constraint (`UNIQUE`, `FOREIGN KEY`): taaki agar kal ko koi doosra program, API, ya direct SQL script galat data daale, to bhi database khud data ko bachaye!

Isko **Defense in Depth** (double suraksha) kehte hain.

---

## Chapter 2: Database Kya Hai? (Roz Ki Zindagi Ke Example Se)

Socho tum ek office ka **attendance aur task register** sambhalte ho.

- **Database (`task_manager_db`)**: poori **almari** jisme saare registers rakhe hain.
- **Table (`employees`, `tasks`)**: ek alag **register** (jaise Excel ki ek sheet).
- **Column (`id`, `name`, `email`)**: register ke **heading** (har entry me kya likhna hai).
- **Row (Record)**: register ki **ek line** (ek asli employee ya ek asli task).
- **Primary Key (`id`)**: har employee ki unique **Employee Number / Roll Number**. Kabhi duplicate nahi, kabhi khaali (`NULL`) nahi. `AUTO_INCREMENT` ka matlab hai database khud 1, 2, 3... assign karta jayega.
- **Foreign Key (`tasks.employee_id → employees.id`)**: socho task register me tum employee ka poora naam/email/phone baar-baar nahi likhte — sirf uska **Employee ID** likh dete ho. Foreign Key ye **pakka guarantee** deta hai ki jo ID tumne likhi hai, wo asli employee register me maujood hai!

### `employees` Table me Kya Hai?
- `id`: `INT AUTO_INCREMENT PRIMARY KEY` (tez, chhota, unique number)
- `name`: `VARCHAR(100) NOT NULL`
- `email`: `VARCHAR(150) NOT NULL UNIQUE` (duplicate email database khud rokega)
- `department`: `VARCHAR(80) NOT NULL`
- `role`: `VARCHAR(80) NOT NULL`
- `created_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` (kab bana, DB khud bharega)

### `tasks` Table me Kya Hai?
- `id`: `INT AUTO_INCREMENT PRIMARY KEY`
- `title`: `VARCHAR(150) NOT NULL`
- `description`: `VARCHAR(500) NOT NULL`
- `employee_id`: `INT NOT NULL` (`FOREIGN KEY → employees.id ON DELETE RESTRICT`)
- `priority`: `VARCHAR(20) NOT NULL` (`CHECK` sirf `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`)
- `status`: `VARCHAR(20) NOT NULL` (`CHECK` sirf `TODO`, `IN_PROGRESS`, `DONE`)
- `due_date`: `DATE NOT NULL` (sirf tareekh, time nahi)
- `created_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP`

---

## Chapter 3: JDBC Kya Hai? (Java aur Database Ki Baat Kaise Hoti Hai?)

**JDBC = Java Database Connectivity.**  
Java ek language hai aur MySQL ek alag software hai. Dono alag bhasha bolte hain. Unke beech **translator** ka kaam karta hai **JDBC Driver** (`mysql-connector-j`).

```mermaid
flowchart LR
    A["Java App (Main / Service / Repo)"] --> B["JDBC API (java.sql.*)"]
    B --> C["MySQL JDBC Driver (mysql-connector-j)"]
    C --> D["MySQL 8 Database Server (port 3306)"]
    D --> C
    C --> B
    B --> A
```

JDBC ke **4 main hero**:
1. **Driver (`com.mysql.cj.jdbc.Driver`)**: Java ke commands ko MySQL ke protocol me translate karta hai.
2. **Connection (`DriverManager.getConnection(...)`)**: Java aur MySQL ke beech **phone call**. Baat khatam hote hi phone kaatna (`close()`) zaroori hai — hum `try-with-resources` se apne aap kaat dete hain!
3. **PreparedStatement**: MySQL ko bhejne wala **safe SQL form** jisme `?` placeholders hote hain.
4. **ResultSet**: MySQL se wapas aayi hui **rows ki table**. `while (resultSet.next())` se hum ek-ek row padhte hain aur Java object (`Employee` / `TaskItem`) banate hain.

> **Yaad rakhne ki trick:**
> - `SELECT` query → `executeQuery()` → wapas `ResultSet` milta hai.
> - `INSERT` / `UPDATE` / `DELETE` query → `executeUpdate()` → wapas `int` (kitni rows badli) milta hai.

---

## Chapter 4: Ek Request Ka Poora Safar (Menu → DB → Wapas)

Maan lo user ne Option **6 (Task Add karo)** dabaya aur details bhar di:

```text
[1] Main.java (handleAddTask)
      User se Title, Description, Employee ID, Priority, Due Date leta hai.
      |
      v
[2] TaskService.java (addTask)
      Business rules check karta hai:
      - Title / Description khaali to nahi?
      - Due date aaj se peeche ki to nahi?
      - employeeRepository.existsById(employeeId) -> asli employee hai?
      - Default status = TODO set karta hai.
      |
      v
[3] TaskRepository (Interface) ---> JdbcTaskRepository.java (save)
      DatabaseConnection se Connection kholta hai (try-with-resources).
      PreparedStatement me values bharta hai (1..6).
      statement.executeUpdate() chalata hai.
      |
      v
[4] MySQL 8 Server
      Foreign key, NOT NULL, CHECK verify karta hai.
      Row disk par save karta hai aur naya auto-increment ID (jaise 6) banata hai.
      |
      v
[5] JdbcTaskRepository.java
      statement.getGeneratedKeys() se ID 6 nikalta hai.
      findById(6) se INNER JOIN karke task + employeeName wapas laata hai.
      try-with-resources sab close kar deta hai.
      |
      v
[6] Main.java
      User ko print karta hai:
      "[SUCCESS] Task save ho gaya! Database ne ID di hai: 6"
```

Dekha? Har layer ka ek saaf kaam hai. Koi khichdi nahi!

---

## Chapter 5: Har Class Ka Explanation

| Class | Kyun hai? | Iska kaam kya hai? | Ye na ho to kya tootega? |
|---|---|---|---|
| `DatabaseConfig` | Passwords code se bahar rakhne ke liye | `database.properties` padhkar URL/user/pass deta hai | Password hardcode karna padega (badi security galti) |
| `DatabaseConnection` | Connection ek hi jagah manage karne ke liye | Driver check, `openConnection()`, `testConnection()`, `closeQuietly()` | Har repo me `DriverManager` code repeat hoga |
| `DatabaseErrorTranslator` | Friendly error handling | `SQLException` ko simple Hinglish + tip me badalta hai | Beginner ko darawne stack trace aur code numbers dikhenge |
| `ValidationException` | Business rule error batane ke liye | Galat input/rule par throw hoti hai | Input aur DB errors alag nahi pehchane jayenge |
| `NotFoundException` | Missing record batane ke liye | ID DB me na mile to throw hoti hai | NullPointerException ya confusing messages aayenge |
| `DatabaseException` | App-level DB error wrapper | Hinglish message + `troubleshootingTip` rakhti hai | Main menu saaf database errors nahi dikha payega |
| `Priority` / `TaskStatus` | Fixed valid values ke liye | Enum values (`LOW..CRITICAL`, `TODO..DONE`) | String typos (`"HGH"`, `"DON"`) se bug aa jayega |
| `Employee` / `TaskItem` | Table row ko Java object banane ke liye | Plain model classes (`TaskItem` me JOIN wala `employeeName` bhi hai) | Raw `ResultSet` har jagah ghumana padega |
| `DashboardSummary` | Dashboard data pack karne ke liye | SQL `COUNT`/`GROUP BY` numbers ek object me rakhta hai | Alag-alag 6 return values pass karni padengi |
| `EmployeeRepository` / `TaskRepository` | Loose coupling ke liye | Sirf interface (contract), bina implementation details ke | Service layer JDBC se chipak jayegi |
| `JdbcEmployeeRepository` | Employees ke liye JDBC SQL | CRUD, `LIKE` search, aur `deleteAndReassignTasks()` Transaction | Database me employees save/load nahi honge |
| `JdbcTaskRepository` | Tasks ke liye JDBC SQL | CRUD, `INNER JOIN`, dynamic safe filter, Dashboard `COUNT`/`GROUP BY` | Database me tasks save/load nahi honge |
| `EmployeeService` / `TaskService` | Business rules ka ghar | Validation, unique email, no past due date, delete protection | Rules UI aur SQL me bikhar jayenge |
| `ConsoleInput` | Safe terminal input | `nextLine()` se parse karke crash hone se bachata hai | Ek galat letter type karne par app crash ho jayegi |
| `Main` | Entry point aur wiring | Layers ko jodta hai aur 12-option menu chalata hai | App start karne ka koi rasta nahi rahega |

---

## Chapter 6: Har SQL Query Ka Explanation (Line by Line)

### 1. Employee Insert (`JdbcEmployeeRepository.save`)
```sql
INSERT INTO employees (name, email, department, role) VALUES (?, ?, ?, ?)
```
- `id` aur `created_at` nahi bhejte kyunki MySQL `AUTO_INCREMENT` aur `DEFAULT CURRENT_TIMESTAMP` se khud bhar deta hai.
- `Statement.RETURN_GENERATED_KEYS` dene par `getGeneratedKeys()` se nayi ID milti hai.

### 2. Case-Insensitive Email Lookup
```sql
SELECT id, name, email, department, role, created_at
FROM employees
WHERE LOWER(email) = LOWER(?)
```
- `LOWER()` dono taraf lagane se `Aarav@Company.com` aur `aarav@company.com` same maane jaate hain.

### 3. Employee Search (`LIKE`)
```sql
SELECT id, name, email, department, role, created_at
FROM employees
WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(department) LIKE ? OR LOWER(role) LIKE ?
ORDER BY id ASC
```
- Java me `pattern = "%" + keyword.toLowerCase() + "%"` banate hain.
- `%` ka matlab: "is word ke aage ya peeche kuch bhi ho sakta hai."

### 4. Tasks With Employee Name (`INNER JOIN`)
```sql
SELECT t.id, t.title, t.description, t.employee_id, e.name AS employee_name,
       t.priority, t.status, t.due_date, t.created_at
FROM tasks t
INNER JOIN employees e ON t.employee_id = e.id
ORDER BY t.due_date ASC, t.id ASC
```
- `t` aur `e` table ke chhote nickname (alias) hain.
- `ON t.employee_id = e.id` batata hai ki task ko uske sahi employee se kaise jodna hai.
- `e.name AS employee_name` se hume bina extra query ke owner ka naam mil jata hai!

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
- `WHERE 1 = 1` ek popular trick hai: iske baad har optional filter `AND ...` se aaram se jud jata hai!
- Zaroori rule: user ki text value kabhi SQL string me nahi jodi jaati — sirf `?` placeholder jodte hain aur value `setObject(...)` se bhejte hain.

### 6. Dashboard Overdue Count
```sql
SELECT COUNT(*) AS total
FROM tasks
WHERE status <> 'DONE' AND due_date < CURRENT_DATE
```
- `<>` ka matlab "not equal to". Jo task `DONE` nahi hai aur uski `due_date` aaj se pehle ki hai, wahi overdue hai!

### 7. Dashboard `GROUP BY` (Status aur Priority)
```sql
SELECT status, COUNT(*) AS total FROM tasks GROUP BY status
```
- `GROUP BY status` saare `TODO` ko ek group, `IN_PROGRESS` ko doosra, `DONE` ko teesra group banata hai, aur `COUNT(*)` har group ke rows ginta hai.

### 8. Dashboard Tasks Per Employee (`LEFT JOIN`)
```sql
SELECT e.name AS employee_name, COUNT(t.id) AS total
FROM employees e
LEFT JOIN tasks t ON e.id = t.employee_id
GROUP BY e.id, e.name
ORDER BY total DESC, e.name ASC
```
- Yahan `INNER JOIN` nahi, `LEFT JOIN` use kiya hai — kyun? Taaki agar kisi naye employee ke paas **0 tasks** hon, to bhi dashboard me `0 task(s)` dikhe aur wo list se gayab na ho!
- Aur `COUNT(t.id)` likha hai (`COUNT(*)` nahi), kyunki `LEFT JOIN` me 0 task wale employee ke liye `t.id` `NULL` hota hai aur `COUNT(t.id)` sahi `0` deta hai!

---

## Chapter 7: `PreparedStatement` aur SQL Injection

### SQL Injection Kya Hai? (Galat Tarika — KABHI Mat Likhna!)
Maan lo kisi ne string jodkar aisi query banayi:
```java
// KHATARNAK CODE! Aisa kabhi mat likhna!
String sql = "SELECT * FROM employees WHERE email = '" + userInput + "'";
```
Agar koi hacker `userInput` me ye daal de:
```text
' OR '1'='1
```
To asli SQL ban jayega:
```sql
SELECT * FROM employees WHERE email = '' OR '1'='1'
```
Kyunki `'1'='1'` hamesha TRUE hota hai, hacker bina sahi email jaane saara data nikal lega! Isse bhi bura: wo `DROP TABLE` jaise commands bhej sakta hai.

### `PreparedStatement` Isse Kaise Rokta Hai? (Sahi Tarika)
```java
String sql = "SELECT * FROM employees WHERE email = ?";
PreparedStatement statement = connection.prepareStatement(sql);
statement.setString(1, userInput);
```
Database ko query **pehle** mil jaati hai (template ke roop me) aur `userInput` **baad me** sirf ek plain text **data** ki tarah jaata hai. Ab agar hacker `' OR '1'='1` bhi daale, to database sirf us email ko dhoondhega jiska asli naam literal string `' OR '1'='1` ho — jo kabhi match nahi karega!

**Golden Rule:** SQL me user input ke liye hamesha `?` lagao. String `+` se kabhi value mat jodo!

---

## Chapter 8: Transaction, `COMMIT`, aur `ROLLBACK`

### Bank Wala Example
Maan lo Rahul ke account se Priya ke account me ₹1,000 bhejne hain:
1. Query A: Rahul ke balance se ₹1,000 minus karo.
2. Query B: Priya ke balance me ₹1,000 plus karo.

Socho Query A chal gayi aur bijli chali gayi — Query B nahi chali! Rahul ke paise kat gaye aur Priya ko mile nahi. Ye disaster hai!

**Transaction** dono queries ko ek **ek-package (atomic unit)** bana deta hai:
- Dono safal → **`COMMIT`** (dono permanent save!)
- Ek bhi fail → **`ROLLBACK`** (dono undo, pehle jaisa safe!)

### Humare Project Me Transaction (`JdbcEmployeeRepository.deleteAndReassignTasks`)
Jab hum kisi employee ko delete karte hain jiske naam par tasks hain:
1. `connection.setAutoCommit(false);` — automatic save band karo.
2. Target employee exist karta hai ya nahi, check karo.
3. **Query A:** `UPDATE tasks SET employee_id = ? WHERE employee_id = ?`
4. **Query B:** `DELETE FROM employees WHERE id = ?`
5. Dono safal → `connection.commit();`
6. Koi error aaya → `connection.rollback();` (na task transfer honge, na employee delete hoga!)
7. `finally` block → `connection.setAutoCommit(true);` aur connection close.

Isko tum khud **Option 5** me chala kar dekh sakte ho, aur **`EmployeeServiceTest`** ke test #8 (COMMIT) aur #9 (ROLLBACK) me verify hua hai!

---

## Chapter 9: Aam Galtiyan aur Unka Ilaaj

| Error / Symptom | Iska Matlab | Pehle Kya Check Karo |
|---|---|---|
| `Communications link failure` / `Connection refused` | MySQL server band hai ya port galat hai | `docker compose ps` chalao (ya local MySQL service check karo) aur `database.properties` me `3306` dekho |
| `Access denied for user` (Code `1045`) | Username ya password galat hai | `database.properties` ke `db.username` / `db.password` ko `docker-compose.yml` se exact match karo |
| `Unknown database 'task_manager_db'` (Code `1049`) | Database abhi bana nahi hai | `CREATE DATABASE task_manager_db;` chalao ya Docker setup dobara check karo |
| `Table 'task_manager_db.employees' doesn't exist` (Code `1146`) | Schema script nahi chali hai | `sql/schema.sql` run karo. Docker me: `docker compose down -v` phir `docker compose up -d` |
| `Foreign key constraint fails` (Code `1451` / `1452`) | Task hote hue employee delete kar rahe ho, ya nakli `employee_id` diya hai | Pehle tasks kisi doosre employee ko transfer karo, ya sahi Employee ID check karo |
| `Duplicate entry ... for key 'email'` (Code `1062`) | Same email doosre employee ka pehle se hai | Koi naya unique email use karo |
| `No suitable driver` / `ClassNotFoundException` | `mysql-connector-j` jar classpath me nahi hai | `pom.xml` check karo aur `mvn clean package` karke `java -jar ...` se chalao |
| `Config file 'database.properties' nahi mili` | Root folder me config file missing hai | `database.properties.example` ko copy karke `database.properties` banao |

---

## Chapter 10: Khud Try Karo (10 Exercises — Aasan se Mushkil)

1. **Easy:** `seed.sql` me apna naam as a 4th employee add karo aur 1 task khud ko assign karke Dashboard dekho.
2. **Easy:** Ek naya employee add karo jiska email pehle se hai — dekho Service error deta hai. Phir direct MySQL terminal se wahi duplicate INSERT try karo — dekho database bhi rokta hai!
3. **Easy:** `schema.sql` ke `employees` table me ek optional column `phone VARCHAR(20)` add karne ka plan banao. Socho kin-kin files me change aayega?
4. **Medium:** `TaskService` me ek rule add karo: `CRITICAL` priority task ki due date 7 din ke andar honi chahiye. Uske liye JUnit 5 test likho!
5. **Medium:** `JdbcTaskRepository` me ek naya method `findOverdueTasks()` likho jo sirf overdue tasks SQL se laaye (`WHERE status <> 'DONE' AND due_date < CURRENT_DATE`).
6. **Medium:** `ConsoleInput` ki tarah `Employee` list ko ek clean ASCII table format me print karke dikhao.
7. **Hard:** Ek `task_history` table banao jo store kare ki kis task ka status kab aur kis status se kis status me badla. `updateStatus()` ko Transaction me badal kar dono update + history insert ek saath karo!
8. **Hard:** `JdbcEmployeeRepository.search()` me pagination (`LIMIT ? OFFSET ?`) add karo taaki agar 10,000 employees hon to ek baar me sirf 10 aayein.
9. **Hard:** `DatabaseConnection` me ek simple timing log add karo jo print kare ki kaun si SQL query kitne millisecond me chali (optional debug flag `db.debug=true` ke saath).
10. **Bonus Challenge:** `InMemoryEmployeeRepository` ko sirf practice ke liye dobara likhkar `Main.java` me 2 lines badal kar dekho — bina Service layer chhue poora app memory par chal jayega!

---

## Chapter 11: Interview ke 10 Sawal (Seedhe Jawab Ke Saath)

1. **JDBC kya hai aur JDBC Driver kya karta hai?**  
   JDBC Java ki standard API hai database se baat karne ke liye. JDBC Driver (jaise `mysql-connector-j`) Java calls ko specific database ke network protocol me translate karta hai.

2. **`Statement` aur `PreparedStatement` me kya farak hai?**  
   `PreparedStatement` pre-compiled hota hai, `?` placeholders use karta hai, aur SQL injection se bachata hai. `Statement` plain string chalata hai aur user input ke saath unsafe hota hai.

3. **SQL Injection kya hai aur kaise rokte hain?**  
   User input ke through SQL query ka matlab badal dena (jaise `' OR '1'='1`). Isse rokne ka sabse pakka tarika `PreparedStatement` aur parameterized queries hain.

4. **`try-with-resources` JDBC me kyun zaroori hai?**  
   `Connection`, `PreparedStatement`, aur `ResultSet` external resources hain. `try-with-resources` guarantee deta hai ki exception aaye tab bhi sab automatic close ho jayein — connection leak nahi hota.

5. **`executeQuery()` vs `executeUpdate()`?**  
   `executeQuery()` `SELECT` ke liye hota hai aur `ResultSet` return karta hai. `executeUpdate()` `INSERT`, `UPDATE`, `DELETE` ke liye hota hai aur affected row count (`int`) return karta hai.

6. **Insert ke baad generated Primary Key kaise nikalte hain?**  
   `connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)` se statement banate hain aur `executeUpdate()` ke baad `statement.getGeneratedKeys()` `ResultSet` padhte hain.

7. **Transaction kya hai aur `autoCommit(false)` kyun karte hain?**  
   Multiple SQL operations ko ek atomic unit me chalana. `setAutoCommit(false)` karne par changes `commit()` call hone tak permanent nahi hote, aur error par `rollback()` se sab undo ho jata hai.

8. **`INNER JOIN` aur `LEFT JOIN` me farak (humare project se)?**  
   Task list me `INNER JOIN` use kiya kyunki har task ka ek asli employee zaroor hota hai. Dashboard me `LEFT JOIN` use kiya taaki 0 task wale employee bhi list me dikhein.

9. **Search/filter aur Dashboard counting SQL me kyun karni chahiye, Java me kyun nahi?**  
   Database indexes aur optimized engine use karta hai. 1 lakh rows network par Java me laakar loop chalana slow aur memory-heavy hai; SQL sirf final chhota result bhejta hai.

10. **Unique email ka rule Service aur Database dono jagah kyun lagate hain?**  
    Service friendly validation message deti hai. Database (`UNIQUE` constraint) ultimate safety net hai agar koi dusra app ya concurrent request ek saath same email daalne ki koshish kare.

---

## Chapter 12: Mastery Checklist

Is project ko poora samajhne ke baad tumhe ye sab aa chuka hona chahiye:
- [ ] Database, table, row, column, Primary Key, Foreign Key samjha sakta hoon
- [ ] Docker Compose se MySQL 8 start karke `schema.sql` aur `seed.sql` verify kar sakta hoon
- [ ] `database.properties` use karke bina password hardcode kiye `Connection` bana sakta hoon
- [ ] `try-with-resources` se `Connection`, `PreparedStatement`, `ResultSet` leak-free close kar sakta hoon
- [ ] Repository interface pattern ka fayda apne shabdon me samjha sakta hoon
- [ ] `PreparedStatement` + `getGeneratedKeys()` likh sakta hoon aur SQL injection rok sakta hoon
- [ ] `WHERE`, `LIKE`, `INNER JOIN`, `LEFT JOIN`, `COUNT`, aur `GROUP BY` queries padh aur likh sakta hoon
- [ ] `setAutoCommit(false)`, `commit()`, aur `rollback()` se real transaction likh sakta hoon
- [ ] JUnit 5 + H2 in-memory DB se service + repository tests chala sakta hoon
- [ ] Common MySQL errors (`1045`, `1049`, `1146`, `1062`, `1451`, `Connection refused`) dekh kar pehla check bata sakta hoon

Ab tum **Project 3 (Spring Boot REST API)** ke liye bilkul ready ho!
