<!-- Author: Neeraj Singh -->
# EmployeeServiceTest.java

Isme 9 JUnit 5 tests hain jo employee CRUD, validation, SQL `LIKE` search, aur delete protection cover karte hain.

Sabse kaam ke do test aakhir me hain:
- **Test 8 (`shouldReassignTasksAndDeleteEmployeeInTransaction`)**: dono SQL queries ek saath COMMIT hoti hain aur `JOIN` se naya owner name confirm hota hai.
- **Test 9 (`shouldRollbackTransactionWhenTargetEmployeeDoesNotExist`)**: ye jaan-bujhkar repository ko direct call karta hai (taaki service ka pehle wala check skip ho) aur transaction ke *andar* ka ROLLBACK verify karta hai!
