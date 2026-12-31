<!-- Author: Neeraj Singh -->
# DatabaseErrorTranslator.java

Jab pehli baar JDBC chalate ho aur screen par 40 line ka `CommunicationsException` ya `SQLSyntaxErrorException` girta hai, to beginner wahi atak jata hai.

Ye helper `SQLException` ke `SQLState`, error code aur message ko padh kar kuch common mistakes ko plain Hinglish me convert kar deta hai — `1045` (galat password), `1049` (database missing), `1146` (table missing), `1062` (duplicate email), `1451`/`1452` (foreign key). Isse repositories me bhi error handling repeat nahi hoti.

Agar koi naya unknown error aa jaye, to original error code, SQLState aur message dono dikha deti hai taaki debugging me kuch chhupe nahi.
