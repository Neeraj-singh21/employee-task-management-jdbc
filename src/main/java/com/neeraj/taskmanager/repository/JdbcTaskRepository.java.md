<!-- Author: Neeraj Singh -->
# JdbcTaskRepository.java

Plain JDBC implementation of `TaskRepository`:

1. `BASE_SELECT_WITH_JOIN_SQL` joins `employees` onto every task lookup so `employeeName` arrives in one query.
2. `searchAndFilter()` starts with `WHERE 1 = 1` and only appends fixed clauses containing `?` placeholders; user values live in a separate `parameters` list and are bound via `setObject()`.
3. `getDashboardSummary()` reuses one connection for all `COUNT` / `GROUP BY` queries. Status and priority maps are pre-filled with `0` so empty buckets still print. The employee breakdown uses `LEFT JOIN` and `COUNT(t.id)` (not `COUNT(*)`) so employees with zero tasks show `0` instead of disappearing or counting as `1`.
