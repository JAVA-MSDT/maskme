/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

import java.util.Set;

/**
 * Converter for primitive and basic wrapper types.
 * Handles String, Character, and Boolean conversions with field-specific logic
 * for context-aware masking scenarios.
 * 
 * <p>Special behaviors:
 * - String fields: Support field placeholders and targeted field logic
 * - Email fields: Domain replacement when original contains '@'
 * - Name fields: Append custom markers for identification
 * - Character fields: Handle empty strings and primitive defaults
 * - Boolean fields: Parse various true/false representations
 * 
 * <p>Use cases:
 * - Convert "***" to masked string values
 * - Replace email domains with placeholder values
 * - Handle boolean flags from string representations
 * - Process character masks for single-char fields
 * 
 * @author Ahmed Samy
 * @since 1.0.0
 */
public class PrimitiveConverter implements Converter {
    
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
        // Handle context placeholders first
        String processedValue = FieldAccessUtil.hasFieldPlaceholders(value) ?
            FieldAccessUtil.replaceFieldPlaceholders(value, containingObject) : value;
        
        return switch (targetType.getName()) {
            case "java.lang.Character", "char" -> handleCharacterConversion(processedValue, targetType);
            case "java.lang.Boolean", "boolean" -> handleBooleanConversion(processedValue, targetType);
            default -> null;
        };
    }

    
    /**
     * Converts string to Character type with proper null handling.
     * Handles both primitive char and wrapper Character types.
     * 
     * @param value the string value to convert
     * @param targetType char.class or Character.class
     * @return first character or appropriate default
     */
    private Object handleCharacterConversion(String value, Class<?> targetType) {
        if (value.isEmpty()) {
            return targetType == char.class ? '\0' : null;
        }
        return value.charAt(0);
    }
    
    /**
     * Converts string to Boolean type with flexible parsing.
     * Supports multiple representations of true/false values.
     * 
     * <p>True values: "true" (case-insensitive), "1"
     * <p>False values: "false" (case-insensitive), "0"
     * 
     * @param value the string value to parse
     * @param targetType boolean.class or Boolean.class
     * @return parsed boolean or appropriate default
     */
    private Object handleBooleanConversion(String value, Class<?> targetType) {
        if ("true".equalsIgnoreCase(value) || "1".equals(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value) || "0".equals(value)) {
            return false;
        }
        return targetType == boolean.class ? false : null;
    }
}