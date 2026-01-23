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
public class MaskMeSpecialTypeConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeSpecialTypeConverter.class);

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            UUID.class, File.class, Path.class
    );

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type) || type.isEnum();
    }

    @Override
    public Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName) {

        maskingValue = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(maskingValue, objectContainingMaskedField);
        String finalValue = maskingValue;
        logger.debug(() -> "Converting special type: " + targetFieldType.getSimpleName() + " with value: " + finalValue);

        try {
            if (targetFieldType.isEnum()) {
                return convertEnum(finalValue, targetFieldType);
            }

            return switch (targetFieldType.getName()) {
                case "java.util.UUID" -> handleUuid(finalValue);
                case "java.io.File" -> handleFile(finalValue);
                case "java.nio.file.Path" -> handlePath(finalValue);
                default -> {
                    logger.warn(() -> "Unsupported special type: " + targetFieldType.getSimpleName());
                    yield null;
                }
            };
        } catch (Exception e) {
            logger.error(() -> "Special type conversion failed for " + targetFieldType.getSimpleName() + ": " + e.getMessage());
            return null;
        }
    }

    private Path handlePath(String value) {
        Path fallbackPath = Path.of("/path-to-the-heaven");
        if (value.isBlank()) {
            logger.debug(() -> "Empty path value, using fallback");
            return fallbackPath;
        }

        try {
            Path result = Path.of(value);
            logger.debug(() -> "Path conversion successful: " + result);
            return result;
        } catch (InvalidPathException e) {
            logger.debug(() -> "Invalid path '" + value + "', using fallback: " + e.getMessage());
            return fallbackPath;
        }
    }

    private File handleFile(String value) {
        logger.debug(() -> "Creating File from: " + value);
        return new File(value);
    }

    private UUID handleUuid(String value) {
        try {
            UUID result = UUID.fromString(value);
            logger.debug(() -> "UUID conversion successful: " + result);
            return result;
        } catch (IllegalArgumentException e) {
            logger.debug(() -> "Invalid UUID '" + value + "', using default: " + e.getMessage());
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
        logger.debug(() -> "Converting enum " + enumType.getSimpleName() + " with value: " + value);

        try {
            Class<Enum> enumClass = (Class<Enum>) enumType;
            Enum result = Enum.valueOf(enumClass, value.toUpperCase());
            logger.debug(() -> "Enum conversion successful: " + result);
            return result;
        } catch (IllegalArgumentException e) {
            logger.debug(() -> "Exact enum match failed for '" + value + "', trying case-insensitive");
            // Try a case-insensitive match
            for (Enum<?> constant : enumType.asSubclass(Enum.class).getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(value)) {
                    logger.debug(() -> "Case-insensitive enum match found: " + constant);
                    return constant;
                }
            }
            logger.warn(() -> "No enum constant found for '" + value + "' in " + enumType.getSimpleName());
            return null;
        }
    }
}