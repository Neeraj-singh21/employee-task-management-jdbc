-- Author: Neeraj Singh
-- Project 2: Employee Task Management System (JDBC + MySQL 8)
-- Ye file database ke tables (structure) banati hai.
-- Dhyan dein: pehle database select karna zaroori hai (USE task_manager_db;).
-- Docker Compose apne aap MYSQL_DATABASE ko select karke ye script chala deta hai.

-- Purane tables safely hatane ke liye (child table 'tasks' pehle hatate hain kyunki FK usme hai)
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS employees;

-- ============================================================
-- TABLE 1: employees
-- Har row ek asli employee ki jankari rakhti hai.
-- ============================================================
CREATE TABLE employees (
    -- INT AUTO_INCREMENT PRIMARY KEY:
    -- Number ID fast hoti hai, space kam leti hai, aur database khud 1, 2, 3... assign karta hai.
    -- PRIMARY KEY matlab: har employee ki ID unique hogi aur kabhi NULL nahi hogi.
    id INT AUTO_INCREMENT PRIMARY KEY,

    -- VARCHAR(100): Naam variable length ka hota hai, 100 akshar kaafi hain. NOT NULL = khaali nahi chhod sakte.
    name VARCHAR(100) NOT NULL,

    -- VARCHAR(150) UNIQUE: Email lamba ho sakta hai. UNIQUE database level par rokta hai ki
    -- do employee ka same email kabhi save na ho (double protection: Service + Database).
    email VARCHAR(150) NOT NULL UNIQUE,

    -- VARCHAR(80): Department jaise Engineering, QA, HR, Design ke liye 80 chars sahi hain.
    department VARCHAR(80) NOT NULL,

    -- VARCHAR(80): Job role jaise Backend Developer, QA Engineer ke liye kaafi hai.
    role VARCHAR(80) NOT NULL,

    -- TIMESTAMP DEFAULT CURRENT_TIMESTAMP:
    -- Record kab bana, ye database khud automatic daal dega. Java se bhejne ki zaroorat nahi.
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE 2: tasks
-- Har row ek task hai jo kisi ek asli employee ko assign hota hai.
-- ============================================================
CREATE TABLE tasks (
    -- Unique task ID, auto-generated (1, 2, 3...)
    id INT AUTO_INCREMENT PRIMARY KEY,

    -- VARCHAR(150): Task ka chhota aur saaf title.
    title VARCHAR(150) NOT NULL,

    -- VARCHAR(500): Task ka detail. TEXT bhi le sakte the, par 500 char indexing aur validation ke liye simple aur safe hai.
    description VARCHAR(500) NOT NULL,

    -- INT NOT NULL + FOREIGN KEY:
    -- Ye column employees table ki id se juda hai.
    -- Iska fayda: kisi nakli/deleted employee ID par task save nahi ho sakta.
    -- ON DELETE RESTRICT: jab tak kisi employee ke naam par task hain, database us employee ko delete karne se rokega.
    -- ON UPDATE CASCADE: agar kisi employee ki ID badle, to tasks me bhi apne aap update ho jaye.
    employee_id INT NOT NULL,

    -- VARCHAR(20) + CHECK constraint:
    -- Java ke Priority enum ke exact naam (LOW, MEDIUM, HIGH, CRITICAL) store karte hain.
    -- VARCHAR readability aur portability (MySQL + H2 dono) ke liye ENUM se zyada aasan hota hai.
    -- CHECK ensure karta hai ki koi galat text (jaise 'SUPER_DUPER') galti se bhi save na ho.
    priority VARCHAR(20) NOT NULL,

    -- VARCHAR(20) + CHECK constraint:
    -- Java ke TaskStatus enum ke exact naam (TODO, IN_PROGRESS, DONE).
    status VARCHAR(20) NOT NULL,

    -- DATE: Task ki aakhiri tareekh. Sirf date chahiye (time nahi), isliye DATE sabse sahi type hai.
    due_date DATE NOT NULL,

    -- Task kab banaya gaya, database khud bhar dega.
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

-- Indexes: search, filter aur JOIN ko tez karne ke liye (jaise book ka index page)
CREATE INDEX idx_tasks_employee_id ON tasks(employee_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
