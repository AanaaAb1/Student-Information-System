package com.sis.server;

import com.sis.shared.StudentService;
import com.sis.shared.Exceptions.DatabaseException;
import com.sis.utils.ConfigReader;
import com.sis.utils.SISLogger;

import java.io.IOException;
import java.net.InetAddress;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;

/**
 * Server Main Class
 * Entry point for the Student Information System server.
 * Initializes the RMI registry and binds the StudentService implementation.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class ServerMain {
    
    // RMI Registry port
    private static final int RMI_PORT = 1099;
    
    // Service name for RMI binding
    private static final String SERVICE_NAME = StudentService.SERVICE_NAME;
    
    private static Registry registry;
    private static StudentServiceImpl studentServiceImpl;
    
    /**
     * Main method - entry point for the server
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            // Load configuration first
            loadConfiguration();
            
            // Initialize logging after configuration is loaded
            SISLogger.initialize();
            SISLogger.info("===========================================");
            SISLogger.info("Student Information System - Server Starting");
            SISLogger.info("===========================================");
            
            // Initialize database
            initializeDatabase();
            
            // Start RMI registry and bind service
            startRMIService();
            
            // Log server startup information
            logServerInfo();
            
            // Add shutdown hook
            addShutdownHook();
            
            SISLogger.info("Server is ready and waiting for client connections...");
            SISLogger.info("Press Ctrl+C to shutdown the server");
            
        } catch (Exception e) {
            SISLogger.severe("Failed to start server: " + e.getMessage());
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
            SISLogger.info("Configuration loaded successfully");
            SISLogger.debug("Database URL: " + ConfigReader.getDatabaseUrl());
        } catch (IOException e) {
            SISLogger.warning("Failed to load config file, using default settings: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Initializes the database connection and schema
     */
    private static void initializeDatabase() throws SQLException, DatabaseException {
        SISLogger.info("Initializing database connection...");
        
        try {
            Database.initialize();
            
            // Verify database connection
            if (Database.testConnection()) {
                SISLogger.info("Database connection established successfully");
            } else {
                throw new RuntimeException("Database connection test failed");
            }
            
            // Initialize schema
            SISLogger.info("Initializing database schema...");
            Database.initializeSchema();
            SISLogger.info("Database schema initialized");
            
        } catch (IOException e) {
            SISLogger.severe("Failed to initialize database: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    /**
     * Starts the RMI registry and binds the student service
     */
    private static void startRMIService() throws RemoteException, AlreadyBoundException {
        SISLogger.info("Starting RMI registry on port " + RMI_PORT + "...");
        
        try {
            // Create RMI registry on the specified port
            registry = LocateRegistry.createRegistry(RMI_PORT);
            SISLogger.info("RMI registry created on port " + RMI_PORT);
            
        } catch (RemoteException e) {
            // Registry might already exist, try to get existing registry
            SISLogger.warning("Failed to create registry, attempting to use existing: " + e.getMessage());
            registry = LocateRegistry.getRegistry(RMI_PORT);
        }
        
        // Create the service implementation
        SISLogger.info("Creating StudentService implementation...");
        studentServiceImpl = new StudentServiceImpl();
        
        // The object is already exported by UnicastRemoteObject constructor
        // No need to export it again
        SISLogger.info("Remote object ready");
        
        // Bind the service to the registry
        SISLogger.info("Binding service as '" + SERVICE_NAME + "'...");
        registry.rebind(SERVICE_NAME, studentServiceImpl);
        
        SISLogger.info("Service bound successfully");
    }
    
    /**
     * Logs server information
     */
    private static void logServerInfo() {
        try {
            String hostName = InetAddress.getLocalHost().getHostName();
            String hostAddress = InetAddress.getLocalHost().getHostAddress();
            
            SISLogger.info("===========================================");
            SISLogger.info("Server Information:");
            SISLogger.info("  Hostname: " + hostName);
            SISLogger.info("  IP Address: " + hostAddress);
            SISLogger.info("  RMI Port: " + RMI_PORT);
            SISLogger.info("  Service Name: " + SERVICE_NAME);
            SISLogger.info("  Service URL: rmi://" + hostAddress + ":" + RMI_PORT + "/" + SERVICE_NAME);
            SISLogger.info("===========================================");
            
        } catch (Exception e) {
            SISLogger.warning("Failed to get server info: " + e.getMessage());
        }
    }
    
    /**
     * Adds a shutdown hook for graceful shutdown
     */
    private static void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            SISLogger.info("Shutting down server...");
            
            try {
                // Unbind the service
                if (registry != null) {
                    registry.unbind(SERVICE_NAME);
                    SISLogger.info("Service unbound from registry");
                }
                
                // Shutdown database connections
                Database.shutdown();
                SISLogger.info("Database connections closed");
                
                // Export object
                if (studentServiceImpl != null) {
                    UnicastRemoteObject.unexportObject(studentServiceImpl, true);
                    SISLogger.info("Remote object unexported");
                }
                
                SISLogger.info("Server shutdown complete");
                SISLogger.info("===========================================");
                
            } catch (Exception e) {
                SISLogger.severe("Error during shutdown: " + e.getMessage());
            }
        }));
    }
}
