-- Author: Neeraj Singh
-- Project 2: Employee Task Management System (JDBC + MySQL 8)
-- Ye file shuruat ka demo data (seed data) daalti hai taaki app chalate hi khaali na dikhe.
-- Isme 3 employees aur 5 tasks hain (alag priority, alag status, aur 1 overdue task).

-- 3 Demo Employees
INSERT INTO employees (name, email, department, role) VALUES
    ('Aarav Sharma', 'aarav.sharma@company.com', 'Engineering', 'Backend Developer'),
    ('Priya Verma', 'priya.verma@company.com', 'QA', 'QA Engineer'),
    ('Rohan Kulkarni', 'rohan.kulkarni@company.com', 'Design', 'UI/UX Designer');

-- 5 Demo Tasks
-- Dhyan dein:
-- Standard ISO date format ('YYYY-MM-DD') rakha hai taaki ye script
-- MySQL 8 aur H2 (tests) dono me bina kisi syntax change ke chale.
-- Task 3 jaan-bujhkar OVERDUE (purani due_date) rakha gaya hai aur status 'IN_PROGRESS' hai
-- taaki Dashboard par Overdue count >= 1 dikhe.
-- (Agar aap bahut future me chala rahe hain to future tasks ki dates aage badha sakte hain.)
INSERT INTO tasks (title, description, employee_id, priority, status, due_date) VALUES
    (
        'Database schema finalize karo',
        'Employees aur tasks table ke column aur foreign key review karne hain.',
        1,
        'HIGH',
        'DONE',
        '2026-12-20'
    ),
    (
        'Login screen wireframe banao',
        'Simple beginner-friendly login page ka layout aur colors design karo.',
        3,
        'MEDIUM',
        'IN_PROGRESS',
        '2027-01-15'
    ),
    (
        'Payment bug reproduce karo',
        'Checkout par timeout bug aa raha hai - ye task jaan-bujhkar overdue rakha hai.',
        2,
        'CRITICAL',
        'IN_PROGRESS',
        '2026-12-25'
    ),
    (
        'Backup script documentation likho',
        'Daily MySQL backup kaise lena hai uske simple Hinglish steps likho.',
        1,
        'LOW',
        'TODO',
        '2027-01-25'
    ),
    (
        'Regression test checklist taiyar karo',
        'Release se pehle saare 12 menu options check karne ki list banao.',
        2,
        'HIGH',
        'TODO',
        '2027-01-10'
    );
