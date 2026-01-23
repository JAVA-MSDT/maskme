/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.utils;


import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for field access and placeholder replacement in MaskMe values.
 * Provides unified access to field values for both regular classes and records,
 * with support for context-aware masking using field placeholders.
 *
 * <p>Placeholder format: {fieldName} where fieldName is any field in the containing object
 *
 * <p>Use cases:
 * - Replace {name} with actual name field value in email masks
 * - Access field values for context-aware converter logic
 * - Support dynamic MaskMe patterns
 * - Enable cross-field referencing in masking scenarios
 *
 * <p>Example usage:
 * <pre>{@code
 * // MaskMe value: "{name}@masked.com"
 * // Object: {name: "Ahmed", email: "Ahmed@real.com"}
 * // Result: "Ahmed@masked.com"
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeFieldAccessUtil {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeFieldAccessUtil.class);

    private MaskMeFieldAccessUtil() {
        throw new MaskMeException("MaskMeFieldAccessUtil is not to be initialized");
    }

    private static final Pattern CONTEXT_PATTERN = Pattern.compile("\\{([^}]+)}");

    private static Pattern userPattern;

    /**
     * Sets a custom pattern for field placeholder detection and replacement.
     * Allows users to define their own bracket style for field references.
     *
     * <p>Common patterns:
     * <ul>
     *   <li>Square brackets: {@code \[([^]]+)]} - matches [fieldName]</li>
     *   <li>Curly braces: {@code \{([^}]+)\}} - matches {fieldName}</li>
     *   <li>Parentheses: {@code \(([^)]+)\)} - matches (fieldName)</li>
     *   <li>Angle brackets: {@code <([^>]+)>} - matches &lt;fieldName&gt;</li>
     * </ul>
     *
     * <p><strong>Warning:</strong> Ensure the pattern has exactly one capturing group
     * that captures the field name. Incorrect patterns may corrupt masked values.
     *
     * @param pattern the regex pattern with one capturing group for field names
     * @since 1.0.0
     */
    public static void setUserPattern(Pattern pattern) {
        userPattern = pattern;
    }

    /**
     * Returns the user-defined pattern if set, otherwise returns the default pattern.
     * The default pattern uses curly braces: {fieldName}
     *
     * @return the active pattern for field placeholder detection
     * @since 1.0.0
     */
    public static Pattern getUserPatternOrDefault() {
        if (userPattern == null) {
            return CONTEXT_PATTERN;
        }
        return userPattern;
    }

    /**
     * Extracts field value from the object containing the field by field name.
     * Handles both regular classes and records with a unified access pattern.
     *
     * <p>Use case: Get "name" field value.
     *
     * @param objectContainingMaskedField the object containing the field
     * @param fieldName                   the name of the field to access
     * @return field value or null if not found/accessible
     */
    public static Object getFieldValue(Object objectContainingMaskedField, String fieldName) {
        if (objectContainingMaskedField == null || fieldName == null) {
            return null;
        }

        logger.debug(() -> "Getting field value: " + fieldName + " from " + objectContainingMaskedField.getClass().getSimpleName());
        Class<?> clazz = objectContainingMaskedField.getClass();

        try {
            if (clazz.isRecord()) {
                return getRecordFieldValue(objectContainingMaskedField, fieldName);
            } else {
                return getRegularFieldValue(objectContainingMaskedField, fieldName);
            }
        } catch (Exception e) {
            logger.debug(() -> "Failed to get field '" + fieldName + "': " + e.getMessage());
            return null;
        }
    }

    /**
     * Detects if a MaskMe value contains field placeholders in {fieldName} format.
     * Used to determine if a placeholder replacement is needed.
     *
     * <p>Examples:
     * - "{name}@company.com" → true
     * - "***" → false
     * - "user-{id}-masked" → true
     *
     * @param value the MaskMe value to check
     * @return true if placeholders are present
     */
    public static boolean hasFieldPlaceholders(String value) {
        return value != null && getUserPatternOrDefault().matcher(value).find();
    }

    /**
     * Replaces all field placeholders in MaskMe value with actual field values.
     * Processes multiple placeholders and handles missing fields gracefully.
     *
     * <p>Replacement process:
     * 1. Find all {fieldName} patterns
     * 2. Extract field values from the object containing the field
     * 3. Replace placeholders with string representation of values
     * 4. Return processed MaskMe value
     *
     * @param maskValue                   the MaskMe value containing placeholders
     * @param objectContainingMaskedField the object to extract field values from
     * @return processed MaskMe value with placeholders replaced
     */
    public static String replaceFieldPlaceholders(String maskValue, Object objectContainingMaskedField) {
        if (maskValue == null || objectContainingMaskedField == null) {
            return maskValue;
        }

        Matcher matcher = getUserPatternOrDefault().matcher(maskValue);
        if (!matcher.find()) {
            return maskValue;
        }

        logger.debug(() -> "Replacing placeholders in: " + maskValue);
        String result = maskValue;
        matcher.reset();

        while (matcher.find()) {
            String placeholder = matcher.group(0); // {fieldName}
            String fieldName = matcher.group(1);   // fieldName

            Object fieldValue = getFieldValue(objectContainingMaskedField, fieldName);
            if (fieldValue != null) {
                result = result.replace(placeholder, fieldValue.toString());
                logger.debug(() -> "Replaced " + placeholder + " with " + fieldValue);
            } else {
                logger.debug(() -> "No value found for placeholder: " + placeholder);
            }
        }

        return result;
    }

    /**
     * Retrieves masked value by replacing field placeholders or returns original value.
     * Convenience method that combines placeholder detection and replacement.
     *
     * @param value                       the mask value that may contain placeholders
     * @param objectContainingMaskedField the object to extract field values from
     * @return processed mask value with placeholders replaced, or original value if no placeholders
     */
    public static String getMaskedValueFromAnotherFieldOrMaskedValue(String value, Object objectContainingMaskedField) {
        return MaskMeFieldAccessUtil.hasFieldPlaceholders(value) ?
                MaskMeFieldAccessUtil.replaceFieldPlaceholders(value, objectContainingMaskedField) : value;
    }

    /**
     * Extracts field value from a record using its accessor method.
     * Searches through record components to find matching field name.
     *
     * @param recordToProcess the record instance
     * @param fieldName       the name of the record component
     * @return field value or null if not found
     * @throws InvocationTargetException if accessor method invocation fails
     * @throws IllegalAccessException    if accessor method is not accessible
     */
    private static Object getRecordFieldValue(Object recordToProcess, String fieldName) throws InvocationTargetException, IllegalAccessException {
        RecordComponent[] components = recordToProcess.getClass().getRecordComponents();
        for (RecordComponent component : components) {
            if (component.getName().equals(fieldName)) {
                Method accessor = component.getAccessor();
                accessor.setAccessible(true);
                return accessor.invoke(recordToProcess);
            }
        }
        return null;
    }

    /**
     * Extracts field value from a regular class using reflection.
     * Traverses inheritance hierarchy to find the field.
     *
     * @param object    the object instance
     * @param fieldName the name of the field
     * @return field value or null if not found or not accessible
     */
    @SuppressWarnings({"java:S3011"})
    private static Object getRegularFieldValue(Object object, String fieldName) {
        Class<?> currentClass = object.getClass();
        while (currentClass != null && currentClass != Object.class) {
            try {
                Field field = currentClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        return null;
    }

}