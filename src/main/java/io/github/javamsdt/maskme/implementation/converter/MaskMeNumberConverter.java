/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.implementation.converter;

import io.github.javamsdt.maskme.api.converter.MaskMeConverter;
import io.github.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

/**
 * MaskMeConverter for all numeric types, including primitives, wrappers, and arbitrary precision numbers.
 * Handles conversion from string mask values to appropriate numeric types with
 * comprehensive error handling and fallback to zero values.
 *
 * <p>Supported numeric types:
 * <ul>
 *   <li><b>Primitive types:</b> byte, short, int, long, float, double</li>
 *   <li><b>Wrapper classes:</b> Byte, Short, Integer, Long, Float, Double</li>
 *   <li><b>Big numbers:</b> BigInteger, BigDecimal for arbitrary precision</li>
 * </ul>
 *
 * <p>Conversion behavior:
 * - Valid numeric strings are parsed to their respective types
 * - Invalid or unparseable strings default to zero (0) for the target type
 * - Supports field placeholder replacement before numeric conversion
 * - Handles both integer and floating-point representations
 *
 * <p>Use cases:
 * - Convert "123" to Integer.valueOf(123)
 * - Convert "45.67" to new BigDecimal("45.67")
 * - Convert "[amount]" to actual amount field value
 * - Provide zero fallback for invalid numeric masks
 *
 * <p>Example conversions:
 * <pre>{@code
 * maskValue="100", targetType=Integer.class → 100
 * maskValue="3.14", targetType=Double.class → 3.14
 * maskValue="invalid", targetType=Long.class → 0L
 * maskValue="[price]", price=99.99, targetType=BigDecimal.class → BigDecimal("99.99")
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeNumberConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeNumberConverter.class);

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            Byte.class, byte.class,
            Short.class, short.class,
            Integer.class, int.class,
            Long.class, long.class,
            Float.class, float.class,
            Double.class, double.class,
            BigInteger.class, BigDecimal.class
    );

    /**
     * Determines if this converter can handle the specified numeric type.
     * Checks against all supported primitive and wrapper numeric types,
     * including arbitrary precision BigInteger and BigDecimal.
     *
     * @param type the target type to check for numeric conversion support
     * @return true if the type is a supported numeric type, false otherwise
     */
    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type);
    }

    /**
     * Converts string mask values to appropriate numeric types with placeholder support.
     * Processes field placeholders first, then attempts numeric parsing with
     * fallback to zero values for invalid input.
     *
     * <p>Conversion process:
     * 1. Replace field placeholders using MaskMeFieldAccessUtil if present
     * 2. Route to the appropriate type-specific handler based on a target type
     * 3. Parse string to numeric value with error handling
     * 4. Return zero value if parsing fails
     *
     * <p>Error handling:
     * - NumberFormatException results in zero value for the target type
     * - Null or empty strings are handled gracefully
     * - Unsupported types return null
     *
     * @param maskingValue                the string mask value to convert to a numeric type
     * @param targetFieldType             the target numeric type for conversion
     * @param originalFieldValue          the original field value (unused in this converter)
     * @param objectContainingMaskedField the object containing the field for placeholder resolution
     * @param maskedFieldName             the name of the field being processed (unused in this converter)
     * @return converted numeric value, zero for parsing errors, or null for unsupported types
     */
    @Override
    public Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName) {

        maskingValue = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(maskingValue, objectContainingMaskedField);
        String finalValue = maskingValue;
        logger.debug(() -> "Converting number type: " + targetFieldType.getSimpleName() + " with value: " + finalValue);

        try {
            return switch (targetFieldType.getName()) {
                case "java.lang.Byte", "byte" -> handleByte(finalValue);
                case "java.lang.Short", "short" -> handleShort(finalValue);
                case "java.lang.Integer", "int" -> handleInteger(finalValue);
                case "java.lang.Long", "long" -> handleLong(finalValue);
                case "java.lang.Float", "float" -> handleFloat(finalValue);
                case "java.lang.Double", "double" -> handleDouble(finalValue);
                case "java.math.BigInteger" -> handleBigInteger(finalValue);
                case "java.math.BigDecimal" -> handleBigDecimal(finalValue);
                default -> {
                    logger.warn(() -> "Unsupported number type: " + targetFieldType.getSimpleName());
                    yield null;
                }
            };
        } catch (Exception e) {
            logger.error(() -> "Number conversion failed for " + targetFieldType.getSimpleName() + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Converts string value to BigDecimal with error handling.
     * Attempts to parse the string as a decimal number, returning
     * BigDecimal.ZERO if parsing fails.
     *
     * @param value the string value to convert
     * @return BigDecimal representation or BigDecimal. ZERO for invalid input
     */
    private BigDecimal handleBigDecimal(String value) {
        try {
            BigDecimal result = new BigDecimal(value);
            logger.debug(() -> "BigDecimal conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid BigDecimal value '" + value + "', using zero");
            return BigDecimal.ZERO;
        }
    }

    /**
     * Converts string value to BigInteger with error handling.
     * Attempts to parse the string as an integer, returning
     * BigInteger.ZERO if parsing fails.
     *
     * @param value the string value to convert
     * @return BigInteger representation or BigInteger. ZERO for invalid input
     */
    private BigInteger handleBigInteger(String value) {
        try {
            BigInteger result = new BigInteger(value);
            logger.debug(() -> "BigInteger conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid BigInteger value '" + value + "', using zero: " + e.getMessage());
            return BigInteger.ZERO;
        }
    }

    /**
     * Converts string value to double with error handling.
     * Attempts to parse the string as a double-precision number,
     * returning 0.0 if parsing fails.
     *
     * @param value the string value to convert
     * @return double representation or 0.0 for invalid input
     */
    private double handleDouble(String value) {
        logger.debug(() -> "Parsing double value: " + value);
        try {
            double result = Double.parseDouble(value);
            logger.debug(() -> "Double conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid double value '" + value + "', using 0.0: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Converts string value to float with error handling.
     * Attempts to parse the string as a single-precision number,
     * returning 0.0f if parsing fails.
     *
     * @param value the string value to convert
     * @return float representation or 0.0f for invalid input
     */
    private float handleFloat(String value) {
        logger.debug(() -> "Parsing float value: " + value);
        try {
            float result = Float.parseFloat(value);
            logger.debug(() -> "Float conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid float value '" + value + "', using 0.0f: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Converts string value to long with error handling.
     * Attempts to parse the string as a 64-bit integer,
     * returning 0L if parsing fails.
     *
     * @param value the string value to convert
     * @return long representation or 0L for invalid input
     */
    private long handleLong(String value) {
        logger.debug(() -> "Parsing long value: " + value);
        try {
            long result = Long.parseLong(value);
            logger.debug(() -> "Long conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid long value '" + value + "', using 0L: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Converts string value to int with error handling.
     * Attempts to parse the string as a 32-bit integer,
     * returning 0 if parsing fails.
     *
     * @param value the string value to convert
     * @return int representation or 0 for invalid input
     */
    private int handleInteger(String value) {
        logger.debug(() -> "Parsing integer value: " + value);
        try {
            int result = Integer.parseInt(value);
            logger.debug(() -> "Integer conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid integer value '" + value + "', using 0: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Converts string value to short with error handling.
     * Attempts to parse the string as a 16-bit integer,
     * returning 0 if parsing fails.
     *
     * @param value the string value to convert
     * @return short representation or 0 for invalid input
     */
    private short handleShort(String value) {
        logger.debug(() -> "Parsing short value: " + value);
        try {
            short result = Short.parseShort(value);
            logger.debug(() -> "Short conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid short value '" + value + "', using 0: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Converts string value to byte with error handling.
     * Attempts to parse the string as an 8-bit integer,
     * returning 0 if parsing fails.
     *
     * @param value the string value to convert
     * @return byte representation or 0 for invalid input
     */
    private byte handleByte(String value) {
        logger.debug(() -> "Parsing byte value: " + value);
        try {
            byte result = Byte.parseByte(value);
            logger.debug(() -> "Byte conversion successful: " + result);
            return result;
        } catch (NumberFormatException e) {
            logger.debug(() -> "Invalid byte value '" + value + "', using 0: " + e.getMessage());
            return 0;
        }
    }
}