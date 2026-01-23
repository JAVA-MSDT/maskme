/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.implementation.converter;


import io.github.javamsdt.maskme.api.annotation.MaskMe;
import io.github.javamsdt.maskme.api.converter.MaskMeConverter;
import io.github.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

/**
 * MaskMeConverter specifically designed for String type fields with context-aware processing.
 * Handles string mask values with support for field placeholder replacement and
 * provides fallback behavior for blank mask values.
 *
 * <p>This converter is the primary handler for String fields in the masking system,
 * providing essential string processing capabilities including:
 * <ul>
 *   <li>Field placeholder resolution (e.g., "{name}@company.com")</li>
 *   <li>Blank value handling with the default mask application</li>
 *   <li>Direct string value passthrough for non-blank masks</li>
 * </ul>
 *
 * <p>Use cases:
 * - Mask email fields with dynamic domain replacement
 * - Apply default masking for empty mask values
 * - Process string fields with cross-field references
 * - Handle simple string replacement scenarios
 *
 * <p>Example conversions:
 * <pre>{@code
 * // Direct masking
 * maskValue="***" → "***"
 *
 * // Placeholder replacement
 * maskValue="{name}@masked.com", name="Ahmed" → "Ahmed@masked.com"
 *
 * // Blank value fallback
 * maskValue="" → "****" (default mask)
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeStringConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeStringConverter.class);

    /**
     * Determines if this converter can handle the specified type.
     * This converter exclusively handles String. Class types.
     *
     * @param type the target type to check for conversion support
     * @return true if the type is String. Class, false otherwise
     */
    @Override
    public boolean canConvert(Class<?> type) {
        return type == String.class;
    }

    /**
     * Converts and processes string mask values with context awareness.
     * Performs field placeholder replacement and applies fallback logic
     * for blank mask values using the default mask constant.
     *
     * <p>Processing steps:
     * 1. Replace field placeholders using MaskMeFieldAccessUtil if present
     * 2. Return processed value if non-blank
     * 3. Return default mask value if blank
     * 4. Return null if a target type is not String
     *
     * <p>Placeholder processing examples:
     * - "{name}" with name="Ahmed" becomes "Ahmed"
     * - "User: {name}" with name="Jane" becomes "User: Jane"
     * - "***" remains "***" (no placeholders)
     *
     * @param maskingValue                the string mask value to process
     * @param targetFieldType             the target field type (must be String. Class)
     * @param originalFieldValue          the original field value (unused in this converter)
     * @param objectContainingMaskedField the object containing the field for placeholder resolution
     * @param maskedFieldName             the name of the field being processed (unused in this converter)
     * @return processed string value, default mask for blank values, or null for non-String types
     */
    @Override
    public Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName) {

        if (maskingValue == null) {
            logger.debug(() -> "Null string value, using default mask");
            return targetFieldType == String.class ? MaskMe.DEFAULT_MASK_VALUE : null;
        }

        String finalValue = maskingValue;
        logger.debug(() -> "Converting string value: " + finalValue);
        maskingValue = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(maskingValue, objectContainingMaskedField);

        if (targetFieldType == String.class) {
            String result = maskingValue.isBlank() ? MaskMe.DEFAULT_MASK_VALUE : maskingValue;
            logger.debug(() -> "String conversion result: " + result);
            return result;
        }

        logger.warn(() -> "Non-string target type: " + targetFieldType.getSimpleName());
        return null;
    }

}
