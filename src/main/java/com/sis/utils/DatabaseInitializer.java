package com.sis.utils;

import com.sis.server.Database;
import com.sis.shared.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Database Initializer Utility
 * Adds initial sample data to the database
 */
public class DatabaseInitializer {
    
    public static void main(String[] args) {
        try {
            // Initialize configuration and database
            ConfigReader.initialize("config/db.properties");
            Database.initialize();
            
            System.out.println("Adding initial users and sample data...");
            
            // Add users
            addInitialUsers();
            
            // Add sample students
            addSampleStudents();
            
            System.out.println("✓ Database initialization completed successfully!");
            System.out.println("\nTest credentials:");
            System.out.println("Admin: username=admin, password=admin123");
            System.out.println("Student: username=student, password=student123");
            
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void addInitialUsers() throws SQLException {
        String insertUserSQL = "INSERT INTO users (username, password, role) VALUES (?, ?, ?) ON CONFLICT (username) DO NOTHING";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertUserSQL)) {
            
            // Add admin user
            pstmt.setString(1, "admin");
            pstmt.setString(2, "admin123");
            pstmt.setString(3, "ADMIN");
            pstmt.executeUpdate();
            
            // Add student user
            pstmt.setString(1, "student");
            pstmt.setString(2, "student123");
            pstmt.setString(3, "STUDENT");
            pstmt.executeUpdate();
            
            System.out.println("✓ Initial users added");
            
        } catch (SQLException e) {
            System.err.println("Error adding users: " + e.getMessage());
            throw e;
        }
    }
    
    private static void addSampleStudents() throws SQLException {
        // Add sample students using the Database class
        Student[] sampleStudents = {
            createStudent("John Doe", "john.doe@university.edu", "Computer Science", "123-456-7890", "123 Main Street, City"),
            createStudent("Jane Smith", "jane.smith@university.edu", "Mathematics", "098-765-4321", "456 Oak Avenue, Town"),
            createStudent("Bob Johnson", "bob.johnson@university.edu", "Physics", "555-123-4567", "789 Pine Road, Village"),
            createStudent("Alice Williams", "alice.williams@university.edu", "Chemistry", "111-222-3333", "321 Elm Street, Borough"),
            createStudent("Charlie Brown", "charlie.brown@university.edu", "Biology", "444-555-6666", "654 Maple Drive, County")
        };
        
        int added = 0;
        for (Student student : sampleStudents) {
            try {
                // Check if student already exists
                if (!Database.studentEmailExists(student.getEmail())) {
                    Database.addStudent(student);
                    added++;
                }
            } catch (SQLException e) {
                System.out.println("Skipping student " + student.getName() + " (already exists or error)");
            }
        }
        
        System.out.println("✓ Added " + added + " sample students");
    }
    
    private static Student createStudent(String name, String email, String course, String phone, String address) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setCourse(course);
        student.setPhone(phone);
        student.setAddress(address);
        return student;
    }
}