package com.javamsdt.maskme.logging;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.function.Supplier;

/**
 * Zero-overhead logging for MaskMe library.
 * Logs are disabled by default for production performance.
 */
public final class MaskMeLogger {
    
    private static volatile boolean enabled = false;
    private static volatile Level level = Level.INFO;
    
    static {
        // Auto-configure from system properties or environment
        configure();
    }
    
    private static void configure() {
        String enabledProp = System.getProperty("maskme.logging.enabled", 
                            System.getenv("MASKME_LOGGING_ENABLED"));
        String levelProp = System.getProperty("maskme.logging.level", 
                          System.getenv("MASKME_LOGGING_LEVEL"));
        
        if ("true".equalsIgnoreCase(enabledProp)) {
            enabled = true;
            if (levelProp != null) {
                try {
                    level = Level.parse(levelProp.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Fallback to INFO if invalid level
                    level = Level.INFO;
                }
            }
        }
    }
    
    private final Logger logger;
    
    private MaskMeLogger(String name) {
        this.logger = Logger.getLogger(name);
    }
    
    /**
     * Enable library logging with specified level.
     * Call once at application startup: MaskMeLogger.enable(Level.DEBUG)
     */
    public static void enable(Level logLevel) {
        level = logLevel;
        enabled = true;
    }
    
    /**
     * Disable all library logging (default state).
     */
    public static void disable() {
        enabled = false;
    }
    
    /**
     * Get logger for a class. Use static import for cleaner code.
     */
    public static MaskMeLogger getLogger(Class<?> clazz) {
        return new MaskMeLogger(clazz.getName());
    }
    
    // Zero-cost logging methods using suppliers for lazy evaluation
    public void debug(Supplier<String> message) {
        if (enabled && level.intValue() <= Level.FINE.intValue()) {
            logger.fine(message.get());
        }
    }
    
    public void info(Supplier<String> message) {
        if (enabled && level.intValue() <= Level.INFO.intValue()) {
            logger.info(message.get());
        }
    }
    
    public void warn(Supplier<String> message) {
        if (enabled && level.intValue() <= Level.WARNING.intValue()) {
            logger.warning(message.get());
        }
    }
    
    public void error(Supplier<String> message) {
        if (enabled && level.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(message.get());
        }
    }
    
    // Convenience methods for simple strings (still zero-cost when disabled)
    public void debug(String message) {
        if (enabled && level.intValue() <= Level.FINE.intValue()) {
            logger.fine(message);
        }
    }
    
    public void info(String message) {
        if (enabled && level.intValue() <= Level.INFO.intValue()) {
            logger.info(message);
        }
    }
    
    public void warn(String message) {
        if (enabled && level.intValue() <= Level.WARNING.intValue()) {
            logger.warning(message);
        }
    }
    
    public void error(String message) {
        if (enabled && level.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(message);
        }
    }
}