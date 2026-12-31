#!/usr/bin/env bash
# Author: Neeraj Singh
# Project 2: Employee Task Management System (JDBC + MySQL 8)
# Linux / macOS / Git Bash run script: Maven se build karke executable JAR chalata hai.

set -e

echo "============================================================"
echo "  Employee Task Management System - Project 2 (JDBC + MySQL)"
echo "  Author: Neeraj Singh"
echo "============================================================"

if [ ! -f "database.properties" ]; then
    echo "[ERROR] database.properties file nahi mili!"
    echo "Pehle run karo: cp database.properties.example database.properties"
    echo "Phir usme apna MySQL username aur password bharo."
    exit 1
fi

echo "[1/2] Maven se project compile aur package kar rahe hain..."
mvn -q clean package -DskipTests

echo "[2/2] Application start kar rahe hain..."
java -jar target/employee-task-management-jdbc-2.0.0.jar
