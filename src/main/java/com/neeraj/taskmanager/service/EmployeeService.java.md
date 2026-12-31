<!-- Author: Neeraj Singh -->
# EmployeeService.java

Holds all employee validation and business rules — check the imports at the top and you will not find a single `java.sql` or `Jdbc*` class.

Enforces non-empty fields with column-matched max lengths, email format validation, unique email checks (allowing an employee to keep their own email on update), blocking direct deletion when tasks exist, and coordinating the transactional reassign-and-delete flow.
