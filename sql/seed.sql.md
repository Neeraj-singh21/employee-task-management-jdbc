<!-- Author: Neeraj Singh -->
# sql/seed.sql

Khaali database khol kar demo karna boring lagta hai, isliye 3 employees aur 5 tasks pehle se daal diye hain.

Task #3 (`Payment bug reproduce karo`) jaan-bujhkar purani date (`2026-12-25`) aur `IN_PROGRESS` status par rakha hai — taaki app kholte hi Dashboard par overdue count `1` dikhe aur `[OVERDUE]` tag dekhne mile.

Standard `'YYYY-MM-DD'` dates use ki hain kyunki MySQL ka `DATE_SUB(...)` H2 2.2 me nahi chalta. (Humare `TaskServiceTest` ne ye bug pakda tha, tabhi isko simple ISO dates par shift kiya!) Agar aap is project ko 2027 ke baad chala rahe ho to future wale dates thode aage badha lena.
