#!/bin/bash

# Database Initialization Script

echo "==========================================="
echo "Initializing Database with Sample Data"
echo "==========================================="

# Compile the project
echo "Compiling project..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo "Error: Build failed"
    exit 1
fi

# Run the database initializer
echo "Adding sample data to database..."
java -cp "target/classes:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q)" com.sis.utils.DatabaseInitializer

echo "Database initialization completed!"
echo ""
echo "You can now use the CLI client with these credentials:"
echo "Admin: username=admin, password=admin123"
echo "Student: username=student, password=student123"