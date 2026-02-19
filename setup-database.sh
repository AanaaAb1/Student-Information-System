#!/bin/bash

# Student Information System - Database Setup Script for PostgreSQL

echo "==========================================="
echo "Setting up PostgreSQL Database"
echo "==========================================="

# Check if PostgreSQL is running
if ! systemctl is-active --quiet postgresql; then
    echo "Starting PostgreSQL service..."
    sudo systemctl start postgresql
fi

# Create database and user
echo "Creating database and user..."
sudo -u postgres psql << EOF
-- Create database
CREATE DATABASE student_information_system;

-- Create user
CREATE USER sis_user WITH PASSWORD 'password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE student_information_system TO sis_user;

-- Connect to the database and grant schema privileges
\c student_information_system;
GRANT ALL ON SCHEMA public TO sis_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO sis_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO sis_user;

\q
EOF

echo "Database setup completed!"
echo "Now running schema setup..."

# Run the schema file
psql -U sis_user -h localhost -d student_information_system -f src/main/resources/database/schema.sql

echo "Database and schema setup completed successfully!"