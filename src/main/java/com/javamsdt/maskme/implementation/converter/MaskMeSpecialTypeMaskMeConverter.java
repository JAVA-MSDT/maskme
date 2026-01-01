/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.MaskMeConverter;
import com.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;

import java.io.File;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

/**
 * MaskMeConverter for special types including UUIDs, URLs, and enums.
 * Handles various Java API types that require specialized parsing logic
 * beyond basic primitives and numbers.
 *
 * <p>Supported types:
 * - Identifiers: UUID
 * - Network: URL, URI
 * - File system: File, Path
 * - Reflection: Class
 * - Enums: All enum types with case-insensitive matching
 *
 * <p>Special behaviors:
 * - Enum conversion supports case-insensitive matching
 * - UUID parsing from string representation
 *
 * <p>Use cases:
 * - Convert "550e8400-e29b-41d4-a716-446655440000" to UUID
 * - Convert "ACTIVE" to Status. ACTIVE enum
 * - Handle file paths and URLs in maskme values
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeSpecialTypeMaskMeConverter implements MaskMeConverter {

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            UUID.class, File.class, Path.class
    );

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type) || type.isEnum();
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {

        value = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);
        try {

            if (targetType.isEnum()) {
                return convertEnum(value, targetType);
            }

            return switch (targetType.getName()) {
                case "java.util.UUID" -> handleUuid(value);
                case "java.io.File" -> handleFile(value);
                case "java.nio.file.Path" -> handlePath(value);
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    private Path handlePath(String value) {

        Path fallbackPath = Path.of("/path-to-the-heaven");
        if (value.isBlank()) {
            return fallbackPath;
        }

        try {
            return Path.of(value);
        } catch (InvalidPathException e) {
            return fallbackPath;
        }
    }

    private File handleFile(String value) {
        return new File(value);
    }

    private UUID handleUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return UUID.fromString("00000000-0000-0000-0000-000000000000");
        }
    }

    /**
     * Converts enum values with case-insensitive matching.
     * First tries an exact match, then falls back to case-insensitive search.
     *
     * @param value    the string value to convert to enum
     * @param enumType the target enum class
     * @return matching enum constant or null if not found
     */
    @SuppressWarnings("unchecked")
    private Object convertEnum(String value, Class<?> enumType) {
        try {
            Class<Enum> enumClass = (Class<Enum>) enumType;
            return Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Try a case-insensitive match
            for (Enum<?> constant : enumType.asSubclass(Enum.class).getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(value)) {
                    return constant;
                }
            }
            return null;
        }
    }
}