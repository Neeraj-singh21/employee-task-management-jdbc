<!-- Author: Neeraj Singh -->
# Step-by-Step Guide (Clone se Local Run tak)

Agar aapne ye project GitHub se clone kiya hai aur pehli baar chala rahe ho, to bas neeche ke steps line se follow kar lo. Local MySQL ho ya Docker — dono tarike diye hain.

---

## Step 0: Pehle Kya Installed Hona Chahiye?

Terminal / PowerShell me ye commands chala kar check karo:

```powershell
java -version
mvn -version
git --version
```

- **Java:** JDK 17 ya 21 (ya usse naya, jaise JDK 23 — `pom.xml` target `21` hai).
- **Maven:** Apache Maven 3.8+ (`mvn -version` dikhna chahiye).
- **Database (dono me se koi EK kaafi hai):**
  - **Option A:** Local **MySQL 8** installed ho *(jaise MySQL Server / MySQL Workbench)*, **ya**
  - **Option B:** **Docker Desktop** installed aur chalu ho *(MySQL install nahi karna padega)*.

---

## Step 1: Project Ko GitHub Se Clone Karo

*(Apne GitHub repo ka URL `<YOUR_REPO_URL>` ki jagah daalo)*

```powershell
git clone <YOUR_REPO_URL>
cd <repo-folder-name>
```

Check karo ki folder me ye main files dikh rahi hain:
- `pom.xml`
- `database.properties.example`
- `sql/schema.sql` aur `sql/seed.sql`
- `docker-compose.yml`
- `run.bat` aur `run.sh`
- `MASTERCLASS.md`, `README.md`, `STEP_BY_STEP_GUIDE.md`

---

## Step 2: `database.properties` File Banao (Sabse Zaroori!)

GitHub par security ke liye real `database.properties` upload **nahi** hoti (wo `.gitignore` me hai). Isliye pehle example file ko copy karo:

**Windows (CMD):**
```cmd
copy database.properties.example database.properties
```

**Windows (PowerShell):**
```powershell
Copy-Item database.properties.example database.properties
```

**Linux / macOS / Git Bash:**
```bash
cp database.properties.example database.properties
```

---

## Step 3: Apna MySQL Ready Karo (Sirf Ek Option Chuno!)

### Option A: Local MySQL 8 Use Kar Rahe Ho To

1. **MySQL Server start karo** (Services / MySQL Workbench / XAMPP Control Panel).
2. **Database aur (optional) dedicated user banao** — MySQL Workbench ya MySQL terminal me chalao:
   ```sql
   CREATE DATABASE task_manager_db;
   CREATE USER 'task_user'@'localhost' IDENTIFIED BY 'task_password_123';
   GRANT ALL PRIVILEGES ON task_manager_db.* TO 'task_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
   *(Agar aap `root` user hi use karna chahte ho, to bas `CREATE DATABASE task_manager_db;` chalana kaafi hai.)*
3. **Tables (`schema.sql`) aur demo data (`seed.sql`) load karo:**
   - **Terminal se:**
     ```powershell
     mysql -u task_user -p task_manager_db < sql/schema.sql
     mysql -u task_user -p task_manager_db < sql/seed.sql
     ```
     *(Windows PowerShell me `<` kaam na kare to CMD use karo, ya ye likho:)*
     ```cmd
     cmd /c "mysql -u task_user -p task_manager_db < sql\schema.sql"
     cmd /c "mysql -u task_user -p task_manager_db < sql\seed.sql"
     ```
   - **MySQL Workbench se:**  
     `task_manager_db` select karo → `File` → `Open SQL Script...` → pehle `sql/schema.sql` chalao (⚡ icon), phir `sql/seed.sql` chalao!
4. **`database.properties` kholo aur apni values bharo:**
   ```properties
   db.url=jdbc:mysql://localhost:3306/task_manager_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   db.username=root
   db.password=APNA_ASLI_PASSWORD
   ```
   *(Note: agar dedicated user banaya ho to `db.username=task_user` aur `db.password=task_password_123` rakho. Agar MySQL port `3306` nahi hai — jaise `3307` — to URL me port badal dena.)*

### Option B: Docker Compose Use Kar Rahe Ho To

1. Docker Desktop start karo, phir project folder me chalao:
   ```powershell
   docker compose up -d
   ```
2. 10–20 second wait karke status check karo:
   ```powershell
   docker compose ps
   ```
   *(Pehli baar start hone par `sql/schema.sql` aur `sql/seed.sql` apne aap chal jaate hain!)*
3. **`database.properties` me ye exact values bharo:**
   ```properties
   db.url=jdbc:mysql://localhost:3306/task_manager_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
   db.username=task_user
   db.password=task_password_123
   ```

---

## Step 4: Automated Tests Chalao (Optional Par Recommended!)

MySQL start kiye bina bhi saare **21 JUnit 5 tests** chal jaate hain (ye H2 in-memory DB use karte hain):

```powershell
mvn test
```

Expected output:
```text
Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Step 5: Program Build Aur Run Karo!

**Windows:**
```powershell
.\run.bat
```

**Linux / macOS / Git Bash:**
```bash
chmod +x run.sh
./run.sh
```

*(Ya manually Maven se:)*
```powershell
mvn clean package -DskipTests
java -jar target/employee-task-management-jdbc-2.0.0.jar
```

Agar sab sahi hai to console par ye dikhega:
```text
Connection safal raha! URL: jdbc:mysql://localhost:3306/task_manager_db...
----------------------- MAIN MENU -----------------------
```

---

## Step 6: Jaldi Check Karne Ka Demo Flow (App Sahi Chal Rahi Hai?)

1. **Option 12 (Dashboard)** dabao → `Total Employees: 3`, `Total Tasks: 5`, `Overdue Tasks: 1` dikhna chahiye.
2. **Option 7 (Saare Tasks)** dabao → har task ke saath employee ka asli naam (SQL `INNER JOIN`) aur ek `[OVERDUE]` tag dikhega.
3. **Option 1 (Employee Add)** me kisi purane email (jaise `aarav.sharma@company.com`) se try karo → rule rok dega!
4. **Option 6 (Task Add)** me pichhli tareekh (past due date) ya galat Employee ID try karo → rule rok dega!
5. **Option 5 (Employee Delete)** me kisi aise employee ko chuno jiske paas tasks hain → direct delete block hoga aur **Transaction (transfer + delete)** option dikhega!
6. **Option 0** dabao → cleanly exit!

---

## Step 7: Agar Koi Error Aaye To Pehle Ye Dekho

| Error Message | Pehla Check |
|---|---|
| `database.properties file nahi mili!` | Step 2 run karke `database.properties.example` copy karo. |
| `Database server se connection nahi ban paya` | MySQL start hai ya nahi? Port `3306` sahi hai? (`docker compose ps` ya Windows Services dekho.) |
| `Database username ya password galat hai` | `database.properties` ka username/password check karo. |
| `Database nahi mila` | `CREATE DATABASE task_manager_db;` chalao aur `db.url` me naam verify karo. |
| `Zaroori table database me nahi mila` | `sql/schema.sql` chalao (Docker me: `docker compose down -v` phir `docker compose up -d`). |
| `mvn` command not found | Maven install karke `PATH` me add karo aur naya terminal kholo. |

Zyada detail ke liye [MASTERCLASS.md](MASTERCLASS.md) ka **Chapter 9** padho.

---

## Bonus: Is Project Ko Apne GitHub Par Safely Upload Kaise Karein?

Pehle check karo ki real `database.properties` aur `target/` upload **nahi** ho rahe:

```powershell
git init
git status
```

> **Dhyan do:** `git status` ki list me `database.properties` aur `target/` **nahi** dikhne chahiye (kyunki wo `.gitignore` me hain). Sirf `database.properties.example` dikhna chahiye!

Phir commit aur push karo:

```powershell
git add .
git commit -m "Project 2: Employee Task Management System (Plain JDBC + MySQL 8)"
git branch -M main
git remote add origin https://github.com/<USERNAME>/<REPO_NAME>.git
git push -u origin main
```

Ab koi bhi tumhara repo clone karke isi `STEP_BY_STEP_GUIDE.md` ko follow karega aur bina password leak ya extra setup jhanjhat ke local par chala lega!
