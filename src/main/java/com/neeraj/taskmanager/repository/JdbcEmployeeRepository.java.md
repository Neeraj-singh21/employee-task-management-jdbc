<!-- Author: Neeraj Singh -->
# JdbcEmployeeRepository.java

Plain JDBC implementation of `EmployeeRepository`. Three details worth checking out:

- Every query uses `PreparedStatement` — wildcards for `search()` are attached to the bound parameter string, never concatenated into SQL.
- `save()` requests `Statement.RETURN_GENERATED_KEYS`, reads the auto-increment ID, and re-fetches the row so `created_at` comes back populated.
- `deleteAndReassignTasks()` manages the `Connection` outside `try-with-resources` so `catch` blocks can call `rollback()` before `finally` restores `autoCommit(true)` and closes the connection.
