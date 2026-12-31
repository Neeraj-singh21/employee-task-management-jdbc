@echo off
REM Author: Neeraj Singh
REM Builds and runs the shaded JAR on Windows.

echo ============================================================
echo   Employee Task Management System (Plain JDBC + MySQL 8)
echo   Author: Neeraj Singh
echo ============================================================

if not exist database.properties (
    echo [ERROR] database.properties not found.
    echo Copy the template first: copy database.properties.example database.properties
    echo Then fill in your MySQL username and password.
    exit /b 1
)

echo [1/2] Building with Maven...
call mvn -q clean package -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven build failed. Check the output above.
    exit /b 1
)

echo [2/2] Starting application...
java -jar target\employee-task-management-jdbc-2.0.0.jar
