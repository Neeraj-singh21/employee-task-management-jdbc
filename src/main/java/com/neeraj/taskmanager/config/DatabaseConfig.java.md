<!-- Author: Neeraj Singh -->
# DatabaseConfig.java

Loads `db.url`, `db.username`, and `db.password` from `database.properties` at runtime so credentials never live in Java source code.

If the file is missing or `db.url` / `db.username` is blank, it throws a readable `DatabaseException` right away. Empty `db.password=` values are allowed because some local MySQL and H2 setups run without a password.
