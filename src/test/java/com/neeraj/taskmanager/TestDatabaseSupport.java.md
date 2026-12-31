<!-- Author: Neeraj Singh -->
# TestDatabaseSupport.java

Gives every JUnit 5 test an isolated H2 in-memory database configured with `MODE=MySQL;DATABASE_TO_LOWER=TRUE` and executes the real `sql/schema.sql` file.

Each test gets a unique database name (`employee_test_1`, `employee_test_2`, etc.) so state never leaks across tests and no running MySQL server is required.
