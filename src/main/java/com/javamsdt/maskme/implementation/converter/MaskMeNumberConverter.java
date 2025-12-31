/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

/**
 * Converter for numeric types, including primitives, wrappers, and big numbers.
 *
 * <p>Supported types:
 * - Primitive numbers: byte, short, int, long, float, double
 * - Wrapper classes: Byte, Short, Integer, Long, Float, Double
 * - Big numbers: BigInteger, BigDecimal
 *
 * <p>Use cases:
 * - Convert "0" to Integer.valueOf(0).
 * - Convert "123.45" to new BigDecimal("123.45").
 * - Returns 0 if the value is not a valid number.
 * - Returns null if the type is not supported.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
public class MaskMeNumberConverter implements Converter {

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            Byte.class, byte.class,
            Short.class, short.class,
            Integer.class, int.class,
            Long.class, long.class,
            Float.class, float.class,
            Double.class, double.class,
            BigInteger.class, BigDecimal.class
    );

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type);
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {

        value = FieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);

        if (value == null) {
            return null;
        }

        return switch (targetType.getName()) {
            case "java.lang.Byte", "byte" -> handleByte(value);
            case "java.lang.Short", "short" -> handleShort(value);
            case "java.lang.Integer", "int" -> handleInteger(value);
            case "java.lang.Long", "long" -> handleLong(value);
            case "java.lang.Float", "float" -> handleFloat(value);
            case "java.lang.Double", "double" -> handleDouble(value);
            case "java.math.BigInteger" -> handleBigInteger(value);
            case "java.math.BigDecimal" -> handleBigDecimal(value);
            default -> null;
        };
    }

    private BigDecimal handleBigDecimal(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private BigInteger handleBigInteger(String value) {
        try {
            return new BigInteger(value);
        } catch (NumberFormatException e) {
            return BigInteger.ZERO;
        }
    }

    private double handleDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private float handleFloat(String value) {
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private long handleLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int handleInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private short handleShort(String value) {
        try {
            return Short.parseShort(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private byte handleByte(String value) {
        try {
            return Byte.parseByte(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}