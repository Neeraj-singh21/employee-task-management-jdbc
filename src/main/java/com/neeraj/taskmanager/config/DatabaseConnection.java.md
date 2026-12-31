<!-- Author: Neeraj Singh -->
# DatabaseConnection.java

Project 1 me jo kaam `FileStorage` karti thi (file kholna-band karna), wahi kaam ab ye class database ke saath karti hai.

Do cheezein dhyan dene layak hain:
1. Constructor me `ensureJdbcDriverAvailable()` sirf MySQL URL hone par `com.mysql.cj.jdbc.Driver` check karta hai (H2 tests isse disturb nahi hote).
2. `testConnection()` app start hote hi ek baar ping karke dekh leta hai (`connection.isValid(3)`). Database band ho to menu dikhane se pehle hi pata chal jata hai.

Note: humne yahan connection pool (jaise HikariCP) nahi lagaya hai — single-user console app ke liye plain `DriverManager` aur `try-with-resources` best aur sabse clear tarika hai. Pool production web apps (Project 3) me aayega.
