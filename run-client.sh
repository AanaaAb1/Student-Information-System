#!/bin/bash

# Student Information System - Client Startup Script

echo "==========================================="
echo "Student Information System - GUI Client"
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

# Run the GUI client
echo "Starting GUI Client..."
java -cp "target/classes:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q)" com.sis.client.ClientMain
