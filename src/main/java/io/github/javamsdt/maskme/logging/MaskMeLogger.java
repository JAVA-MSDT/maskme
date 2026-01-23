package io.github.javamsdt.maskme.logging;

import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Zero-overhead logging wrapper for MaskMe library.
 * Integrates with application's logging system without imposing formats.
 *
 * <p>This logger follows the "library logging best practices":
 * 1. Uses java.util.logging (standard Java)
 * 2. Respects application's logging configuration
 * 3. Doesn't add handlers or change formatting
 * 4. Only controls whether messages are logged at all
 *
 * <p>Configuration methods:
 * 1. System properties: -Dmaskme.logging.enabled=true -Dmaskme.logging.level=DEBUG
 * 2. Environment variables: MASKME_LOGGING_ENABLED=true, MASKME_LOGGING_LEVEL=DEBUG
 * 3. Programmatically: MaskMeLogger.enable(Level.FINE);
 */
public final class MaskMeLogger {

    private static volatile boolean enabled = false;
    private static volatile Level currentLevel = Level.INFO;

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
                currentLevel = parseLevel(levelProp);
            }
        }
    }

    private static Level parseLevel(String level) {
        if (level == null) return Level.INFO;
        return switch (level.toUpperCase()) {
            case "ERROR", "SEVERE" -> Level.SEVERE;
            case "WARN", "WARNING" -> Level.WARNING;
            case "DEBUG", "FINE" -> Level.FINE;  // Map DEBUG to FINE
            default -> Level.INFO;
        };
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
        enabled = true;
        currentLevel = (logLevel != null) ? logLevel : Level.INFO;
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

    // ==================== Logging Methods ====================

    /**
     * Logs a DEBUG message if library logging is enabled at DEBUG level.
     * The message will be formatted by the APPLICATION'S logging system.
     */
    public void debug(String message) {
        if (isDebugEnabled()) {
            logger.info("[DEBUGGING] " + message);
        }
    }

    public void debug(Supplier<String> messageSupplier) {
        if (isDebugEnabled()) {
            logger.info("[DEBUGGING] " + messageSupplier.get());
        }
    }

    public void info(String message) {
        if (isInfoEnabled()) {
            logger.info(message);
        }
    }

    public void info(Supplier<String> messageSupplier) {
        if (isInfoEnabled()) {
            logger.info(messageSupplier.get());
        }
    }

    public void warn(String message) {
        if (isWarnEnabled()) {
            logger.warning(message);
        }
    }

    public void warn(Supplier<String> messageSupplier) {
        if (isWarnEnabled()) {
            logger.warning(messageSupplier.get());
        }
    }

    public void error(String message) {
        if (isErrorEnabled()) {
            logger.severe(message);
        }
    }

    public void error(Supplier<String> messageSupplier) {
        if (isErrorEnabled()) {
            logger.severe(messageSupplier.get());
        }
    }

    // ==================== Utility Methods ====================

    public boolean isDebugEnabled() {
        return enabled && currentLevel.intValue() <= Level.FINE.intValue();
    }

    public boolean isInfoEnabled() {
        return enabled && currentLevel.intValue() <= Level.INFO.intValue();
    }

    public boolean isWarnEnabled() {
        return enabled && currentLevel.intValue() <= Level.WARNING.intValue();
    }

    public boolean isErrorEnabled() {
        return enabled && currentLevel.intValue() <= Level.SEVERE.intValue();
    }
}