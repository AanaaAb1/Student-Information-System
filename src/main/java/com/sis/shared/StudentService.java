package com.sis.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Remote Interface for Student Service
 * Defines the contract for all remote operations available in the Student Information System.
 * This interface extends Remote to indicate that its methods can be invoked remotely via RMI.
 * 
 * All methods declare RemoteException to handle network-related errors that may occur
 * during remote method invocation.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public interface StudentService extends Remote {
    
    /**
     * Service name for RMI lookup
     * Used to identify the service in the RMI registry
     */
    String SERVICE_NAME = "StudentService";
    
    // ==================== CRUD Operations ====================
    
    /**
     * Adds a new student to the database
     * 
     * @param student The Student object containing student details
     * @return Student The created student with generated ID
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.StudentAlreadyExistsException If student with same email exists
     * @throws com.sis.shared.Exceptions.InvalidStudentException If student data is invalid
     */
    Student addStudent(Student student) throws RemoteException, 
            Exceptions.StudentAlreadyExistsException, 
            Exceptions.InvalidStudentException;
    
    /**
     * Updates an existing student's information
     * 
     * @param student The Student object with updated information
     * @return Student The updated student
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.StudentNotFoundException If student is not found
     * @throws com.sis.shared.Exceptions.InvalidStudentException If student data is invalid
     */
    Student updateStudent(Student student) throws RemoteException, 
            Exceptions.StudentNotFoundException, 
            Exceptions.InvalidStudentException;
    
    /**
     * Deletes a student from the database
     * 
     * @param studentId The ID of the student to delete
     * @return boolean True if deletion was successful
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.StudentNotFoundException If student is not found
     */
    boolean deleteStudent(int studentId) throws RemoteException, 
            Exceptions.StudentNotFoundException,
            Exceptions.InvalidStudentException;
    
    /**
     * Retrieves a student by their ID
     * 
     * @param studentId The ID of the student to retrieve
     * @return Student The student object if found
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.StudentNotFoundException If student is not found
     * @throws com.sis.shared.Exceptions.InvalidStudentException If student ID is invalid
     */
    Student getStudent(int studentId) throws RemoteException, 
            Exceptions.StudentNotFoundException,
            Exceptions.InvalidStudentException;
    
    /**
     * Retrieves all students from the database
     * 
     * @return List<Student> List of all students
     * @throws RemoteException If a network error occurs
     */
    List<Student> getAllStudents() throws RemoteException;
    
    // ==================== Search Operations ====================
    
    /**
     * Searches for students by name (partial or full match)
     * 
     * @param name The name to search for
     * @return List<Student> List of matching students
     * @throws RemoteException If a network error occurs
     */
    List<Student> searchStudentByName(String name) throws RemoteException;
    
    /**
     * Searches for students by course
     * 
     * @param course The course name to search for
     * @return List<Student> List of students enrolled in the course
     * @throws RemoteException If a network error occurs
     */
    List<Student> searchStudentByCourse(String course) throws RemoteException;
    
    /**
     * Searches for students by email
     * 
     * @param email The email to search for
     * @return Student The student with matching email, or null if not found
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.InvalidStudentException If email is invalid
     */
    Student getStudentByEmail(String email) throws RemoteException,
            Exceptions.InvalidStudentException;
    
    // ==================== Authentication Operations ====================
    
    /**
     * Authenticates a user and returns their role
     * 
     * @param username The username
     * @param password The password
     * @return String The user role ("ADMIN" or "STUDENT")
     * @throws RemoteException If a network error occurs
     * @throws com.sis.shared.Exceptions.AuthenticationException If credentials are invalid
     */
    String login(String username, String password) throws RemoteException, 
            Exceptions.AuthenticationException;
    
    /**
     * Checks if a user is authenticated and has admin privileges
     * 
     * @param username The username to check
     * @return boolean True if user is an admin
     * @throws RemoteException If a network error occurs
     */
    boolean isAdmin(String username) throws RemoteException;
    
    // ==================== Statistics Operations ====================
    
    /**
     * Gets the total count of students
     * 
     * @return int Total number of students
     * @throws RemoteException If a network error occurs
     */
    int getStudentCount() throws RemoteException;
    
    /**
     * Gets students grouped by course
     * 
     * @return List<Object[]> Array of [course, count] pairs
     * @throws RemoteException If a network error occurs
     */
    List<Object[]> getStudentsByCourse() throws RemoteException;
}
