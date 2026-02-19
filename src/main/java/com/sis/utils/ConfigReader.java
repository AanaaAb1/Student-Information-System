package com.sis.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuration Reader Utility
 * Reads configuration from properties files and supports environment variable overrides.
 * Provides a centralized way to access application configuration.
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class ConfigReader {
    
    private static Properties properties;
    private static String configPath;
    
    /**
     * Private constructor to prevent instantiation
     */
    private ConfigReader() {
        throw new IllegalStateException("Utility class cannot be instantiated");
    }
    
    /**
     * Initializes the configuration reader with a properties file
     * 
     * @param configFilePath Path to the configuration file
     * @throws IOException If the file cannot be read
     */
    public static void initialize(String configFilePath) throws IOException {
        configPath = configFilePath;
        properties = new Properties();
        
        Path path = Paths.get(configFilePath);
        if (!Files.exists(path)) {
            throw new IOException("Configuration file not found: " + configFilePath);
        }
        
        try (InputStream input = new FileInputStream(path.toFile())) {
            properties.load(input);
        }
    }
    
    /**
     * Initializes with default configuration file
     * Looks for 'config/db.properties' in the current directory
     * 
     * @throws IOException If the default file cannot be read
     */
    public static void initialize() throws IOException {
        initialize("config/db.properties");
    }
    
    /**
     * Gets a string property value
     * 
     * @param key The property key
     * @return String The property value, or null if not found
     */
    public static String getString(String key) {
        if (properties == null) {
            throw new IllegalStateException("ConfigReader not initialized. Call initialize() first.");
        }
        
        // First check environment variable
        String envValue = System.getenv(key.toUpperCase().replace(".", "_"));
        if (envValue != null && !envValue.isEmpty()) {
            return envValue;
        }
        
        return properties.getProperty(key);
    }
    
    /**
     * Gets a string property value with a default
     * 
     * @param key The property key
     * @param defaultValue Default value if key not found
     * @return String The property value or default
     */
    public static String getString(String key, String defaultValue) {
        String value = getString(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Gets an integer property value
     * 
     * @param key The property key
     * @return int The property value
     * @throws NumberFormatException If the value is not a valid integer
     */
    public static int getInt(String key) {
        String value = getString(key);
        if (value == null) {
            throw new NumberFormatException("Property not found: " + key);
        }
        return Integer.parseInt(value.trim());
    }
    
    /**
     * Gets an integer property value with a default
     * 
     * @param key The property key
     * @param defaultValue Default value if key not found
     * @return int The property value or default
     */
    public static int getInt(String key, int defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets a long property value
     * 
     * @param key The property key
     * @return long The property value
     * @throws NumberFormatException If the value is not a valid long
     */
    public static long getLong(String key) {
        String value = getString(key);
        if (value == null) {
            throw new NumberFormatException("Property not found: " + key);
        }
        return Long.parseLong(value.trim());
    }
    
    /**
     * Gets a long property value with a default
     * 
     * @param key The property key
     * @param defaultValue Default value if key not found
     * @return long The property value or default
     */
    public static long getLong(String key, long defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets a boolean property value
     * 
     * @param key The property key
     * @return boolean The property value
     */
    public static boolean getBoolean(String key) {
        String value = getString(key);
        if (value == null) {
            return false;
        }
        return Boolean.parseBoolean(value.trim());
    }
    
    /**
     * Gets a boolean property value with a default
     * 
     * @param key The property key
     * @param defaultValue Default value if key not found
     * @return boolean The property value or default
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets a double property value
     * 
     * @param key The property key
     * @return double The property value
     * @throws NumberFormatException If the value is not a valid double
     */
    public static double getDouble(String key) {
        String value = getString(key);
        if (value == null) {
            throw new NumberFormatException("Property not found: " + key);
        }
        return Double.parseDouble(value.trim());
    }
    
    /**
     * Gets a double property value with a default
     * 
     * @param key The property key
     * @param defaultValue Default value if key not found
     * @return double The property value or default
     */
    public static double getDouble(String key, double defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets the database URL
     * 
     * @return String Database URL
     */
    public static String getDatabaseUrl() {
        return getString("db.url");
    }
    
    /**
     * Gets the database username
     * 
     * @return String Database username
     */
    public static String getDatabaseUsername() {
        return getString("db.username");
    }
    
    /**
     * Gets the database password
     * 
     * @return String Database password
     */
    public static String getDatabasePassword() {
        return getString("db.password");
    }
    
    /**
     * Gets the RMI host
     * 
     * @return String RMI host
     */
    public static String getRmiHost() {
        return getString("rmi.host", "localhost");
    }
    
    /**
     * Gets the RMI port
     * 
     * @return int RMI port
     */
    public static int getRmiPort() {
        return getInt("rmi.port", 1099);
    }
    
    /**
     * Gets the RMI service name
     * 
     * @return String RMI service name
     */
    public static String getRmiServiceName() {
        return getString("rmi.service.name", "StudentService");
    }
    
    /**
     * Checks if a property exists
     * 
     * @param key The property key
     * @return boolean True if property exists
     */
    public static boolean hasProperty(String key) {
        if (properties == null) {
            throw new IllegalStateException("ConfigReader not initialized. Call initialize() first.");
        }
        return properties.containsKey(key);
    }
    
    /**
     * Reloads configuration from file
     * 
     * @throws IOException If the file cannot be read
     */
    public static void reload() throws IOException {
        if (configPath != null) {
            initialize(configPath);
        } else {
            initialize();
        }
    }
    
    /**
     * Clears the configuration
     */
    public static void clear() {
        properties = null;
        configPath = null;
    }
    
    /**
     * Gets all properties as a copy
     * 
     * @return Properties Copy of all properties
     */
    public static Properties getAllProperties() {
        if (properties == null) {
            throw new IllegalStateException("ConfigReader not initialized. Call initialize() first.");
        }
        return new Properties(properties);
    }
    
    /**
     * Prints all configuration (masking sensitive data)
     * Useful for debugging
     */
    public static void printConfig() {
        if (properties == null) {
            System.out.println("Configuration not initialized");
            return;
        }
        
        System.out.println("=== Configuration ===");
        properties.forEach((key, value) -> {
            String keyStr = key.toString();
            String valueStr = value.toString();
            
            // Mask sensitive values
            if (keyStr.toLowerCase().contains("password") || 
                keyStr.toLowerCase().contains("secret")) {
                valueStr = "********";
            }
            
            System.out.println(keyStr + " = " + valueStr);
        });
        System.out.println("====================");
    }
}

