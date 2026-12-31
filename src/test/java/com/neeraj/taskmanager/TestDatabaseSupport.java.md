<!-- Author: Neeraj Singh -->
# TestDatabaseSupport.java

Tests chalane ke liye har baar Docker ya local MySQL chalu rakhna practical nahi hota. Ye chhota helper H2 ko `MODE=MySQL;DATABASE_TO_LOWER=TRUE` ke saath RAM me start karta hai aur **hamari asli `sql/schema.sql` file** uspar chala deta hai.

Har test ko ek naya unique DB naam milta hai (`employee_test_1`, `employee_test_2`, ...), isliye ek test ka data kabhi doosre test ko kharab nahi karta.
