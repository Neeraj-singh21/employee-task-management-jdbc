<!-- Author: Neeraj Singh -->
# JdbcTaskRepository.java

Tasks ke saare SQL queries is file me hain. Teen interesting patterns dekhne milenge:

1. **`BASE_SELECT_WITH_JOIN_SQL`:** har `SELECT` query `INNER JOIN employees e ON t.employee_id = e.id` ke saath chalti hai, isliye `employeeName` bina kisi extra query ke aa jata hai.
2. **Dynamic `searchAndFilter()`:** `WHERE 1 = 1` se shuru karke optional `AND ...` clauses sirf `?` placeholder ke saath jodte hain aur values alag `parameters` list me daalte hain. Baad me ek simple loop `statement.setObject(index + 1, ...)` set karta hai. Flexible bhi hai aur SQL injection se 100% safe bhi.
3. **`getDashboardSummary()`:** ek hi open connection par saari `COUNT` / `GROUP BY` queries chalti hain. Status aur priority maps ko pehle `0` se pre-fill kiya hai taaki kisi category me 0 tasks hon to bhi console par woh line `0` ke saath dikhe. Employee count query me `LEFT JOIN` aur `COUNT(t.id)` rakha hai (na ki `COUNT(*)`) — kyunki `INNER JOIN` se 0-task employee gayab ho jata aur `COUNT(*)` NULL row ko galti se `1` gin deta!
