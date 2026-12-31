<!-- Author: Neeraj Singh -->
# sql/seed.sql

Inserts 3 sample employees and 5 tasks so the app has meaningful data immediately on first launch.

Task #3 (`Reproduce payment timeout bug`) is deliberately dated in the past (`2026-12-25`) with status `IN_PROGRESS` so the dashboard shows an overdue count of `1` out of the box.

Plain `'YYYY-MM-DD'` dates are used instead of `DATE_SUB(...)` because H2 2.2 does not support `DATE_SUB` even in MySQL mode (caught by `TaskServiceTest.shouldLoadSeedSqlSuccessfully`).
