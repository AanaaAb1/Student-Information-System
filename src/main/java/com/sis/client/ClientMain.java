package com.sis.client;

import com.sis.shared.StudentService;
import com.sis.utils.ConfigReader;
import com.sis.utils.SISLogger;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Client Main Class
 * Entry point for the Student Information System client.
 * Connects to the RMI registry and starts the client UI.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class ClientMain {
    
    // RMI registry host and port
    private static String RMI_HOST = "localhost";
    private static int RMI_PORT = 1099;
    
    // Service name for lookup
    private static final String SERVICE_NAME = StudentService.SERVICE_NAME;
    
    // Remote service reference
    private static StudentService studentService;
    
    // Current logged-in user
    private static String currentUser = null;
    private static String currentUserRole = null;
    
    /**
     * Main method - entry point for the client
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            // Initialize logging
            SISLogger.initialize();
            SISLogger.info("===========================================");
            SISLogger.info("Student Information System - Client Starting");
            SISLogger.info("===========================================");
            
            // Load configuration
            loadConfiguration();
            
            // Connect to RMI service
            connectToService();
            
            // Start the UI
            startUI();
            
        } catch (Exception e) {
            SISLogger.severe("Failed to start client: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Loads configuration from properties file
     */
    private static void loadConfiguration() throws IOException {
        SISLogger.info("Loading configuration...");
        
        try {
            ConfigReader.initialize("config/db.properties");
            
            RMI_HOST = ConfigReader.getRmiHost();
            RMI_PORT = ConfigReader.getRmiPort();
            
            SISLogger.info("Configuration loaded successfully");
            SISLogger.info("RMI Host: " + RMI_HOST);
            SISLogger.info("RMI Port: " + RMI_PORT);
            
        } catch (IOException e) {
            SISLogger.warning("Failed to load config file, using default settings: " + e.getMessage());
        }
    }
    
    /**
     * Connects to the RMI registry and looks up the StudentService
     */
    private static void connectToService() throws RemoteException, NotBoundException {
        SISLogger.info("Connecting to RMI registry at " + RMI_HOST + ":" + RMI_PORT + "...");
        
        try {
            // Get the RMI registry
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
            
            // Look up the service
            studentService = (StudentService) registry.lookup(SERVICE_NAME);
            
            SISLogger.info("Successfully connected to " + SERVICE_NAME);
            SISLogger.info("Client is ready to use");
            
        } catch (RemoteException e) {
            SISLogger.severe("Failed to connect to RMI registry: " + e.getMessage());
            throw new RemoteException("Cannot connect to server. Make sure the server is running.", e);
        } catch (NotBoundException e) {
            SISLogger.severe("Service not found in registry: " + SERVICE_NAME);
            throw new NotBoundException("Service '" + SERVICE_NAME + "' not found. Make sure the server is running.");
        }
    }
    
    /**
     * Starts the client UI
     */
    private static void startUI() {
        SISLogger.info("Starting client UI...");
        
        // Start with simple login frame
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                SimpleLoginFrame loginFrame = new SimpleLoginFrame();
                loginFrame.setVisible(true);
                System.out.println("Login frame should now be visible!");
            } catch (Exception e) {
                SISLogger.severe("Failed to start UI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Gets the remote student service
     * 
     * @return StudentService The remote service
     */
    public static StudentService getStudentService() {
        return studentService;
    }
    
    /**
     * Sets the remote student service
     * 
     * @param service The remote service
     */
    public static void setStudentService(StudentService service) {
        studentService = service;
    }
    
    /**
     * Gets the current logged-in user
     * 
     * @return String The username, or null if not logged in
     */
    public static String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Sets the current logged-in user
     * 
     * @param user The username
     */
    public static void setCurrentUser(String user) {
        currentUser = user;
        SISLogger.info("User logged in: " + user);
    }
    
    /**
     * Gets the current user role
     * 
     * @return String The role, or null if not logged in
     */
    public static String getCurrentUserRole() {
        return currentUserRole;
    }
    
    /**
     * Sets the current user role
     * 
     * @param role The user role
     */
    public static void setCurrentUserRole(String role) {
        currentUserRole = role;
    }
    
    /**
     * Checks if the current user is an admin
     * 
     * @return boolean True if user is an admin
     */
    public static boolean isAdmin() {
        return "ADMIN".equals(currentUserRole);
    }
    
    /**
     * Checks if a user is logged in
     * 
     * @return boolean True if logged in
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Logs out the current user
     */
    public static void logout() {
        SISLogger.info("User logged out: " + currentUser);
        currentUser = null;
        currentUserRole = null;
    }
    
    /**
     * Reconnects to the RMI service
     * Useful for reconnecting after connection loss
     */
    public static void reconnect() throws RemoteException, NotBoundException {
        SISLogger.info("Reconnecting to RMI service...");
        connectToService();
    }
    
    /**
     * Tests if the connection to the server is still alive
     * 
     * @return boolean True if connection is alive
     */
    public static boolean isConnected() {
        if (studentService == null) {
            return false;
        }
        
        try {
            // Try to get student count as a connection test
            studentService.getStudentCount();
            return true;
        } catch (RemoteException e) {
            SISLogger.warning("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}

