#!/usr/bin/env bash
# Author: Neeraj Singh
# Builds and runs the shaded JAR on Linux / macOS / Git Bash.

set -e

echo "============================================================"
echo "  Employee Task Management System (Plain JDBC + MySQL 8)"
echo "  Author: Neeraj Singh"
echo "============================================================"

if [ ! -f "database.properties" ]; then
    echo "[ERROR] database.properties not found."
    echo "Copy the template first: cp database.properties.example database.properties"
    echo "Then fill in your MySQL username and password."
    exit 1
fi

echo "[1/2] Building with Maven..."
mvn -q clean package -DskipTests

echo "[2/2] Starting application..."
java -jar target/employee-task-management-jdbc-2.0.0.jar
