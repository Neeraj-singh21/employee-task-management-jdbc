<!-- Author: Neeraj Singh -->
# DatabaseException.java

`SQLException` ek checked exception hai — matlab agar ise direct bahar jane dete, to `EmployeeService`, `TaskService`, sabke signatures `throws SQLException` se bhar jaate aur service layer JDBC se chipak jaati.

Ise `RuntimeException` bana kar humne do fayde liye:
- Service layer completely DB-independent rahi.
- Message ke saath ek alag `troubleshootingTip` field aa gayi, jisse console par seedha bataya jata hai ki pehle kya check karo.
