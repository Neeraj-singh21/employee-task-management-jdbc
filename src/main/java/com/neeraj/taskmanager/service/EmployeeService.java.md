<!-- Author: Neeraj Singh -->
# EmployeeService.java

Is file ko kholo aur upar ke imports dekho — ek bhi `java.sql` ya `Jdbc*` import nahi milega. Yahi clean layered design ki asli pehchan hai.

Saare employee rules yahi enforce hote hain: naam/department/role empty na ho, max length DB column se match kare, email regex sahi ho, duplicate email na chale (update me apna purana email allow hai, doosre ka nahi), aur task hote hue direct delete blocked ho.
