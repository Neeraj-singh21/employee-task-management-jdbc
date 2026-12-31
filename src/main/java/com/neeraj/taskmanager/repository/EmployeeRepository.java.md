<!-- Author: Neeraj Singh -->
# EmployeeRepository.java

The storage contract for employees — plain interface with zero JDBC or SQL imports.

Because `EmployeeService` talks only to this interface (`save`, `findById`, `findByEmail`, `findAll`, `search`, `update`, `deleteById`, `existsById`, and `deleteAndReassignTasks`), swapping the storage backend never forces changes inside the service layer.
