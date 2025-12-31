/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Currency;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Converter for special types including UUIDs, URLs, and enums.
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
 * @author Ahmed Samy
 * @since 1.0.0
 */
public class MaskMeSpecialTypeConverter implements Converter {

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            UUID.class, URL.class, URI.class, File.class, Path.class,
            Locale.class, Currency.class, Class.class
    );
    public static final String EXAMPLE_COM = "https://www.example.com";

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type) || type.isEnum() || type.isArray();
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {

        value = FieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);
        try {

            if (targetType.isEnum()) {
                return convertEnum(value, targetType);
            }

            return switch (targetType.getName()) {
                case "java.util.UUID" -> handleUuid(value);
                case "java.net.URL" -> handleUrl(value);
                case "java.net.URI" -> handleUri(value);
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

    private URI handleUri(String value) throws URISyntaxException {
        if (value.isBlank() || MaskMe.DEFAULT_MASK_VALUE.equalsIgnoreCase(value)) {
            return new URI(EXAMPLE_COM);
        }

        try {
            return new URI(value);
        } catch (URISyntaxException e) {
            return new URI(EXAMPLE_COM);
        }
    }

    private URL handleUrl(String value) throws MalformedURLException {
        try {
            return new URL(value);
        } catch (MalformedURLException e) {
            return new URL(EXAMPLE_COM);
        }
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