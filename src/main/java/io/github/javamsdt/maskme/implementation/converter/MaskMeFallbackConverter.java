/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.implementation.converter;

import io.github.javamsdt.maskme.api.converter.MaskMeConverter;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.lang.reflect.InvocationTargetException;

/**
 * Last-resort converter using reflection for unknown types.
 * Attempts conversion using string constructors or default constructors
 * when specialized converters cannot handle the target type.
 *
 * <p>Conversion strategies:
 * 1. Try a constructor that accepts a String parameter
 * 2. Try the default constructor with the setValue (String) method
 * 3. Return an empty instance from the default constructor
 * 4. Return null if all strategies fail
 *
 * <p>Use cases:
 * - Handle custom domain objects with string constructors
 * - Support third-party types not covered by other converters
 * - Provide graceful degradation for unknown types
 * - Enable extensibility without modifying core converters
 *
 * <p>Note: This converter always returns true for canConvert()
 * as it serves as the final fallback in the converter chain.
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeFallbackConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeFallbackConverter.class);

    @Override
    public boolean canConvert(Class<?> type) {
        return true; // Always can attempt conversion as a fallback
    }

    @Override
    public Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName) {
        logger.debug(() -> "Fallback conversion for: " + targetFieldType.getSimpleName());

        // Try string constructor
        try {
            Object result = targetFieldType.getConstructor(String.class).newInstance(maskingValue);
            logger.debug(() -> "String constructor succeeded for: " + targetFieldType.getSimpleName());
            return result;
        } catch (Exception e) {
            logger.debug(() -> "String constructor failed for " + targetFieldType.getSimpleName() + ": " + e.getMessage());
            // Try default constructor with setValue method
            try {
                Object result = getInstanceFromDefaultConstructor(maskingValue, targetFieldType);
                logger.debug(() -> "Default constructor succeeded for: " + targetFieldType.getSimpleName());
                return result;
            } catch (Exception ex) {
                logger.warn(() -> "All fallback methods failed for: " + targetFieldType.getSimpleName());
                return null;
            }
        }
    }

    /**
     * Creates instance using default constructor and attempts to set value.
     * Tries to call the setValue (String) method if available, otherwise returns an empty instance.
     *
     * @param value      the string value to set
     * @param targetType the target class type
     * @return configured instance or empty instance
     * @throws InstantiationException    if constructor fails
     * @throws IllegalAccessException    if constructor not accessible
     * @throws InvocationTargetException if constructor throws exception
     * @throws NoSuchMethodException     if default constructor not found
     */
    private static Object getInstanceFromDefaultConstructor(String value, Class<?> targetType) throws InstantiationException,
            IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        logger.debug(() -> "Creating instance via default constructor for: " + targetType.getSimpleName());

        Object instance = targetType.getDeclaredConstructor().newInstance();
        logger.debug(() -> "Default constructor successful for: " + targetType.getSimpleName());

        try {
            targetType.getMethod("setValue", String.class).invoke(instance, value);
            logger.debug(() -> "setValue method successful for: " + targetType.getSimpleName());
            return instance;
        } catch (Exception ex) {
            logger.debug(() -> "setValue method not found or failed for " + targetType.getSimpleName() + ", returning empty instance: " + ex.getMessage());
            // Return the empty instance
            return instance;
        }
    }
}