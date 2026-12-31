<!-- Author: Neeraj Singh -->
# run.bat

Convenience launcher for Windows so you do not have to type the Maven and `java -jar` commands every time.

It checks for `database.properties` first, runs `mvn -q clean package -DskipTests`, and launches the shaded JAR. Tests are skipped here purely for faster startup — run `mvn test` when you want to execute the suite.
