package com.sis.server;

import com.sis.shared.Student;
import com.sis.shared.StudentService;
import com.sis.shared.Exceptions.*;
import com.sis.utils.SISLogger;
import com.sis.utils.Validation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

/**
 * Student Service Implementation
 * Remote implementation of StudentService interface.
 * Handles all student-related operations and delegates to Database class.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class StudentServiceImpl extends UnicastRemoteObject implements StudentService {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Default constructor
     * 
     * @throws RemoteException If remote object creation fails
     */
    public StudentServiceImpl() throws RemoteException {
        super();
        SISLogger.info("StudentServiceImpl initialized");
    }
    
    // ==================== CRUD Operations ====================
    
    /**
     * Adds a new student to the database
     * 
     * @param student The student to add
     * @return Student The created student with generated ID
     * @throws RemoteException If a network error occurs
     * @throws StudentAlreadyExistsException If student with same email exists
     * @throws InvalidStudentException If student data is invalid
     */
    @Override
    public Student addStudent(Student student) throws RemoteException, 
            StudentAlreadyExistsException, 
            InvalidStudentException {
        
        SISLogger.entering(getClass().getSimpleName(), "addStudent");
        
        try {
            // Validate student data
            Validation.ValidationResult result = Validation.validateStudentData(
                    student.getName(), 
                    student.getEmail(), 
                    student.getCourse(), 
                    student.getPhone(), 
                    student.getAddress()
            );
            
            if (!result.isValid()) {
                throw new InvalidStudentException(result.getErrorMessage());
            }
            
            // Check if email already exists
            if (Database.studentEmailExists(student.getEmail())) {
                throw new StudentAlreadyExistsException(student.getEmail());
            }
            
            // Add student to database
            Student newStudent = Database.addStudent(student);
            
            SISLogger.info("Student added successfully: " + newStudent.getId());
            return newStudent;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error adding student: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Updates an existing student's information
     * 
     * @param student The student with updated information
     * @return Student The updated student
     * @throws RemoteException If a network error occurs
     * @throws StudentNotFoundException If student is not found
     * @throws InvalidStudentException If student data is invalid
     */
    @Override
    public Student updateStudent(Student student) throws RemoteException, 
            StudentNotFoundException, 
            InvalidStudentException {
        
        SISLogger.entering(getClass().getSimpleName(), "updateStudent");
        
        try {
            // Validate student ID
            Validation.ValidationResult idResult = Validation.validateStudentId(student.getId());
            if (!idResult.isValid()) {
                throw new InvalidStudentException(idResult.getErrorMessage());
            }
            
            // Validate student data
            Validation.ValidationResult result = Validation.validateStudentData(
                    student.getName(), 
                    student.getEmail(), 
                    student.getCourse(), 
                    student.getPhone(), 
                    student.getAddress()
            );
            
            if (!result.isValid()) {
                throw new InvalidStudentException(result.getErrorMessage());
            }
            
            // Check if student exists
            Student existing = Database.getStudentById(student.getId());
            if (existing == null) {
                throw new StudentNotFoundException(student.getId());
            }
            
            // Update student in database
            Student updatedStudent = Database.updateStudent(student);
            
            SISLogger.info("Student updated successfully: " + student.getId());
            return updatedStudent;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error updating student: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Deletes a student from the database
     * 
     * @param studentId The ID of the student to delete
     * @return boolean True if deletion was successful
     * @throws RemoteException If a network error occurs
     * @throws StudentNotFoundException If student is not found
     */
    @Override
    public boolean deleteStudent(int studentId) throws RemoteException, 
            StudentNotFoundException, InvalidStudentException {
        
        SISLogger.entering(getClass().getSimpleName(), "deleteStudent");
        
        try {
            // Validate student ID
            Validation.ValidationResult result = Validation.validateStudentId(studentId);
            if (!result.isValid()) {
                throw new InvalidStudentException(result.getErrorMessage());
            }
            
            // Check if student exists
            Student existing = Database.getStudentById(studentId);
            if (existing == null) {
                throw new StudentNotFoundException(studentId);
            }
            
            // Delete student from database
            boolean deleted = Database.deleteStudent(studentId);
            
            if (deleted) {
                SISLogger.info("Student deleted successfully: " + studentId);
            }
            
            return deleted;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error deleting student: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Retrieves a student by their ID
     * 
     * @param studentId The ID of the student to retrieve
     * @return Student The student object if found
     * @throws RemoteException If a network error occurs
     * @throws StudentNotFoundException If student is not found
     */
    @Override
    public Student getStudent(int studentId) throws RemoteException, InvalidStudentException, 
            StudentNotFoundException {
        
        SISLogger.entering(getClass().getSimpleName(), "getStudent");
        
        try {
            // Validate student ID
            Validation.ValidationResult result = Validation.validateStudentId(studentId);
            if (!result.isValid()) {
                throw new InvalidStudentException(result.getErrorMessage());
            }
            
            // Get student from database
            Student student = Database.getStudentById(studentId);
            
            if (student == null) {
                throw new StudentNotFoundException(studentId);
            }
            
            SISLogger.debug("Student retrieved: " + studentId);
            return student;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error getting student: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Retrieves all students from the database
     * 
     * @return List<Student> List of all students
     * @throws RemoteException If a network error occurs
     */
    @Override
    public List<Student> getAllStudents() throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "getAllStudents");
        
        try {
            List<Student> students = Database.getAllStudents();
            SISLogger.debug("Retrieved " + students.size() + " students");
            return students;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error getting all students: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    // ==================== Search Operations ====================
    
    /**
     * Searches for students by name (partial or full match)
     * 
     * @param name The name to search for
     * @return List<Student> List of matching students
     * @throws RemoteException If a network error occurs
     */
    @Override
    public List<Student> searchStudentByName(String name) throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "searchStudentByName");
        
        try {
            if (name == null || name.trim().isEmpty()) {
                return Database.getAllStudents();
            }
            
            List<Student> students = Database.searchByName(name.trim());
            SISLogger.debug("Search by name '" + name + "' returned " + students.size() + " results");
            return students;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error searching students by name: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Searches for students by course
     * 
     * @param course The course name to search for
     * @return List<Student> List of students enrolled in the course
     * @throws RemoteException If a network error occurs
     */
    @Override
    public List<Student> searchStudentByCourse(String course) throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "searchStudentByCourse");
        
        try {
            if (course == null || course.trim().isEmpty()) {
                return Database.getAllStudents();
            }
            
            List<Student> students = Database.searchByCourse(course.trim());
            SISLogger.debug("Search by course '" + course + "' returned " + students.size() + " results");
            return students;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error searching students by course: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Searches for students by email
     * 
     * @param email The email to search for
     * @return Student The student with matching email, or null if not found
     * @throws RemoteException If a network error occurs
     */
    @Override
    public Student getStudentByEmail(String email) throws RemoteException, InvalidStudentException {
        SISLogger.entering(getClass().getSimpleName(), "getStudentByEmail");
        
        try {
            if (email == null || email.trim().isEmpty()) {
                throw new InvalidStudentException("Email cannot be empty");
            }
            
            Student student = Database.getStudentByEmail(email.trim());
            return student;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error getting student by email: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    // ==================== Authentication Operations ====================
    
    /**
     * Authenticates a user and returns their role
     * 
     * @param username The username
     * @param password The password
     * @return String The user role ("ADMIN" or "STUDENT")
     * @throws RemoteException If a network error occurs
     * @throws AuthenticationException If credentials are invalid
     */
    @Override
    public String login(String username, String password) throws RemoteException, 
            AuthenticationException {
        
        SISLogger.entering(getClass().getSimpleName(), "login");
        
        try {
            // Validate input
            if (username == null || username.trim().isEmpty()) {
                throw new AuthenticationException("Username cannot be empty");
            }
            
            if (password == null || password.isEmpty()) {
                throw new AuthenticationException("Password cannot be empty");
            }
            
            // Authenticate user
            String role = Database.authenticateUser(username.trim(), password);
            
            if (role == null) {
                throw new AuthenticationException(username);
            }
            
            SISLogger.info("User logged in: " + username + " with role: " + role);
            return role;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error during authentication: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Checks if a user is authenticated and has admin privileges
     * 
     * @param username The username to check
     * @return boolean True if user is an admin
     * @throws RemoteException If a network error occurs
     */
    @Override
    public boolean isAdmin(String username) throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "isAdmin");
        
        try {
            if (username == null || username.trim().isEmpty()) {
                return false;
            }
            
            boolean isAdmin = Database.isAdmin(username.trim());
            return isAdmin;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error checking admin status: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    // ==================== Statistics Operations ====================
    
    /**
     * Gets the total count of students
     * 
     * @return int Total number of students
     * @throws RemoteException If a network error occurs
     */
    @Override
    public int getStudentCount() throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "getStudentCount");
        
        try {
            int count = Database.getStudentCount();
            SISLogger.debug("Student count: " + count);
            return count;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error getting student count: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
    
    /**
     * Gets students grouped by course
     * 
     * @return List<Object[]> Array of [course, count] pairs
     * @throws RemoteException If a network error occurs
     */
    @Override
    public List<Object[]> getStudentsByCourse() throws RemoteException {
        SISLogger.entering(getClass().getSimpleName(), "getStudentsByCourse");
        
        try {
            List<Object[]> stats = Database.getStudentsByCourse();
            SISLogger.debug("Retrieved course statistics for " + stats.size() + " courses");
            return stats;
            
        } catch (SQLException e) {
            SISLogger.severe("Database error getting students by course: " + e.getMessage());
            throw new RemoteException("Database operation failed", e);
        }
    }
}

