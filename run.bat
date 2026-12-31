@echo off
REM Author: Neeraj Singh
REM Project 2: Employee Task Management System (JDBC + MySQL 8)
REM Windows run script: Maven se build karke executable JAR chalata hai.

echo ============================================================
echo   Employee Task Management System - Project 2 (JDBC + MySQL)
echo   Author: Neeraj Singh
echo ============================================================

if not exist database.properties (
    echo [ERROR] database.properties file nahi mili!
    echo Pehle run karo: copy database.properties.example database.properties
    echo Phir usme apna MySQL username aur password bharo.
    exit /b 1
)

echo [1/2] Maven se project compile aur package kar rahe hain...
call mvn -q clean package -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven build fail ho gaya. Upar ke error check karo.
    exit /b 1
)

echo [2/2] Application start kar rahe hain...
java -jar target\employee-task-management-jdbc-2.0.0.jar
