<!-- Author: Neeraj Singh -->
# EmployeeRepository.java

Ye Project 2 ka sabse important architectural decision hai — ek plain interface jisme koi SQL ya JDBC import nahi hai.

`EmployeeService` sirf is contract ko jaanta hai (`save`, `findById`, `findByEmail`, `search`, `update`, `deleteById`, `existsById`, aur `deleteAndReassignTasks`). Is wajah se Project 1 ki in-memory/file storage hata kar MySQL lagane par bhi service layer ka ek line change nahi karna pada. Kal Project 3 me Spring Data JPA aayega, tab bhi yahi idea kaam aayega.
