package com.sis.client;

import com.sis.shared.Student;
import com.sis.shared.StudentService;
import com.sis.shared.Exceptions.*;
import com.sis.utils.SISLogger;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

/**
 * Command Line Interface Client for Student Information System
 * Provides terminal-based access to all student management operations
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class ClientCLI {
    
    private static StudentService studentService;
    private static Scanner scanner;
    private static String currentUser = null;
    private static String userRole = null;
    
    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        
        try {
            // Initialize logger
            SISLogger.initialize("client-cli.log");
            
            // Connect to server
            connectToServer();
            
            // Show welcome message
            showWelcome();
            
            // Authentication
            if (authenticate()) {
                // Main menu loop
                mainMenu();
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            SISLogger.severe("Client error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    /**
     * Connects to the RMI server
     */
    private static void connectToServer() throws RemoteException, NotBoundException {
        System.out.println("Connecting to Student Information System server...");
        
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        studentService = (StudentService) registry.lookup("StudentService");
        
        System.out.println("✓ Connected to server successfully!");
        SISLogger.info("Connected to RMI server");
    }
    
    /**
     * Shows welcome message
     */
    private static void showWelcome() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    STUDENT INFORMATION SYSTEM - TERMINAL CLIENT");
        System.out.println("=".repeat(60));
        System.out.println("Welcome to the SIS Command Line Interface!");
        System.out.println("Type 'help' at any time for available commands.");
        System.out.println("=".repeat(60) + "\n");
    }
    
    /**
     * Handles user authentication
     */
    private static boolean authenticate() {
        System.out.println("Please login to continue:");
        
        for (int attempts = 0; attempts < 3; attempts++) {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            
            try {
                userRole = studentService.login(username, password);
                currentUser = username;
                
                System.out.println("✓ Login successful! Role: " + userRole);
                SISLogger.info("User logged in: " + username + " (" + userRole + ")");
                return true;
                
            } catch (AuthenticationException e) {
                System.out.println("✗ Invalid credentials. Please try again.");
                System.out.println("Attempts remaining: " + (2 - attempts));
            } catch (RemoteException e) {
                System.out.println("✗ Connection error: " + e.getMessage());
                return false;
            }
        }
        
        System.out.println("Too many failed attempts. Goodbye!");
        return false;
    }
    
    /**
     * Main menu loop
     */
    private static void mainMenu() {
        while (true) {
            showMainMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim().toLowerCase();
            
            try {
                switch (choice) {
                    case "1":
                    case "add":
                        addStudent();
                        break;
                    case "2":
                    case "view":
                        viewStudent();
                        break;
                    case "3":
                    case "update":
                        updateStudent();
                        break;
                    case "4":
                    case "delete":
                        deleteStudent();
                        break;
                    case "5":
                    case "list":
                        listAllStudents();
                        break;
                    case "6":
                    case "search":
                        searchStudents();
                        break;
                    case "7":
                    case "stats":
                        showStatistics();
                        break;
                    case "8":
                    case "help":
                        showHelp();
                        break;
                    case "9":
                    case "quit":
                    case "exit":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                SISLogger.warning("Operation error: " + e.getMessage());
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    /**
     * Shows the main menu
     */
    private static void showMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("MAIN MENU - Logged in as: " + currentUser + " (" + userRole + ")");
        System.out.println("=".repeat(50));
        System.out.println("1. Add Student        (add)");
        System.out.println("2. View Student       (view)");
        System.out.println("3. Update Student     (update)");
        System.out.println("4. Delete Student     (delete)");
        System.out.println("5. List All Students  (list)");
        System.out.println("6. Search Students    (search)");
        System.out.println("7. Statistics         (stats)");
        System.out.println("8. Help               (help)");
        System.out.println("9. Quit               (quit/exit)");
        System.out.println("=".repeat(50));
    }
    
    /**
     * Adds a new student
     */
    private static void addStudent() throws RemoteException, StudentAlreadyExistsException, InvalidStudentException {
        if (!"ADMIN".equals(userRole)) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        System.out.println("\n--- ADD NEW STUDENT ---");
        
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        System.out.print("Course: ");
        String course = scanner.nextLine().trim();
        
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();
        
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setCourse(course);
        student.setPhone(phone);
        student.setAddress(address);
        
        Student addedStudent = studentService.addStudent(student);
        System.out.println("✓ Student added successfully!");
        System.out.println("Student ID: " + addedStudent.getId());
        
        SISLogger.info("Student added: " + addedStudent.getId() + " - " + addedStudent.getName());
    }
    
    /**
     * Views a specific student
     */
    private static void viewStudent() throws RemoteException, StudentNotFoundException, InvalidStudentException {
        System.out.println("\n--- VIEW STUDENT ---");
        System.out.print("Enter Student ID: ");
        
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student student = studentService.getStudent(id);
            
            displayStudent(student);
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        }
    }
    
    /**
     * Updates a student
     */
    private static void updateStudent() throws RemoteException, StudentNotFoundException, InvalidStudentException {
        if (!"ADMIN".equals(userRole)) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        System.out.println("\n--- UPDATE STUDENT ---");
        System.out.print("Enter Student ID to update: ");
        
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student student = studentService.getStudent(id);
            
            System.out.println("Current information:");
            displayStudent(student);
            
            System.out.println("\nEnter new information (press Enter to keep current value):");
            
            System.out.print("Name [" + student.getName() + "]: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) student.setName(name);
            
            System.out.print("Email [" + student.getEmail() + "]: ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) student.setEmail(email);
            
            System.out.print("Course [" + student.getCourse() + "]: ");
            String course = scanner.nextLine().trim();
            if (!course.isEmpty()) student.setCourse(course);
            
            System.out.print("Phone [" + student.getPhone() + "]: ");
            String phone = scanner.nextLine().trim();
            if (!phone.isEmpty()) student.setPhone(phone);
            
            System.out.print("Address [" + student.getAddress() + "]: ");
            String address = scanner.nextLine().trim();
            if (!address.isEmpty()) student.setAddress(address);
            
            Student updatedStudent = studentService.updateStudent(student);
            System.out.println("✓ Student updated successfully!");
            
            SISLogger.info("Student updated: " + updatedStudent.getId() + " - " + updatedStudent.getName());
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        }
    }
    
    /**
     * Deletes a student
     */
    private static void deleteStudent() throws RemoteException, StudentNotFoundException, InvalidStudentException {
        if (!"ADMIN".equals(userRole)) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        System.out.println("\n--- DELETE STUDENT ---");
        System.out.print("Enter Student ID to delete: ");
        
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student student = studentService.getStudent(id);
            
            System.out.println("Student to delete:");
            displayStudent(student);
            
            System.out.print("Are you sure you want to delete this student? (yes/no): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if ("yes".equals(confirm) || "y".equals(confirm)) {
                boolean deleted = studentService.deleteStudent(id);
                if (deleted) {
                    System.out.println("✓ Student deleted successfully!");
                    SISLogger.info("Student deleted: " + id + " - " + student.getName());
                } else {
                    System.out.println("✗ Failed to delete student.");
                }
            } else {
                System.out.println("Delete operation cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        }
    }
    
    /**
     * Lists all students
     */
    private static void listAllStudents() throws RemoteException {
        System.out.println("\n--- ALL STUDENTS ---");
        
        List<Student> students = studentService.getAllStudents();
        
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        
        System.out.println("Total students: " + students.size());
        System.out.println("-".repeat(80));
        System.out.printf("%-5s %-20s %-25s %-15s %-15s%n", "ID", "Name", "Email", "Course", "Phone");
        System.out.println("-".repeat(80));
        
        for (Student student : students) {
            System.out.printf("%-5d %-20s %-25s %-15s %-15s%n",
                student.getId(),
                truncate(student.getName(), 20),
                truncate(student.getEmail(), 25),
                truncate(student.getCourse(), 15),
                truncate(student.getPhone(), 15));
        }
    }
    
    /**
     * Searches for students
     */
    private static void searchStudents() throws RemoteException, InvalidStudentException {
        System.out.println("\n--- SEARCH STUDENTS ---");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by Course");
        System.out.println("3. Search by Email");
        System.out.print("Choose search type (1-3): ");
        
        String choice = scanner.nextLine().trim();
        System.out.print("Enter search term: ");
        String searchTerm = scanner.nextLine().trim();
        
        List<Student> results = null;
        
        switch (choice) {
            case "1":
                results = studentService.searchStudentByName(searchTerm);
                break;
            case "2":
                results = studentService.searchStudentByCourse(searchTerm);
                break;
            case "3":
                Student student = studentService.getStudentByEmail(searchTerm);
                results = student != null ? List.of(student) : List.of();
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        
        if (results.isEmpty()) {
            System.out.println("No students found matching your search.");
        } else {
            System.out.println("Found " + results.size() + " student(s):");
            System.out.println("-".repeat(80));
            System.out.printf("%-5s %-20s %-25s %-15s %-15s%n", "ID", "Name", "Email", "Course", "Phone");
            System.out.println("-".repeat(80));
            
            for (Student s : results) {
                System.out.printf("%-5d %-20s %-25s %-15s %-15s%n",
                    s.getId(),
                    truncate(s.getName(), 20),
                    truncate(s.getEmail(), 25),
                    truncate(s.getCourse(), 15),
                    truncate(s.getPhone(), 15));
            }
        }
    }
    
    /**
     * Shows system statistics
     */
    private static void showStatistics() throws RemoteException {
        System.out.println("\n--- SYSTEM STATISTICS ---");
        
        int totalStudents = studentService.getStudentCount();
        System.out.println("Total Students: " + totalStudents);
        
        List<Object[]> courseStats = studentService.getStudentsByCourse();
        
        if (!courseStats.isEmpty()) {
            System.out.println("\nStudents by Course:");
            System.out.println("-".repeat(40));
            System.out.printf("%-25s %s%n", "Course", "Count");
            System.out.println("-".repeat(40));
            
            for (Object[] stat : courseStats) {
                System.out.printf("%-25s %d%n", stat[0], stat[1]);
            }
        }
    }
    
    /**
     * Shows help information
     */
    private static void showHelp() {
        System.out.println("\n--- HELP ---");
        System.out.println("Available commands:");
        System.out.println("• add/1      - Add a new student (Admin only)");
        System.out.println("• view/2     - View student details by ID");
        System.out.println("• update/3   - Update student information (Admin only)");
        System.out.println("• delete/4   - Delete a student (Admin only)");
        System.out.println("• list/5     - List all students");
        System.out.println("• search/6   - Search students by name, course, or email");
        System.out.println("• stats/7    - Show system statistics");
        System.out.println("• help/8     - Show this help message");
        System.out.println("• quit/9     - Exit the application");
        System.out.println("\nYou can use either numbers or command names.");
        System.out.println("Current user: " + currentUser + " (" + userRole + ")");
    }
    
    /**
     * Displays detailed student information
     */
    private static void displayStudent(Student student) {
        System.out.println("-".repeat(50));
        System.out.println("Student ID: " + student.getId());
        System.out.println("Name: " + student.getName());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Course: " + student.getCourse());
        System.out.println("Phone: " + student.getPhone());
        System.out.println("Address: " + student.getAddress());
        if (student.getCreatedAt() != null) {
            System.out.println("Created: " + student.getCreatedAt());
        }
        if (student.getUpdatedAt() != null) {
            System.out.println("Updated: " + student.getUpdatedAt());
        }
        System.out.println("-".repeat(50));
    }
    
    /**
     * Truncates a string to specified length
     */
    private static String truncate(String str, int length) {
        if (str == null) return "";
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }
}