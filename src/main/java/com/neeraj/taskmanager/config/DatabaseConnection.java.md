<!-- Author: Neeraj Singh -->
# DatabaseConnection.java

Single place that checks for the MySQL JDBC driver, opens connections, pings the DB at startup (`testConnection()`), and offers a `closeQuietly()` helper for `finally` blocks.

`ensureJdbcDriverAvailable()` only enforces `com.mysql.cj.jdbc.Driver` when the URL starts with `jdbc:mysql:`, so H2 test URLs pass through untouched. We stick with plain `DriverManager` + `try-with-resources` here instead of adding a connection pool for a single-user console app.
