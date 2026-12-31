<!-- Author: Neeraj Singh -->
# EmployeeServiceTest.java

Nine JUnit 5 tests covering CRUD, email validation, uniqueness rules, case-insensitive SQL `LIKE` search, delete blocking, and both halves of the transaction:

- Test 8 verifies `COMMIT` (tasks move to the new owner, joined name updates, old employee is gone).
- Test 9 calls `employeeRepository.deleteAndReassignTasks()` directly with a missing target ID to exercise the `ROLLBACK` path inside the transaction itself.
