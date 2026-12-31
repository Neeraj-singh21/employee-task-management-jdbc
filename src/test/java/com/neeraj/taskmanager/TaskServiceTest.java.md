<!-- Author: Neeraj Singh -->
# TaskServiceTest.java

Nine tests covering task inserts with joined `employeeName`, missing owner rejection, past due date rejection, combined SQL filters, status transitions, full updates, deletions, dashboard counts (inserting an overdue row directly via SQL because `TaskService` blocks past dates), and verifying that `sql/seed.sql` loads cleanly in H2 MySQL mode.
