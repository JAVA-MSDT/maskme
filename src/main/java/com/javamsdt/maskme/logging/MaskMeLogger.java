package com.javamsdt.maskme.logging;

import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Zero-overhead logging for MaskMe library.
 * Framework-agnostic with minimal performance impact.
 * Uses Java's built-in logger with string parameters for zero-cost when disabled.
 */
public final class MaskMeLogger {
    
    private static volatile boolean enabled = false;
    private static volatile Level currentLevel = Level.INFO;
    
    static {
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
                currentLevel = parseLevel(levelProp);
            }
        }
    }
    
    private static Level parseLevel(String level) {
        if (level == null) return Level.INFO;
        return switch (level.toUpperCase()) {
            case "ERROR", "SEVERE" -> Level.SEVERE;
            case "WARN", "WARNING" -> Level.WARNING;
            case "INFO" -> Level.INFO;
            case "DEBUG", "FINE" -> Level.FINE;
            case "FINER" -> Level.FINER;
            case "FINEST" -> Level.FINEST;
            default -> Level.INFO;
        };
    }
    
    private final Logger logger;
    
    private MaskMeLogger(String name) {
        this.logger = Logger.getLogger(name);
    }
    
    public static void enable(Level logLevel) {
        currentLevel = logLevel != null ? logLevel : Level.INFO;
        enabled = true;
    }
    
    public static void disable() {
        enabled = false;
    }
    
    public static MaskMeLogger getLogger(Class<?> clazz) {
        return new MaskMeLogger(clazz.getName());
    }
    
    // Zero-cost string methods
    public void debug(String message) {
        System.out.println("Message debug enabled: " + enabled);
        System.out.println("Message debug currentLevel.intValue(): " + currentLevel.intValue());
        System.out.println("Message debug Level.FINE.intValue(): " + Level.FINE.intValue());
        if (enabled && currentLevel.intValue() <= Level.FINE.intValue()) {
            System.out.println("Message debug: " + message);
            logger.fine(message);
        }
    }
    
    public void info(String message) {
        if (enabled && currentLevel.intValue() <= Level.INFO.intValue()) {
            logger.info(message);
        }
    }
    
    public void warn(String message) {
        if (enabled && currentLevel.intValue() <= Level.WARNING.intValue()) {
            logger.warning(message);
        }
    }
    
    public void error(String message) {
        if (enabled && currentLevel.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(message);
        }
    }
    
    // Zero-cost supplier methods for expensive operations
    public void debug(Supplier<String> messageSupplier) {
        System.out.println("messageSupplier debug enabled: " + enabled);
        System.out.println("messageSupplier debug currentLevel.intValue(): " + currentLevel.intValue());
        System.out.println("messageSupplier debug Level.FINE.intValue(): " + Level.FINE.intValue());
        if (enabled && currentLevel.intValue() <= Level.FINE.intValue()) {
            System.out.println("messageSupplier debug: " + messageSupplier.get());
            logger.fine(messageSupplier.get());
        }
    }
    
    public void info(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.INFO.intValue()) {
            logger.info(messageSupplier.get());
        }
    }
    
    public void warn(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.WARNING.intValue()) {
            logger.warning(messageSupplier.get());
        }
    }
    
    public void error(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(messageSupplier.get());
        }
    }
}