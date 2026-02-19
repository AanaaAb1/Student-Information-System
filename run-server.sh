#!/bin/bash

# Student Information System - Server Startup Script

echo "==========================================="
echo "Student Information System - Server"
echo "==========================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Warning: Maven is not installed, using pre-built classes"
fi

# Check if MySQL is running
echo "Checking MySQL connection..."
if ! command -v mysql &> /dev/null; then
    echo "Warning: mysql client not found"
else
    echo "MySQL client found"
fi

# Build the project if Maven is available
if command -v mvn &> /dev/null; then
    echo "Building project with Maven..."
    cd "$(dirname "$0")"
    mvn clean compile -q
    if [ $? -ne 0 ]; then
        echo "Error: Build failed"
        exit 1
    fi
    echo "Build successful"
fi

# Run the server
echo "Starting Server..."
java -cp "target/classes:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q)" com.sis.server.ServerMain
