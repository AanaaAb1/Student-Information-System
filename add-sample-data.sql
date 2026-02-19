-- Add sample data to the Student Information System

-- Insert sample students
INSERT INTO students (name, email, course, phone, address) VALUES
('John Doe', 'john.doe@university.edu', 'Computer Science', '123-456-7890', '123 Main Street, City'),
('Jane Smith', 'jane.smith@university.edu', 'Mathematics', '098-765-4321', '456 Oak Avenue, Town'),
('Bob Johnson', 'bob.johnson@university.edu', 'Physics', '555-123-4567', '789 Pine Road, Village'),
('Alice Williams', 'alice.williams@university.edu', 'Chemistry', '111-222-3333', '321 Elm Street, Borough'),
('Charlie Brown', 'charlie.brown@university.edu', 'Biology', '444-555-6666', '654 Maple Drive, County')
ON CONFLICT (email) DO NOTHING;

-- Insert admin and student users
INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'ADMIN'),
('student', 'student123', 'STUDENT')
ON CONFLICT (username) DO NOTHING;

-- Show current data
SELECT 'Students:' as info;
SELECT id, name, email, course FROM students;

SELECT 'Users:' as info;
SELECT username, role FROM users;