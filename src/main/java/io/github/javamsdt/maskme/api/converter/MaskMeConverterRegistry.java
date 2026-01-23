/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.converter;

import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.api.processor.MaskMeProcessor;
import io.github.javamsdt.maskme.implementation.converter.*;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Scoped converter registry for managing type conversion in the masking system.
 * Supports multiple isolation levels (global, thread, request) for safe converter management.
 *
 * <p><b>Scopes Overview:</b>
 * <ul>
 *   <li><b>GLOBAL:</b> Application-wide converters (default)</li>
 *   <li><b>THREAD:</b> Thread-local converters for isolated processing</li>
 *   <li><b>REQUEST:</b> Request-scoped converters for web applications</li>
 *   <li><b>TEST:</b> Test-scoped converters for isolated testing</li>
 * </ul>
 *
 * <p><b>Priority Execution Order:</b>
 * 1. Thread-scoped converters (the highest priority)
 * 2. Request-scoped converters
 * 3. Global converters
 * 4. Default converters (the lowest priority), but if no converters are provided,
 *    they are coming first in the response chain to the masking.
 *
 * <p><b>Thread Safety:</b>
 * Fully thread-safe with concurrent collections. Scope operations are isolated.
 *
 * <p><b>Example:</b>
 * <pre>{@code
 * // Register global converter (affects all threads)
 * MaskMeConverterRegistry.registerGlobal(new CustomEmailConverter());
 *
 * // Register thread-local converter (affects only current thread)
 * MaskMeConverterRegistry.registerThreadLocal(new TestConverter());
 *
 * // Register request-scoped converter (web applications)
 * MaskMeConverterRegistry.registerRequestScoped(new UserSpecificConverter());
 *
 * // Safe cleanup - only affects specified scope
 * MaskMeConverterRegistry.clearThreadLocal();  // Safe
 * MaskMeConverterRegistry.clearRequestScope(); // Safe
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @see MaskMeConverter
 * @see MaskMeProcessor
 * @since 1.0.0
 */
public class MaskMeConverterRegistry {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeConverterRegistry.class);

    private MaskMeConverterRegistry() {
        throw new MaskMeException("MaskMeConverterRegistry is not to be initialized");
    }

    // ==================== SCOPED STORAGE ====================

    // Global converters - application-wide
    private static final List<MaskMeConverter> GLOBAL_MASK_ME_CONVERTERS = new CopyOnWriteArrayList<>();

    // Thread-local converters - isolated per thread
    private static final ThreadLocal<List<MaskMeConverter>> THREAD_CONVERTERS =
            ThreadLocal.withInitial(CopyOnWriteArrayList::new);

    // Request-scoped converters (for web applications)
    private static final ThreadLocal<List<MaskMeConverter>> REQUEST_CONVERTERS =
            ThreadLocal.withInitial(CopyOnWriteArrayList::new);

    // Test-scoped converters (by test ID)
    private static final Map<String, List<MaskMeConverter>> TEST_CONVERTERS =
            new ConcurrentHashMap<>();

    // Default converters (built-in, the lowest priority)
    private static final List<MaskMeConverter> DEFAULT_MASK_ME_CONVERTERS = List.of(
            new MaskMeStringConverter(),
            new MaskMePrimitiveConverter(),
            new MaskMeNumberConverter(),
            new MaskMeDateTimeConverter(),
            new MaskMeSpecialTypeConverter(),
            new MaskMeFallbackConverter()
    );

    // Current request scope identifier (for web apps)
    private static final ThreadLocal<String> CURRENT_REQUEST_ID = new ThreadLocal<>();

    // ==================== GLOBAL SCOPE METHODS ====================

    /**
     * Registers a maskMeConverter in the global scope (affects entire application).
     * Use for application-wide converters that should be available to all threads.
     *
     * <p><b>Use Cases:</b>
     * <ul>
     *   <li>Application default converters</li>
     *   <li>Third-party library converters</li>
     *   <li>Converters needed by all users/tenants</li>
     * </ul>
     *
     * @param maskMeConverter the maskMeConverter to register globally
     */
    public static void registerGlobal(MaskMeConverter maskMeConverter) {
        if (maskMeConverter != null) {
            logger.debug(() -> "Registering global converter: " + maskMeConverter.getClass().getSimpleName());
            GLOBAL_MASK_ME_CONVERTERS.add(maskMeConverter);
        }
    }

    /**
     * Removes a maskMeConverter from the global scope.
     *
     * @param maskMeConverter the maskMeConverter to remove
     * @return true if the maskMeConverter was found and removed
     */
    public static boolean unregisterGlobal(MaskMeConverter maskMeConverter) {
        return GLOBAL_MASK_ME_CONVERTERS.remove(maskMeConverter);
    }

    /**
     * Clears all global converters (application-wide).
     * Use only during application shutdown or reinitialization.
     */
    public static void clearGlobal() {
        GLOBAL_MASK_ME_CONVERTERS.clear();
    }

    // ==================== THREAD SCOPE METHODS ====================

    /**
     * Registers a maskMeConverter in the current thread's scope.
     * The maskMeConverter will only affect the current thread and its children.
     *
     * <p><b>Use Cases:</b>
     * <ul>
     *   <li>Thread-specific test converters</li>
     *   <li>Background job-specific converters</li>
     *   <li>Thread-isolated processing</li>
     * </ul>
     *
     * @param maskMeConverter the maskMeConverter to register for the current thread
     */
    public static void registerThreadLocal(MaskMeConverter maskMeConverter) {
        if (maskMeConverter != null) {
            THREAD_CONVERTERS.get().add(maskMeConverter);
        }
    }

    /**
     * Removes a maskMeConverter from the current thread's scope.
     *
     * @param maskMeConverter the maskMeConverter to remove
     * @return true if the maskMeConverter was found and removed
     */
    public static boolean unregisterThreadLocal(MaskMeConverter maskMeConverter) {
        return THREAD_CONVERTERS.get().remove(maskMeConverter);
    }

    /**
     * Clears all converters from the current thread's scope.
     * Safe to call - only affects the current thread.
     */
    public static void clearThreadLocal() {
        THREAD_CONVERTERS.get().clear();
    }

    // ==================== REQUEST SCOPE METHODS ====================

    /**
     * Starts a new request scope with the given identifier.
     * Call this at the beginning of each request (e.g., in a Servlet Filter).
     *
     * @param requestId unique identifier for the request
     */
    public static void startRequestScope(String requestId) {
        CURRENT_REQUEST_ID.set(requestId);
        REQUEST_CONVERTERS.get().clear(); // Clear previous request converters
    }

    /**
     * Ends the current request scope and clears its converters.
     * Call this at the end of each request.
     */
    public static void endRequestScope() {
        REQUEST_CONVERTERS.get().clear();
        CURRENT_REQUEST_ID.remove();
    }

    /**
     * Registers a maskMeConverter in the current request scope.
     * The maskMeConverter will only affect processing within the current request.
     *
     * <p><b>Use Cases:</b>
     * <ul>
     *   <li>User-specific converters based on authentication</li>
     *   <li>Request-specific formatting rules</li>
     *   <li>Temporary converters for a single API call</li>
     * </ul>
     *
     * @param maskMeConverter the maskMeConverter to register for the current request
     */
    public static void registerRequestScoped(MaskMeConverter maskMeConverter) {
        if (maskMeConverter != null && CURRENT_REQUEST_ID.get() != null) {
            REQUEST_CONVERTERS.get().add(maskMeConverter);
        }
    }

    /**
     * Clears all converters from the current request scope.
     */
    public static void clearRequestScope() {
        REQUEST_CONVERTERS.get().clear();
    }

    // ==================== TEST SCOPE METHODS ====================

    /**
     * Registers a maskMeConverter for a specific test scope.
     * Ideal for JUnit tests where each test needs isolated converters.
     *
     * @param testId          unique test identifier (e.g., test class and method name)
     * @param maskMeConverter the maskMeConverter to register
     */
    public static void registerForTest(String testId, MaskMeConverter maskMeConverter) {
        if (maskMeConverter != null && testId != null) {
            TEST_CONVERTERS
                    .computeIfAbsent(testId, k -> new CopyOnWriteArrayList<>())
                    .add(maskMeConverter);
        }
    }

    /**
     * Clears all converters for a specific test.
     *
     * @param testId the test identifier to clear
     */
    public static void clearTestScope(String testId) {
        TEST_CONVERTERS.remove(testId);
    }

    /**
     * Gets converters for a specific test scope.
     * Used by test runners to activate test-specific converters.
     */
    public static List<MaskMeConverter> getTestConverters(String testId) {
        return TEST_CONVERTERS.getOrDefault(testId, List.of());
    }

    // ==================== CONVERSION CORE ====================

    /**
     * Converts a mask value to the target field type using all active scopes.
     * Collects converters from all applicable scopes in priority order.
     *
     * <p>Conversion examples:
     * - maskValue="***", fieldType=String.class → "***"
     * - maskValue="1900-01-01", fieldType=LocalDate.class → LocalDate.of(1900,1,1)
     * - maskValue="", fieldType=BigDecimal.class → 0
     *
     * @param maskValue                   the string value to convert (can be null)
     * @param fieldType                   the target type for conversion
     * @param originalValue               the original field value for context
     * @param objectContainingMaskedField the object containing this field
     * @param fieldName                   the name of the field being processed
     * @return converted value or appropriate default
     */
    public static Object convertToFieldType(String maskValue, Class<?> fieldType,
                                            Object originalValue, Object objectContainingMaskedField,
                                            String fieldName) {

        logger.debug(() -> "Converting " + fieldType.getSimpleName() + " field: " + fieldName);

        for (MaskMeConverter maskMeConverter : getAllActiveConverters()) {
            if (maskMeConverter.canConvert(fieldType)) {
                logger.debug(() -> "Trying converter: " + maskMeConverter.getClass().getSimpleName());
                Object result = maskMeConverter.convert(maskValue, fieldType, originalValue,
                        objectContainingMaskedField, fieldName);
                if (result != null || !shouldTryNextConverter(maskMeConverter)) {
                    logger.debug(() -> "Conversion successful with: " + maskMeConverter.getClass().getSimpleName());
                    return result;
                }
            }
        }

        logger.warn(() -> "No converter found for type: " + fieldType.getSimpleName());
        return getDefaultValue(fieldType);
    }

    /**
     * Gets all active converters in priority order:
     * 1. Thread-local converters (the highest priority)
     * 2. Request-scoped converters
     * 3. Global converters
     * 4. Default converters (the lowest priority), unless nothing is registered.
     */
    private static List<MaskMeConverter> getAllActiveConverters() {
        List<MaskMeConverter> allMaskMeConverters = new ArrayList<>();

        // 1. Thread-local (the highest priority)
        allMaskMeConverters.addAll(THREAD_CONVERTERS.get());

        // 2. Request-scoped
        allMaskMeConverters.addAll(REQUEST_CONVERTERS.get());

        // 3. Global
        allMaskMeConverters.addAll(GLOBAL_MASK_ME_CONVERTERS);

        // 4. Default (the lowest priority)
        allMaskMeConverters.addAll(DEFAULT_MASK_ME_CONVERTERS);

        // Sort by priority within each scope
        allMaskMeConverters.sort((c1, c2) -> Integer.compare(c2.priority(), c1.priority()));

        return allMaskMeConverters;
    }

    /**
     * Gets converters for a specific active test.
     * This is called by test runners to activate test converters.
     */
    public static void activateTestConverters(String testId) {
        List<MaskMeConverter> testMaskMeConverters = getTestConverters(testId);
        THREAD_CONVERTERS.get().addAll(testMaskMeConverters);
    }

    /**
     * Deactivates test converters for the current thread.
     */
    public static void deactivateTestConverters() {
        // Remove only test converters (you might need to track which ones were added)
        // Simpler: clear all thread converters if tests run in isolation
        clearThreadLocal();
    }

    /**
     * Determines if the converter chain should continue after a null result.
     * Fallback converter is the last resort, so a chain stops there.
     *
     * @param maskMeConverter the converter that returned null
     * @return true if the next converter should be tried, false to stop a chain
     */
    private static boolean shouldTryNextConverter(MaskMeConverter maskMeConverter) {
        return !(maskMeConverter instanceof MaskMeFallbackConverter);
    }

    /**
     * Returns appropriate default value for primitive types, null for reference types.
     * Used as a last resort when no converter can handle the type.
     *
     * @param type the class type to get the default value for
     * @return default value for primitives, null for reference types
     */
    private static Object getDefaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0f;
        if (type == double.class) return 0.0d;
        if (type == char.class) return '\0';
        return null;
    }

    // ==================== DEBUG & MONITORING ====================

    /**
     * Gets all registered converters with their scope and priority.
     * Useful for debugging and monitoring.
     *
     * @return map of scope-to-converter information
     */
    public static Map<String, List<String>> getRegisteredConvertersByScope() {
        Map<String, List<String>> result = new LinkedHashMap<>();

        // Global converters
        result.put("GLOBAL", GLOBAL_MASK_ME_CONVERTERS.stream()
                .map(c -> c.getClass().getSimpleName() + " (Priority: " + c.priority() + ")")
                .toList());

        // Thread-local converters
        result.put("THREAD", THREAD_CONVERTERS.get().stream()
                .map(c -> c.getClass().getSimpleName() + " (Priority: " + c.priority() + ")")
                .toList());

        // Request-scoped converters
        result.put("REQUEST", REQUEST_CONVERTERS.get().stream()
                .map(c -> c.getClass().getSimpleName() + " (Priority: " + c.priority() + ")")
                .toList());

        // Test converters
        result.put("TESTS", TEST_CONVERTERS.values().stream()
                .flatMap(List::stream)
                .map(c -> c.getClass().getSimpleName() + " (Priority: " + c.priority() + ")")
                .toList());

        return result;
    }
}