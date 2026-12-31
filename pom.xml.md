<!-- Author: Neeraj Singh -->
# pom.xml

Maven configuration for the project. Only three dependencies are pulled in:

- `mysql-connector-j` (8.4.0) so Java can talk to MySQL 8.
- `junit-jupiter` and `h2` (`test` scope only) so automated tests run without needing a live MySQL server.
- `maven-shade-plugin`, which bundles our compiled classes and the MySQL driver into a single runnable JAR with `Main` set in the manifest.

`maven.compiler.release` is set to `21`. If you are on JDK 17, just change that property to `17` — the rest of the code compiles cleanly on both.
