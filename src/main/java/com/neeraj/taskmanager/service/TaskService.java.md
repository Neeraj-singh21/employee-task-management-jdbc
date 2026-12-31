<!-- Author: Neeraj Singh -->
# TaskService.java

`EmployeeService` ki tarah ye bhi sirf repository interfaces par depend karti hai.

Naya task hamesha `TaskStatus.TODO` se shuru hota hai, due date aaj se peeche ki nahi ho sakti, aur `ensureEmployeeExists()` confirm karta hai ki employee sach me DB me hai. `updateTask()` ke end me `getTaskById()` dubara call karte hain taaki agar owner badla ho to JOIN se naya `employeeName` refresh hokar wapas aaye.
