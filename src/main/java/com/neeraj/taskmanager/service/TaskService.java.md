<!-- Author: Neeraj Singh -->
# TaskService.java

Like `EmployeeService`, depends strictly on repository interfaces.

New tasks always start as `TODO`, due dates cannot be in the past, and `ensureEmployeeExists()` confirms the owner ID exists in the database. `updateTask()` re-fetches via `getTaskById()` afterward so `employeeName` reflects any reassignment immediately.
