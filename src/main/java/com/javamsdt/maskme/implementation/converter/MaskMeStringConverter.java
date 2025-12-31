/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;


import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

public class MaskMeStringConverter implements Converter {

    @Override
    public boolean canConvert(Class<?> type) {
        return type == String.class;
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {
        // Handle context placeholders first
         value = FieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);

        if (targetType == String.class) {
            return handleStringConversion(value, originalValue, fieldName);
        }
        return null;
    }

    /**
     * Handles string conversion with field-specific logic and placeholder support.
     * Applies targeted behavior based on field name for context-aware masking.
     *
     * <p>Field-specific behaviors:
     * - "email": Replaces domain part when original contains '@'
     * - "name": Appends "[][]" markers for identification
     * - Other fields: Returns processed value as-is
     *
     * @param processedValue the maskme value after placeholder replacement
     * @param originalValue the original field value for context
     * @param fieldName the name of the field being processed
     * @return field-specific processed string value
     */
    private String handleStringConversion(String processedValue, Object originalValue, String fieldName) {
        // Handle email-specific logic for strings
        if ("email".equals(fieldName) && originalValue instanceof String originalEmail &&
                originalEmail.contains("@") && processedValue != null && !processedValue.equals(originalEmail)) {

            String[] parts = originalEmail.split("@");
            if (parts.length == 2) {
                // Replace domain: email@[processedValue]
                return parts[0] + "@" + processedValue + ".domain";
            }
        }

        // For name field, append the brackets as requested (only for actual masking scenarios)
        if ("name".equals(fieldName) && originalValue != null && !processedValue.equals(originalValue)) {
            return processedValue + "[][]";
        }

        return processedValue;
    }
}
