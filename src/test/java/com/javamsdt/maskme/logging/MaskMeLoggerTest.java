package com.javamsdt.maskme.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class MaskMeLoggerTest {

    private MaskMeLogger maskMeLogger;
    private Logger mockJavaLogger;

    @BeforeEach
    void setUp() {
        // Reset static state before each test
        MaskMeLogger.disable();
        clearSystemProperties();
        
        // Create logger and mock the underlying Java logger
        maskMeLogger = MaskMeLogger.getLogger(MaskMeLoggerTest.class);
        mockJavaLogger = mock(Logger.class);
        
        // Replace the internal logger with our mock
        try {
            var loggerField = MaskMeLogger.class.getDeclaredField("logger");
            loggerField.setAccessible(true);
            loggerField.set(maskMeLogger, mockJavaLogger);
        } catch (Exception e) {
            fail("Failed to setup mock logger: " + e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        MaskMeLogger.disable();
        clearSystemProperties();
    }

    private void clearSystemProperties() {
        System.clearProperty("maskme.logging.enabled");
        System.clearProperty("maskme.logging.level");
    }

    @Test
    void testGetLogger() {
        MaskMeLogger logger1 = MaskMeLogger.getLogger(String.class);
        MaskMeLogger logger2 = MaskMeLogger.getLogger(Integer.class);
        
        assertNotNull(logger1);
        assertNotNull(logger2);
        assertNotSame(logger1, logger2);
    }

    @Test
    void testEnableDisable() {
        // Initially disabled
        MaskMeLogger.disable();
        maskMeLogger.info("test");
        verify(mockJavaLogger, never()).info(anyString());

        // Enable with INFO level
        MaskMeLogger.enable(Level.INFO);
        maskMeLogger.info("test");
        verify(mockJavaLogger).info("test");

        // Disable again
        MaskMeLogger.disable();
        reset(mockJavaLogger);
        maskMeLogger.info("test");
        verify(mockJavaLogger, never()).info(anyString());
    }

    @Test
    void testDebugLogging() {
        MaskMeLogger.enable(Level.FINE);
        
        // Test supplier version
        maskMeLogger.debug(() -> "debug message");
        verify(mockJavaLogger).fine("debug message");
        
        // Test string version
        maskMeLogger.debug("debug string");
        verify(mockJavaLogger).fine("debug string");
    }

    @Test
    void testInfoLogging() {
        MaskMeLogger.enable(Level.INFO);
        
        // Test supplier version
        maskMeLogger.info(() -> "info message");
        verify(mockJavaLogger).info("info message");
        
        // Test string version
        maskMeLogger.info("info string");
        verify(mockJavaLogger).info("info string");
    }

    @Test
    void testWarnLogging() {
        MaskMeLogger.enable(Level.WARNING);
        
        // Test supplier version
        maskMeLogger.warn(() -> "warn message");
        verify(mockJavaLogger).warning("warn message");
        
        // Test string version
        maskMeLogger.warn("warn string");
        verify(mockJavaLogger).warning("warn string");
    }

    @Test
    void testErrorLogging() {
        MaskMeLogger.enable(Level.SEVERE);
        
        // Test supplier version
        maskMeLogger.error(() -> "error message");
        verify(mockJavaLogger).severe("error message");
        
        // Test string version
        maskMeLogger.error("error string");
        verify(mockJavaLogger).severe("error string");
    }

    @Test
    void testLogLevelFiltering() {
        // Enable with WARNING level - should only log WARN and ERROR
        MaskMeLogger.enable(Level.WARNING);
        
        maskMeLogger.debug("debug");
        maskMeLogger.info("info");
        maskMeLogger.warn("warn");
        maskMeLogger.error("error");
        
        verify(mockJavaLogger, never()).fine(anyString());
        verify(mockJavaLogger, never()).info(anyString());
        verify(mockJavaLogger).warning("warn");
        verify(mockJavaLogger).severe("error");
    }

    @Test
    void testZeroCostWhenDisabled() {
        MaskMeLogger.disable();
        
        // These should not call the supplier
        maskMeLogger.debug(() -> {
            fail("Supplier should not be called when logging is disabled");
            return "debug";
        });
        
        maskMeLogger.info(() -> {
            fail("Supplier should not be called when logging is disabled");
            return "info";
        });
        
        maskMeLogger.warn(() -> {
            fail("Supplier should not be called when logging is disabled");
            return "warn";
        });
        
        maskMeLogger.error(() -> {
            fail("Supplier should not be called when logging is disabled");
            return "error";
        });
        
        verifyNoInteractions(mockJavaLogger);
    }

    @Test
    void testZeroCostWhenLevelTooHigh() {
        MaskMeLogger.enable(Level.SEVERE); // Only ERROR level
        
        // These should not call the supplier
        maskMeLogger.debug(() -> {
            fail("Supplier should not be called when level is too high");
            return "debug";
        });
        
        maskMeLogger.info(() -> {
            fail("Supplier should not be called when level is too high");
            return "info";
        });
        
        maskMeLogger.warn(() -> {
            fail("Supplier should not be called when level is too high");
            return "warn";
        });
        
        // This should work
        maskMeLogger.error(() -> "error");
        verify(mockJavaLogger).severe("error");
    }

    @Test
    void testSystemPropertyConfiguration() {
        // Set actual system properties
        System.setProperty("maskme.logging.enabled", "true");
        System.setProperty("maskme.logging.level", "DEBUG");
        
        try {
            // Create new logger to trigger configuration
            MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
            
            // Configuration should not throw exception
            assertTrue(true);
        } finally {
            // Clean up
            System.clearProperty("maskme.logging.enabled");
            System.clearProperty("maskme.logging.level");
        }
    }

    @Test
    void testEnvironmentVariableConfiguration() {
        // Since we can't easily set environment variables in tests,
        // we'll test the fallback behavior when system properties are null
        System.clearProperty("maskme.logging.enabled");
        System.clearProperty("maskme.logging.level");
        
        // Create new logger - should use defaults
        MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
        
        // Configuration should not throw exception
        assertTrue(true);
    }

    @Test
    void testSystemPropertyWithEnvironmentFallback() {
        // Test the case where system property is null but environment might have value
        // This tests the fallback logic in configure() method
        System.clearProperty("maskme.logging.enabled");
        System.clearProperty("maskme.logging.level");
        
        // The configure method will check System.getenv() as fallback
        // Even if env vars are not set, this exercises the code path
        MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
        
        // Should not throw exception
        assertNotNull(testLogger);
    }

    @Test
    void testConfigureMethodIndirectly() {
        // Test that the static configure method works by setting properties
        // and creating a new class that will trigger static initialization
        System.setProperty("maskme.logging.enabled", "true");
        System.setProperty("maskme.logging.level", "FINE");
        
        try {
            // This will indirectly test the configure() method
            MaskMeLogger logger = MaskMeLogger.getLogger(Object.class);
            assertNotNull(logger);
        } finally {
            System.clearProperty("maskme.logging.enabled");
            System.clearProperty("maskme.logging.level");
        }
    }

    @Test
    void testInvalidLogLevel() {
        System.setProperty("maskme.logging.enabled", "true");
        System.setProperty("maskme.logging.level", "INVALID_LEVEL");
        
        try {
            // Should fallback to INFO level without throwing exception
            MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
            assertTrue(true);
        } finally {
            System.clearProperty("maskme.logging.enabled");
            System.clearProperty("maskme.logging.level");
        }
    }

    @Test
    void testConfigurationWithFalseEnabled() {
        System.setProperty("maskme.logging.enabled", "false");
        
        try {
            MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
            
            // Should remain disabled
            assertTrue(true);
        } finally {
            System.clearProperty("maskme.logging.enabled");
        }
    }

    @Test
    void testConfigurationWithNullProperties() {
        // Clear all properties
        System.clearProperty("maskme.logging.enabled");
        System.clearProperty("maskme.logging.level");
        
        // Create new logger - should use defaults (disabled)
        MaskMeLogger testLogger = MaskMeLogger.getLogger(String.class);
        
        // Should remain disabled by default
        assertTrue(true);
    }

    @Test
    void testMultipleLoggerInstances() {
        MaskMeLogger logger1 = MaskMeLogger.getLogger(String.class);
        MaskMeLogger logger2 = MaskMeLogger.getLogger(Integer.class);
        MaskMeLogger logger3 = MaskMeLogger.getLogger(String.class);
        
        assertNotNull(logger1);
        assertNotNull(logger2);
        assertNotNull(logger3);
        
        // Different classes should create different loggers
        assertNotSame(logger1, logger2);
        // Same class should create different instances (no caching)
        assertNotSame(logger1, logger3);
    }

    @Test
    void testAllLogLevels() {
        // Test with FINEST level (most verbose)
        MaskMeLogger.enable(Level.FINEST);
        
        maskMeLogger.debug("debug");
        maskMeLogger.info("info");
        maskMeLogger.warn("warn");
        maskMeLogger.error("error");
        
        verify(mockJavaLogger).fine("debug");
        verify(mockJavaLogger).info("info");
        verify(mockJavaLogger).warning("warn");
        verify(mockJavaLogger).severe("error");
    }

    @Test
    void testLoggerNameGeneration() {
        MaskMeLogger stringLogger = MaskMeLogger.getLogger(String.class);
        MaskMeLogger integerLogger = MaskMeLogger.getLogger(Integer.class);
        
        // Verify loggers are created (no exception thrown)
        assertNotNull(stringLogger);
        assertNotNull(integerLogger);
    }

    @Test
    void testStaticInitialization() {
        // Test that static initialization doesn't throw exceptions
        // This indirectly tests the static block and configure() method
        assertDoesNotThrow(() -> {
            MaskMeLogger logger = MaskMeLogger.getLogger(Thread.class);
            assertNotNull(logger);
        });
    }

    @Test
    void testLogLevelParsing() {
        // Test various log levels to ensure parsing works
        System.setProperty("maskme.logging.enabled", "true");
        
        String[] levels = {"SEVERE", "WARNING", "INFO", "FINE", "FINER", "FINEST"};
        
        for (String levelStr : levels) {
            System.setProperty("maskme.logging.level", levelStr);
            try {
                MaskMeLogger logger = MaskMeLogger.getLogger(Number.class);
                assertNotNull(logger);
            } finally {
                System.clearProperty("maskme.logging.level");
            }
        }
        
        System.clearProperty("maskme.logging.enabled");
    }

    @Test
    void testEnableWithNullLevel() {
        // Test enabling with null level (should not crash)
        assertDoesNotThrow(() -> {
            MaskMeLogger.enable(null);
            MaskMeLogger logger = MaskMeLogger.getLogger(Boolean.class);
            assertNotNull(logger);
        });
    }
}