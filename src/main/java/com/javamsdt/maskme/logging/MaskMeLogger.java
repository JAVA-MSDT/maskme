package com.javamsdt.maskme.logging;

import java.util.function.Supplier;
import java.util.logging.*;

/**
 * Zero-overhead logging wrapper for MaskMe library internal logging.
 * Framework-agnostic with minimal performance impact.
 *
 * <p>This logger is designed for INTERNAL library use only. Users can enable
 * library debugging via system properties, environment variables, or programmatically.
 *
 * <p>Configuration methods:
 * 1. System properties: -Dmaskme.logging.enabled=true -Dmaskme.logging.level=DEBUG
 * 2. Environment variables: MASKME_LOGGING_ENABLED=true, MASKME_LOGGING_LEVEL=DEBUG
 * 3. Programmatically: MaskMeLogger.enable(Level.FINE);
 *
 * <p>Usage inside library:
 * <pre>{@code
 * public class MyLibraryClass {
 *     private static final MaskMeLogger logger = MaskMeLogger.getLogger(MyLibraryClass.class);
 *
 *     public void someMethod() {
 *         logger.debug("Debug message"); // Only shown if enabled=FINE
 *         logger.info("Info message");   // Only shown if enabled=INFO or FINE
 *     }
 * }
 * }</pre>
 */
public final class MaskMeLogger {

    /** Flag indicating whether logging is globally enabled. */
    private static volatile boolean enabled = false;

    /** Current global logging level. */
    private static volatile Level currentLevel = Level.INFO;

    /** Flag to track if root logger is configured */
    private static volatile boolean rootConfigured = false;

    static {
        configureFromEnvironment();
    }

    /**
     * Configures logging from environment or system properties.
     * Called automatically when class is loaded.
     */
    private static void configureFromEnvironment() {
        String enabledProp = System.getProperty("maskme.logging.enabled",
                System.getenv("MASKME_LOGGING_ENABLED"));
        String levelProp = System.getProperty("maskme.logging.level",
                System.getenv("MASKME_LOGGING_LEVEL"));

        if ("true".equalsIgnoreCase(enabledProp)) {
            enabled = true;
            if (levelProp != null) {
                currentLevel = parseLevel(levelProp);
            }
            configureRootLoggerOnce();
        }
    }

    /**
     * Configures the root logger once. Ensures FINE messages reach console.
     */
    private static synchronized void configureRootLoggerOnce() {
        if (rootConfigured) {
            return;
        }

        Logger rootLogger = Logger.getLogger("");

        // Set root logger to ALL to allow all messages through
        rootLogger.setLevel(Level.ALL);

        // Configure all existing console handlers
        boolean hasConsoleHandler = false;
        for (Handler handler : rootLogger.getHandlers()) {
            if (handler instanceof ConsoleHandler) {
                handler.setLevel(currentLevel);
                hasConsoleHandler = true;
            }
        }

        // If no console handler, add one
        if (!hasConsoleHandler) {
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(currentLevel);
            consoleHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(consoleHandler);
        }

        rootConfigured = true;
    }

    /**
     * Parses level string to Level enum.
     */
    private static Level parseLevel(String level) {
        if (level == null) return Level.INFO;
        return switch (level.toUpperCase()) {
            case "ERROR", "SEVERE" -> Level.SEVERE;
            case "WARN", "WARNING" -> Level.WARNING;
            case "DEBUG", "FINE" -> Level.FINE;
            default -> Level.INFO;
        };
    }

    /** The underlying Java logger instance. */
    private final Logger logger;

    /**
     * Creates a new logger. This constructor is called when static loggers
     * are initialized in library classes.
     */
    private MaskMeLogger(String name) {
        this.logger = Logger.getLogger(name);

        // Set logger level to ALL so it passes all messages
        this.logger.setLevel(Level.ALL);

        // Use parent handlers to avoid duplicates
        this.logger.setUseParentHandlers(true);

        // Remove any existing handlers from this logger
        removeAllHandlers(this.logger);
    }

    /**
     * Removes all handlers from a logger.
     */
    private static void removeAllHandlers(Logger logger) {
        Handler[] handlers = logger.getHandlers();
        for (Handler handler : handlers) {
            logger.removeHandler(handler);
        }
    }

    /**
     * Gets a logger for a class. Use as:
     * {@code private static final MaskMeLogger logger = MaskMeLogger.getLogger(MyClass.class);}
     */
    public static MaskMeLogger getLogger(Class<?> clazz) {
        return new MaskMeLogger(clazz.getName());
    }

    /**
     * Programmatically enables logging with the specified level.
     * Users should call this BEFORE using any library classes for best results.
     *
     * @param logLevel the desired logging level (use Level.FINE for debug)
     */
    public static void enable(Level logLevel) {
        enabled = true;
        currentLevel = logLevel != null ? logLevel : Level.INFO;
        rootConfigured = false; // Force reconfiguration
        configureRootLoggerOnce();

        // Also update any existing loggers in the library package
        updateLibraryLoggers();
    }

    /**
     * Updates all existing loggers in the com.javamsdt.maskme package.
     * This ensures loggers created before enable() still work.
     */
    private static void updateLibraryLoggers() {
        java.util.Enumeration<String> loggerNames = LogManager.getLogManager().getLoggerNames();
        while (loggerNames.hasMoreElements()) {
            String name = loggerNames.nextElement();
            if (name.startsWith("com.javamsdt.maskme")) {
                Logger logger = Logger.getLogger(name);
                if (logger != null) {
                    logger.setLevel(Level.ALL);
                    logger.setUseParentHandlers(true);
                    removeAllHandlers(logger);
                }
            }
        }
    }

    /**
     * Programmatically disables all logging.
     */
    public static void disable() {
        enabled = false;
    }

    /**
     * Checks if logging is currently enabled.
     *
     * @return true if logging is enabled
     */
    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Gets the current logging level.
     *
     * @return the current logging level
     */
    public static Level getCurrentLevel() {
        return currentLevel;
    }

    // ==================== Logging Methods ====================

    /**
     * DEBUG level logging. Only shown if logging is enabled at FINE/DEBUG level.
     *
     * @param message the message to log
     */
    public void debug(String message) {
        if (enabled && currentLevel.intValue() <= Level.FINE.intValue()) {
            logger.fine(message);
        }
    }

    /**
     * DEBUG level with supplier for expensive message construction.
     * The supplier is only called if debug logging is enabled.
     *
     * @param messageSupplier supplier that provides the message
     */
    public void debug(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.FINE.intValue()) {
            logger.fine(messageSupplier.get());
        }
    }

    /**
     * INFO level logging.
     *
     * @param message the message to log
     */
    public void info(String message) {
        if (enabled && currentLevel.intValue() <= Level.INFO.intValue()) {
            logger.info(message);
        }
    }

    /**
     * INFO level with supplier.
     *
     * @param messageSupplier supplier that provides the message
     */
    public void info(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.INFO.intValue()) {
            logger.info(messageSupplier.get());
        }
    }

    /**
     * WARN level logging.
     *
     * @param message the message to log
     */
    public void warn(String message) {
        if (enabled && currentLevel.intValue() <= Level.WARNING.intValue()) {
            logger.warning(message);
        }
    }

    /**
     * WARN level with supplier.
     *
     * @param messageSupplier supplier that provides the message
     */
    public void warn(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.WARNING.intValue()) {
            logger.warning(messageSupplier.get());
        }
    }

    /**
     * ERROR level logging.
     *
     * @param message the message to log
     */
    public void error(String message) {
        if (enabled && currentLevel.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(message);
        }
    }

    /**
     * ERROR level with supplier.
     *
     * @param messageSupplier supplier that provides the message
     */
    public void error(Supplier<String> messageSupplier) {
        if (enabled && currentLevel.intValue() <= Level.SEVERE.intValue()) {
            logger.severe(messageSupplier.get());
        }
    }

    // ==================== Utility Methods ====================

    /**
     * Checks if debug logging is enabled. Useful for expensive operations.
     *
     * @return true if debug logging is enabled
     */
    public boolean isDebugEnabled() {
        return enabled && currentLevel.intValue() <= Level.FINE.intValue();
    }

    /**
     * Checks if info logging is enabled.
     *
     * @return true if info logging is enabled
     */
    public boolean isInfoEnabled() {
        return enabled && currentLevel.intValue() <= Level.INFO.intValue();
    }

    /**
     * Checks if warn logging is enabled.
     *
     * @return true if warn logging is enabled
     */
    public boolean isWarnEnabled() {
        return enabled && currentLevel.intValue() <= Level.WARNING.intValue();
    }

    /**
     * Checks if error logging is enabled.
     *
     * @return true if error logging is enabled
     */
    public boolean isErrorEnabled() {
        return enabled && currentLevel.intValue() <= Level.SEVERE.intValue();
    }

    /**
     * Sets a custom formatter for console output.
     *
     * @param formatter the formatter to use
     */
    public static void setFormatter(Formatter formatter) {
        Logger rootLogger = Logger.getLogger("");
        for (Handler handler : rootLogger.getHandlers()) {
            if (handler instanceof ConsoleHandler) {
                handler.setFormatter(formatter);
            }
        }
    }
}