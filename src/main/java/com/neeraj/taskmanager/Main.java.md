<!-- Author: Neeraj Singh -->
# Main.java

Entry point and manual dependency wiring:

```java
EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);
```

Runs a startup connectivity ping before rendering the 12-option menu, catches `ValidationException`, `NotFoundException`, and `DatabaseException` cleanly, and never dumps raw stack traces to the terminal. Check out **Option 5** to see direct-delete protection paired with the reassign-and-delete transaction flow.
