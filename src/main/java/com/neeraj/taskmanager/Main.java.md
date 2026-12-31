<!-- Author: Neeraj Singh -->
# Main.java

Ye poori app ko start karne aur wire karne wali file hai. Agar aapne kabhi Project 1 dekha ho, to notice karoge ki badlaav bas `main()` ki 2 lines me hai:

```java
EmployeeRepository employeeRepository = new JdbcEmployeeRepository(databaseConnection);
TaskRepository taskRepository = new JdbcTaskRepository(databaseConnection);
```

Is manual wiring ko hi Project 3 me Spring Boot automatic karega (Dependency Injection).

Option 5 (`handleDeleteEmployee`) zaroor try karna — agar employee par 0 tasks hain to seedha delete poochta hai, aur agar tasks assigned hain to explain karke seedha **transaction transfer + delete** offer karta hai.
