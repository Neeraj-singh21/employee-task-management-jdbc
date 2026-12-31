<!-- Author: Neeraj Singh -->
# sql/schema.sql

Yahan apne dono tables (`employees` aur `tasks`) ka structure rakha hai.

Dhyan dene wali baatein:
- `DROP TABLE IF EXISTS tasks;` pehle likha hai, `employees` baad me — kyunki `tasks` me foreign key hai. Ulta likhte to MySQL error deta.
- `email` par `UNIQUE` aur `employee_id` par `FOREIGN KEY ... ON DELETE RESTRICT` lagaya hai. Java service bhi ye rules check karti hai, par database par constraint hona zaroori hai warna koi direct SQL chala kar galat data daal sakta hai.
- `priority` aur `status` ke liye MySQL ke `ENUM` ki jagah `VARCHAR(20)` + `CHECK` rakha hai. Reason simple hai: H2 tests aur MySQL dono me exactly same script chal jati hai, aur future me nayi value add karna bhi aasan hai.
- Neeche 4 indexes dale hain (`employee_id`, `status`, `priority`, `due_date`) kyunki filter aur dashboard queries inhi columns par lagti hain.

Note: is file me `CREATE DATABASE` nahi likha hai taaki ye Docker aur H2 dono me direct chal sake. Local MySQL par chalane se pehle `USE task_manager_db;` zaroor kar lena.
