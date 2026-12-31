<!-- Author: Neeraj Singh -->
# TaskItem.java

`tasks` table ki ek row ko represent karta hai, bas ek extra field ke saath: `employeeName`.

Ye column `tasks` table me exist **nahi** karta! Wo `JdbcTaskRepository` ke `INNER JOIN` se aata hai, taaki list dekhne par user ko sirf `employee_id = 2` ki jagah `Priya Verma (ID: 2)` dikhe.

Chhota helper `isOverdue()` bhi yahi rakha hai — agar task `DONE` nahi hai aur `dueDate` aaj se pehle ki hai to `true` return karta hai.
