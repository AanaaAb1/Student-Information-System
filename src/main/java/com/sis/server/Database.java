package com.sis.server;

import com.sis.shared.Student;
import com.sis.shared.Exceptions.DatabaseException;
import com.sis.utils.ConfigReader;
import com.sis.utils.SISLogger;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database Connection and Operations Class
 * Handles all JDBC database operations for the Student Information System.
 * Manages connection pooling and provides CRUD operations for students.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class Database {
    
    // Database connection parameters
    private static String DB_URL;
    private static String DB_USERNAME;
    private static String DB_PASSWORD;
    
    // Connection pool
    private static List<Connection> connectionPool = new ArrayList<>();
    private static final int POOL_SIZE = 10;
    private static boolean initialized = false;
    
    /**
     * Private constructor to prevent instantiation
     */
    private Database() {
        throw new IllegalStateException("Utility class cannot be instantiated");
    }
    
    /**
     * Initializes the database connection parameters
     * Reads configuration from config file
     */
    public static synchronized void initialize() throws IOException, SQLException, DatabaseException {
        if (initialized) {
            return;
        }
        
        try {
            // Load configuration
            ConfigReader.initialize("config/db.properties");
            
            DB_URL = ConfigReader.getDatabaseUrl();
            DB_USERNAME = ConfigReader.getDatabaseUsername();
            DB_PASSWORD = ConfigReader.getDatabasePassword();
            
            // Initialize connection pool
            for (int i = 0; i < POOL_SIZE; i++) {
                connectionPool.add(createConnection());
            }
            
            initialized = true;
            SISLogger.info("Database initialized successfully");
            
        } catch (IOException e) {
            SISLogger.severe("Failed to initialize database: " + e.getMessage());
            throw new DatabaseException("Database initialization failed", e);
        }
    }
    
    /**
     * Gets a connection from the pool
     * 
     * @return Connection Database connection
     * @throws SQLException If unable to get connection
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (!initialized) {
            throw new SQLException("Database not initialized. Call initialize() first.");
        }
        
        // Return a connection from the pool
        if (!connectionPool.isEmpty()) {
            return connectionPool.remove(connectionPool.size() - 1);
        }
        
        // Pool is empty, create a new connection
        return createConnection();
    }
    
    /**
     * Returns a connection to the pool
     * 
     * @param connection The connection to return
     */
    public static synchronized void returnConnection(Connection connection) {
        if (connection != null && connectionPool.size() < POOL_SIZE) {
            try {
                if (connection.isValid(5)) {
                    connectionPool.add(connection);
                } else {
                    connection.close();
                }
            } catch (SQLException e) {
                SISLogger.warning("Error returning connection to pool: " + e.getMessage());
            }
        }
    }
    
    /**
     * Creates a new database connection
     * 
     * @return Connection New database connection
     * @throws SQLException If connection fails
     */
    private static Connection createConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            SISLogger.debug("New database connection created");
            return conn;
        } catch (ClassNotFoundException e) {
            SISLogger.severe("PostgreSQL JDBC Driver not found: " + e.getMessage());
            throw new SQLException("PostgreSQL JDBC Driver not found", e);
        }
    }
    
    /**
     * Initializes the database schema
     * Creates the students table if it doesn't exist
     */
    public static void initializeSchema() throws DatabaseException {
        String createTableSQL = 
            "CREATE TABLE IF NOT EXISTS students (" +
            "id SERIAL PRIMARY KEY, " +
            "name VARCHAR(100) NOT NULL, " +
            "email VARCHAR(100) UNIQUE NOT NULL, " +
            "course VARCHAR(100) NOT NULL, " +
            "phone VARCHAR(20), " +
            "address TEXT, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";
        
        String createUsersTableSQL = 
            "CREATE TABLE IF NOT EXISTS users (" +
            "id SERIAL PRIMARY KEY, " +
            "username VARCHAR(50) UNIQUE NOT NULL, " +
            "password VARCHAR(255) NOT NULL, " +
            "role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' CHECK (role IN ('ADMIN', 'STUDENT')), " +
            "student_id INTEGER, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE SET NULL" +
            ")";
        
        String createIndexesSQL = 
            "CREATE INDEX IF NOT EXISTS idx_students_name ON students(name); " +
            "CREATE INDEX IF NOT EXISTS idx_students_course ON students(course); " +
            "CREATE INDEX IF NOT EXISTS idx_students_email ON students(email);";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createTableSQL);
            SISLogger.info("Students table created/verified");
            
            stmt.execute(createUsersTableSQL);
            SISLogger.info("Users table created/verified");
            
            // Create indexes
            String[] indexes = createIndexesSQL.split(";");
            for (String indexSQL : indexes) {
                if (!indexSQL.trim().isEmpty()) {
                    stmt.execute(indexSQL.trim());
                }
            }
            SISLogger.info("Database indexes created/verified");
            
        } catch (SQLException e) {
            SISLogger.severe("Failed to initialize schema: " + e.getMessage());
            throw new DatabaseException("Schema initialization failed", e);
        }
    }
    
    /**
     * Adds a new student to the database
     * 
     * @param student The student to add
     * @return Student The added student with generated ID
     * @throws SQLException If database operation fails
     */
    public static Student addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, course, phone, address) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getCourse());
            pstmt.setString(4, student.getPhone());
            pstmt.setString(5, student.getAddress());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                }
                SISLogger.info("Student added: " + student.getId() + " - " + student.getName());
                return student;
            }
            
            throw new SQLException("Failed to insert student, no rows affected");
        }
    }
    
    /**
     * Updates an existing student
     * 
     * @param student The student with updated information
     * @return Student The updated student
     * @throws SQLException If database operation fails
     */
    public static Student updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET name=?, email=?, course=?, phone=?, address=? WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getCourse());
            pstmt.setString(4, student.getPhone());
            pstmt.setString(5, student.getAddress());
            pstmt.setInt(6, student.getId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                SISLogger.info("Student updated: " + student.getId() + " - " + student.getName());
                return getStudentById(student.getId());
            }
            
            throw new SQLException("Failed to update student, no rows affected");
        }
    }
    
    /**
     * Deletes a student by ID
     * 
     * @param studentId The ID of the student to delete
     * @return boolean True if deletion was successful
     * @throws SQLException If database operation fails
     */
    public static boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                SISLogger.info("Student deleted: " + studentId);
                return true;
            }
            
            return false;
        }
    }
    
    /**
     * Gets a student by ID
     * 
     * @param studentId The ID of the student
     * @return Student The student, or null if not found
     * @throws SQLException If database operation fails
     */
    public static Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractStudentFromResultSet(rs);
                }
                return null;
            }
        }
    }
    
    /**
     * Gets a student by email
     * 
     * @param email The email of the student
     * @return Student The student, or null if not found
     * @throws SQLException If database operation fails
     */
    public static Student getStudentByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM students WHERE email=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractStudentFromResultSet(rs);
                }
                return null;
            }
        }
    }
    
    /**
     * Gets all students
     * 
     * @return List<Student> List of all students
     * @throws SQLException If database operation fails
     */
    public static List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY name";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            List<Student> students = new ArrayList<>();
            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
            
            SISLogger.debug("Retrieved " + students.size() + " students");
            return students;
        }
    }
    
    /**
     * Searches for students by name (partial match)
     * 
     * @param name The name to search for
     * @return List<Student> List of matching students
     * @throws SQLException If database operation fails
     */
    public static List<Student> searchByName(String name) throws SQLException {
        String sql = "SELECT * FROM students WHERE name LIKE ? ORDER BY name";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + name + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(extractStudentFromResultSet(rs));
                }
                return students;
            }
        }
    }
    
    /**
     * Searches for students by course
     * 
     * @param course The course to search for
     * @return List<Student> List of students in the course
     * @throws SQLException If database operation fails
     */
    public static List<Student> searchByCourse(String course) throws SQLException {
        String sql = "SELECT * FROM students WHERE course LIKE ? ORDER BY name";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + course + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(extractStudentFromResultSet(rs));
                }
                return students;
            }
        }
    }
    
    /**
     * Gets the total count of students
     * 
     * @return int Total number of students
     * @throws SQLException If database operation fails
     */
    public static int getStudentCount() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM students";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            return 0;
        }
    }
    
    /**
     * Gets students grouped by course
     * 
     * @return List<Object[]> Array of [course, count] pairs
     * @throws SQLException If database operation fails
     */
    public static List<Object[]> getStudentsByCourse() throws SQLException {
        String sql = "SELECT course, COUNT(*) as count FROM students GROUP BY course ORDER BY count DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            List<Object[]> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Object[]{rs.getString("course"), rs.getInt("count")});
            }
            return results;
        }
    }
    
    /**
     * Authenticates a user
     * 
     * @param username The username
     * @param password The password (plain text)
     * @return String The user role ("ADMIN" or "STUDENT"), or null if not found
     * @throws SQLException If database operation fails
     */
    public static String authenticateUser(String username, String password) throws SQLException {
        String sql = "SELECT role FROM users WHERE username=? AND password=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    SISLogger.info("User authenticated: " + username);
                    return rs.getString("role");
                }
                return null;
            }
        }
    }
    
    /**
     * Checks if a user is an admin
     * 
     * @param username The username
     * @return boolean True if user is an admin
     * @throws SQLException If database operation fails
     */
    public static boolean isAdmin(String username) throws SQLException {
        String sql = "SELECT role FROM users WHERE username=? AND role='ADMIN'";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    /**
     * Checks if a student with given email exists
     * 
     * @param email The email to check
     * @return boolean True if email exists
     * @throws SQLException If database operation fails
     */
    public static boolean studentEmailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    /**
     * Extracts a Student object from a ResultSet
     * 
     * @param rs The ResultSet positioned at a student row
     * @return Student Extracted student object
     * @throws SQLException If extraction fails
     */
    private static Student extractStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        
        student.setId(rs.getInt("id"));
        student.setName(rs.getString("name"));
        student.setEmail(rs.getString("email"));
        student.setCourse(rs.getString("course"));
        student.setPhone(rs.getString("phone"));
        student.setAddress(rs.getString("address"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            student.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            student.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return student;
    }
    
    /**
     * Tests the database connection
     * 
     * @return boolean True if connection is valid
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            SISLogger.severe("Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Closes all connections in the pool
     */
    public static synchronized void shutdown() {
        for (Connection conn : connectionPool) {
            try {
                if (conn.isValid(5)) {
                    conn.close();
                }
            } catch (SQLException e) {
                SISLogger.warning("Error closing connection: " + e.getMessage());
            }
        }
        connectionPool.clear();
        initialized = false;
        SISLogger.info("Database connections closed");
    }
}

