<!-- Author: Neeraj Singh -->
# TaskServiceTest.java

9 tests — task creation + JOIN owner name, missing employee, past due date, combined SQL filters, status transitions, full update, delete, Dashboard counts (overdue task seedha SQL se insert karke, kyunki Service past date reject karti hai!), aur end me ek test jo asli `sql/seed.sql` file ko run karke verify karta hai.

Wahi aakhiri test (`shouldLoadSeedSqlSuccessfully`) humara real saver tha — usi ne `DATE_SUB` incompatibility pakadwayi thi!
