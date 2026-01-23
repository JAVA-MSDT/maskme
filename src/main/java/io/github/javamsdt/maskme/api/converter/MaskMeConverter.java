/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.converter;

/**
 * Base interface for type conversion in the masking system.
 * Defines the contract for converting string maskme values to specific field types
 * with full context awareness including original values and containing objects.
 *
 * <p>Implementations should handle specific type categories:
 * - MaskMeStringConverter: String
 * - MaskMePrimitiveConverter: Character, Boolean
 * - MaskMeNumberConverter: All numeric types with special logic
 * - MaskMeDateTimeConverter: Temporal types
 * - MaskMeSpecialTypeConverter: UUID, URL, Enum, etc.
 * - MaskMeFallbackConverter: Reflection-based last resort
 *
 * <p>Use cases:
 * - Convert maskme strings to appropriate field types
 * - Handle context-aware masking with field placeholders
 * - Manipulate original values when maskme is blank
 * - Provide field-specific conversion logic
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public interface MaskMeConverter {

    /**
     * Determines if this converter can handle the specified type.
     * Called by ConverterFactory to find the appropriate converter for a field type.
     *
     * @param type the target type to check
     * @return true if this converter supports the type
     */
    boolean canConvert(Class<?> type);

    /**
     * Converts string maskme maskingValue to the target type with full context.
     * Implementations should handle type-specific conversion logic,
     * placeholder replacement, and original maskingValue manipulation.
     *
     * <p>Context usage examples:
     * - maskedFieldName="email" for email-specific domain replacement
     * - originalFieldValue for blank maskme manipulation
     * - objectContainingMaskedField for field placeholder resolution
     *
     * @param maskingValue                the string MaskMe maskingValue to convert
     * @param targetFieldType             the target field type
     * @param originalFieldValue          the original field maskingValue for context
     * @param objectContainingMaskedField the object containing this field
     * @param maskedFieldName             the name of the field being processed
     * @return converted maskingValue or null if conversion not possible
     */
    Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName);

    /**
     * Gets the priority of this converter (higher = earlier in a chain).
     * The default is 0. User custom converters should use > 0 for higher priority.
     */
    default int priority() {
        return 0;
    }
}