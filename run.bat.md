<!-- Author: Neeraj Singh -->
# run.bat

Windows par har baar `mvn clean package` aur phir `java -jar target\...` type karne se achha hai bas `.\run.bat` chala lo.

Pehle ye check karta hai ki `database.properties` bani hai ya nahi (nahi bani to seedha copy command bata kar ruk jata hai), phir build karta hai aur shaded JAR launch karta hai. `-DskipTests` isliye lagaya hai taaki app jaldi start ho — tests chalane ke liye alag se `mvn test` use karo.
