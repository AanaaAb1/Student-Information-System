-- Student Information System Database Schema
-- PostgreSQL Database: student_information_system

-- Create database if not exists (run this manually in PostgreSQL)
-- CREATE DATABASE student_information_system;
-- \c student_information_system;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS students CASCADE;

-- Create students table with all required fields
CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    course VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create admin users table for authentication
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' CHECK (role IN ('ADMIN', 'STUDENT')),
    student_id INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL
);

-- Create indexes for faster searches
CREATE INDEX idx_students_name ON students(name);
CREATE INDEX idx_students_course ON students(course);
CREATE INDEX idx_students_email ON students(email);

-- Insert sample student data
INSERT INTO students (name, email, course, phone, address) VALUES
('John Doe', 'john.doe@university.edu', 'Computer Science', '123-456-7890', '123 Main Street, City'),
('Jane Smith', 'jane.smith@university.edu', 'Mathematics', '098-765-4321', '456 Oak Avenue, Town'),
('Bob Johnson', 'bob.johnson@university.edu', 'Physics', '555-123-4567', '789 Pine Road, Village'),
('Alice Williams', 'alice.williams@university.edu', 'Chemistry', '111-222-3333', '321 Elm Street, Borough'),
('Charlie Brown', 'charlie.brown@university.edu', 'Biology', '444-555-6666', '654 Maple Drive, County'),
('Diana Ross', 'diana.ross@university.edu', 'Computer Science', '777-888-9999', '987 Cedar Lane, State'),
('Edward Miller', 'edward.miller@university.edu', 'Mathematics', '222-333-4444', '147 Birch Road, Region'),
('Fiona Davis', 'fiona.davis@university.edu', 'Physics', '555-666-7777', '258 Walnut Street, District');

-- Insert admin user (username: admin, password: admin123)
INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'ADMIN');

-- Insert sample student users
INSERT INTO users (username, password, role, student_id) VALUES
('john.doe', 'password123', 'STUDENT', 1),
('jane.smith', 'password123', 'STUDENT', 2);

-- Verify data
SELECT * FROM students;
SELECT * FROM users;

