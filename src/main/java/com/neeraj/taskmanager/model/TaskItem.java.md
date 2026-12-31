<!-- Author: Neeraj Singh -->
# TaskItem.java

Row model for `tasks`, plus one extra field: `employeeName`.

That column does not exist on the `tasks` table itself — `JdbcTaskRepository` populates it via `INNER JOIN employees` so the UI displays `Priya Verma (ID: 2)` instead of a bare ID. `isOverdue()` flags unfinished tasks whose due date has already passed.
