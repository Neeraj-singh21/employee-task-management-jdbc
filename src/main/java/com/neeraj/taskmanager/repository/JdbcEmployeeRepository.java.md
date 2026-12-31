<!-- Author: Neeraj Singh -->
# JdbcEmployeeRepository.java

Asli plain-JDBC code yahin shuru hota hai. Kuch cheezein jo is file me zaroor dekhni chahiye:

- **Har query `PreparedStatement` se:** user input kabhi SQL string ke saath `+` karke nahi joda hai. `search()` me `%keyword%` Java me ban kar parameter ki tarah bind hota hai.
- **`Statement.RETURN_GENERATED_KEYS`:** `save()` me MySQL ki banayi auto-increment ID wapas nikal kar phir `findById()` se `created_at` samet full record return karte hain.
- **`deleteAndReassignTasks()` (Transaction):** yahan jaan-bujhkar `try-with-resources` se `Connection` bahar rakha hai taaki `catch` block me `rollback()` aur `finally` me `setAutoCommit(true)` cleanly call ho sake. Target employee check → tasks `UPDATE` → employee `DELETE` → `commit()`. Beech me kuch bhi fail hua to dono queries undo ho jaati hain.

`mapRowToEmployee()` ek chhota helper hai taaki 4 alag `SELECT` methods me column mapping copy-paste na karni pade.
