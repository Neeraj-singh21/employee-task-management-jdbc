-- Author: Neeraj Singh
-- Employee Task Management System (Plain JDBC + MySQL 8)
-- Sample seed data: 3 employees and 5 tasks across different priorities and statuses.
-- Standard ISO dates ('YYYY-MM-DD') are used so this script works unchanged on both MySQL 8 and H2.

INSERT INTO employees (name, email, department, role) VALUES
    ('Aarav Sharma', 'aarav.sharma@company.com', 'Engineering', 'Backend Developer'),
    ('Priya Verma', 'priya.verma@company.com', 'QA', 'QA Engineer'),
    ('Rohan Kulkarni', 'rohan.kulkarni@company.com', 'Design', 'UI/UX Designer');

-- Task 3 is intentionally set to an earlier due date with status IN_PROGRESS
-- so the dashboard shows at least one overdue task right away.
INSERT INTO tasks (title, description, employee_id, priority, status, due_date) VALUES
    (
        'Finalize database schema',
        'Review employee and task columns along with foreign key constraints.',
        1,
        'HIGH',
        'DONE',
        '2026-12-20'
    ),
    (
        'Design login screen wireframe',
        'Put together a clean layout and color palette for the login page.',
        3,
        'MEDIUM',
        'IN_PROGRESS',
        '2027-01-15'
    ),
    (
        'Reproduce payment timeout bug',
        'Checkout intermittently times out under load - kept overdue on purpose for dashboard testing.',
        2,
        'CRITICAL',
        'IN_PROGRESS',
        '2026-12-25'
    ),
    (
        'Document backup script steps',
        'Write down daily MySQL backup and restore steps for the team.',
        1,
        'LOW',
        'TODO',
        '2027-01-25'
    ),
    (
        'Prepare regression test checklist',
        'List checks covering all 12 console menu options before release.',
        2,
        'HIGH',
        'TODO',
        '2027-01-10'
    );
