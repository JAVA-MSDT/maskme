/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.MaskMeConverter;
import com.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;
import com.javamsdt.maskme.logging.MaskMeLogger;

import java.util.Set;

/**
 * MaskMeConverter for primitive and basic wrapper types.
 * Handles Character and Boolean conversions with field-specific logic
 * for context-aware masking scenarios.
 *
 * <p>Special behaviors:
 * - Character fields: Handle empty strings and primitive defaults
 * - Boolean fields: Parse various true/false representations
 *
 * <p>Use cases:
 * - Handle boolean flags from string representations
 * - Process character masks for single-char fields
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMePrimitiveMaskMeConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMePrimitiveMaskMeConverter.class);

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            Character.class, char.class,
            Boolean.class, boolean.class
    );

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type);
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {
        logger.debug(() -> "Converting primitive type: " + targetType.getSimpleName());
        
        // Handle context placeholders first
        String processedValue = MaskMeFieldAccessUtil.hasFieldPlaceholders(value) ?
                MaskMeFieldAccessUtil.replaceFieldPlaceholders(value, containingObject) : value;

        try {
            return switch (targetType.getName()) {
                case "java.lang.Character", "char" -> handleCharacterConversion(processedValue);
                case "java.lang.Boolean", "boolean" -> handleBooleanConversion(processedValue, targetType);
                default -> {
                    logger.warn(() -> "Unsupported primitive type: " + targetType.getSimpleName());
                    yield null;
                }
            };
        } catch (Exception e) {
            logger.error(() -> "Primitive conversion failed for " + targetType.getSimpleName() + ": " + e.getMessage());
            return null;
        }
    }


    /**
     * Converts string to a Character type with proper null handling.
     * Handles both primitive char and wrapper Character types.
     *
     * @param value the string value to convert
     * @return first character or the appropriate default *
     */
    private Object handleCharacterConversion(String value) {
        if (value.isBlank()) {
            logger.debug("Empty character value, using '*'");
            return '*';
        }
        char result = value.charAt(0);
        logger.debug(() -> "Character conversion result: '" + result + "'");
        return result;
    }

    /**
     * Converts string to a Boolean type with flexible parsing.
     * Supports multiple representations of true/false values.
     *
     * <p>True values: "true" (case-insensitive), "1"
     * <p>False values: "false" (case-insensitive), "0"
     *
     * @param value      the string value to parse
     * @param targetType boolean.class or Boolean.class
     * @return parsed boolean or appropriate default
     */
    private Object handleBooleanConversion(String value, Class<?> targetType) {
        if (value == null) {
            logger.debug("Null boolean value");
            return targetType == boolean.class ? false : null;
        }

        boolean result;
        if ("true".equalsIgnoreCase(value) || "1".equals(value)) {
            result = true;
        } else if ("false".equalsIgnoreCase(value) || "0".equals(value)) {
            result = false;
        } else {
            logger.debug(() -> "Invalid boolean value '" + value + "', using default");
            result = targetType == boolean.class ? false : null;
        }
        
        logger.debug(() -> "Boolean conversion: '" + value + "' -> " + result);
        return result;
    }
}