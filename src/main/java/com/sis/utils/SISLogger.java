package com.sis.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Logger Utility Class
 * Provides centralized logging functionality for the application.
 * Supports both console and file logging with configurable log levels.
 * 
 * Features:
 * - Configurable log levels (INFO, WARNING, SEVERE, etc.)
 * - Automatic log file rotation (when file size exceeds limit)
 * - Custom log format with timestamp
 * - Thread-safe logging operations
 * 
 * @author SIS Development Team
 * @version 1.0.0
 */
public class SISLogger {
    
    private static final java.util.logging.Logger globalLogger = java.util.logging.Logger.getLogger(SISLogger.class.getName());
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = "sis.log";
    private static final long MAX_LOG_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final int MAX_LOG_FILES = 5;
    
    private static java.util.logging.Logger logger;
    private static boolean initialized = false;
    
    /**
     * Private constructor to prevent instantiation
     */
    private SISLogger() {
        throw new IllegalStateException("Utility class cannot be instantiated");
    }
    
    /**
     * Initializes the logger with default settings
     * Creates logs directory and log file if they don't exist
     */
    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        
        try {
            // Create logs directory
            Path logDir = Paths.get(LOG_DIR);
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }
            
            // Configure the logger
            logger = java.util.logging.Logger.getLogger("SIS");
            logger.setUseParentHandlers(false);
            
            // Clear existing handlers
            for (Handler handler : logger.getHandlers()) {
                logger.removeHandler(handler);
            }
            
            // Create console handler
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new CustomFormatter());
            consoleHandler.setLevel(Level.INFO);
            logger.addHandler(consoleHandler);
            
            // Create file handler
            Path logFilePath = logDir.resolve(LOG_FILE);
            FileHandler fileHandler = new FileHandler(
                    logFilePath.toString(),
                    MAX_LOG_SIZE,
                    MAX_LOG_FILES,
                    true  // append to existing file
            );
            fileHandler.setFormatter(new CustomFormatter());
            fileHandler.setLevel(Level.ALL);
            logger.addHandler(fileHandler);
            
            // Set log level
            String levelStr;
            try {
                levelStr = ConfigReader.getString("logging.level", "INFO");
            } catch (IllegalStateException e) {
                // ConfigReader not initialized, use default
                levelStr = "INFO";
            }
            Level level = parseLevel(levelStr);
            logger.setLevel(level);
            
            initialized = true;
            info("Logger initialized successfully");
            
        } catch (IOException e) {
            globalLogger.severe("Failed to initialize logger: " + e.getMessage());
            // Fall back to using the global logger
            logger = globalLogger;
        }
    }
    
    /**
     * Initializes the logger with a custom log file
     * 
     * @param logFileName Custom log file name
     */
    public static synchronized void initialize(String logFileName) {
        if (initialized) {
            return;
        }
        
        try {
            // Create logs directory
            Path logDir = Paths.get(LOG_DIR);
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }
            
            // Configure the logger
            logger = java.util.logging.Logger.getLogger("SIS");
            logger.setUseParentHandlers(false);
            
            // Clear existing handlers
            for (Handler handler : logger.getHandlers()) {
                logger.removeHandler(handler);
            }
            
            // Create console handler
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new CustomFormatter());
            consoleHandler.setLevel(Level.INFO);
            logger.addHandler(consoleHandler);
            
            // Create file handler with custom name
            Path logFilePath = logDir.resolve(logFileName);
            FileHandler fileHandler = new FileHandler(
                    logFilePath.toString(),
                    MAX_LOG_SIZE,
                    MAX_LOG_FILES,
                    true
            );
            fileHandler.setFormatter(new CustomFormatter());
            fileHandler.setLevel(Level.ALL);
            logger.addHandler(fileHandler);
            
            // Set log level
            String levelStr;
            try {
                levelStr = ConfigReader.getString("logging.level", "INFO");
            } catch (IllegalStateException e) {
                // ConfigReader not initialized, use default
                levelStr = "INFO";
            }
            Level level = parseLevel(levelStr);
            logger.setLevel(level);
            
            initialized = true;
            info("Logger initialized with custom file: " + logFileName);
            
        } catch (IOException e) {
            globalLogger.severe("Failed to initialize logger: " + e.getMessage());
            logger = globalLogger;
        }
    }
    
    /**
     * Logs an info message
     * 
     * @param message The message to log
     */
    public static void info(String message) {
        ensureInitialized();
        logger.info(message);
    }
    
    /**
     * Logs a warning message
     * 
     * @param message The message to log
     */
    public static void warning(String message) {
        ensureInitialized();
        logger.warning(message);
    }
    
    /**
     * Logs a severe error message
     * 
     * @param message The message to log
     */
    public static void severe(String message) {
        ensureInitialized();
        logger.severe(message);
    }
    
    /**
     * Logs a debug message
     * 
     * @param message The message to log
     */
    public static void debug(String message) {
        ensureInitialized();
        logger.fine(message);
    }
    
    /**
     * Logs a debug message with an exception
     * 
     * @param message The message to log
     * @param throwable The exception to log
     */
    public static void debug(String message, Throwable throwable) {
        ensureInitialized();
        logger.log(Level.FINE, message, throwable);
    }
    
    /**
     * Logs an info message with an exception
     * 
     * @param message The message to log
     * @param throwable The exception to log
     */
    public static void info(String message, Throwable throwable) {
        ensureInitialized();
        logger.log(Level.INFO, message, throwable);
    }
    
    /**
     * Logs a warning message with an exception
     * 
     * @param message The message to log
     * @param throwable The exception to log
     */
    public static void warning(String message, Throwable throwable) {
        ensureInitialized();
        logger.log(Level.WARNING, message, throwable);
    }
    
    /**
     * Logs a severe error message with an exception
     * 
     * @param message The message to log
     * @param throwable The exception to log
     */
    public static void severe(String message, Throwable throwable) {
        ensureInitialized();
        logger.log(Level.SEVERE, message, throwable);
    }
    
    /**
     * Logs method entry
     * 
     * @param methodName The method name
     */
    public static void entering(String className, String methodName) {
        ensureInitialized();
        logger.entering(className, methodName);
    }
    
    /**
     * Logs method exit
     * 
     * @param methodName The method name
     * @param result The return value
     */
    public static void exiting(String className, String methodName, Object result) {
        ensureInitialized();
        logger.exiting(className, methodName, result);
    }
    
    /**
     * Gets the underlying Java logger
     * 
     * @return java.util.logging.Logger The logger instance
     */
    public static java.util.logging.Logger getLogger() {
        ensureInitialized();
        return logger;
    }
    
    /**
     * Sets the log level
     * 
     * @param level The log level
     */
    public static void setLevel(Level level) {
        ensureInitialized();
        logger.setLevel(level);
    }
    
    /**
     * Gets the current log level
     * 
     * @return Level The current log level
     */
    public static Level getLevel() {
        ensureInitialized();
        return logger.getLevel();
    }
    
    /**
     * Ensures the logger is initialized
     */
    private static void ensureInitialized() {
        if (!initialized) {
            initialize();
        }
    }
    
    /**
     * Parses a string to a Level
     * 
     * @param levelStr The level string
     * @return Level The parsed level
     */
    private static Level parseLevel(String levelStr) {
        try {
            return Level.parse(levelStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Level.INFO;
        }
    }
    
    /**
     * Custom log formatter
     * Formats log messages with timestamp, level, and message
     */
    private static class CustomFormatter extends Formatter {
        private static final SimpleDateFormat dateFormat = 
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        
        @Override
        public String format(LogRecord record) {
            StringBuilder sb = new StringBuilder();
            
            // Timestamp
            sb.append("[").append(dateFormat.format(new Date(record.getMillis()))).append("] ");
            
            // Log level
            sb.append("[").append(record.getLevel().getName()).append("] ");
            
            // Logger name (shortened)
            String loggerName = record.getLoggerName();
            if (loggerName != null) {
                String shortName = loggerName.substring(loggerName.lastIndexOf('.') + 1);
                sb.append("[").append(shortName).append("] ");
            }
            
            // Message
            sb.append(formatMessage(record));
            
            // Throwable
            if (record.getThrown() != null) {
                sb.append(System.lineSeparator());
                sb.append("Exception: ").append(record.getThrown());
            }
            
            sb.append(System.lineSeparator());
            
            return sb.toString();
        }
    }
    
    /**
     * Utility method to get a logger for a specific class
     * 
     * @param clazz The class to get logger for
     * @return Logger instance for the class
     */
    public static java.util.logging.Logger getLoggerForClass(Class<?> clazz) {
        return java.util.logging.Logger.getLogger(clazz.getName());
    }
}

