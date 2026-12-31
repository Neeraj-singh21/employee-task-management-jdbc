<!-- Author: Neeraj Singh -->
# pom.xml

Java + Maven me kahin se shuru karte hain to sabse pehli file yahi hoti hai. Iske andar bas teen main cheezein daali hain:

- `mysql-connector-j` (8.4.0) — warna Java ko pata hi nahi chalega ki MySQL se baat kaise karni hai.
- `junit-jupiter` aur `h2` (sirf `test` scope me) — taaki tests chalane ke liye har baar MySQL on na karna pade.
- `maven-shade-plugin` — jab `mvn package` chalate ho to ye saari classes aur MySQL driver ko ek hi runnable JAR me daal deta hai. `Main` class manifest me set hai, isliye seedha `java -jar` chal jata hai.

`maven.compiler.release` 21 rakha hai. Agar aapke machine par JDK 17 hai to bas is ek number ko `17` kar dena, baaki code bina change kiye chalega.
