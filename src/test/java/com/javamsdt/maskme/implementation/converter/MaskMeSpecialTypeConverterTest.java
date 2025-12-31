package com.javamsdt.maskme.implementation.converter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MaskMeSpecialTypeConverter Tests")
class MaskMeSpecialTypeConverterTest {

    private final MaskMeSpecialTypeConverter converter = new MaskMeSpecialTypeConverter();

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should return true for special types")
        void shouldReturnTrueForSpecialTypes() {
            // Given & When & Then
            assertTrue(converter.canConvert(UUID.class));
            assertTrue(converter.canConvert(File.class));
            assertTrue(converter.canConvert(Path.class));
            assertTrue(converter.canConvert(TestEnum.class));
        }

        @Test
        @DisplayName("should return false for unsupported types")
        void shouldReturnFalseForUnsupportedTypes() {
            // Given & When & Then
            assertFalse(converter.canConvert(String.class));
            assertFalse(converter.canConvert(Integer.class));
        }
    }

    @Nested
    @DisplayName("convert method")
    class ConvertMethod {

        @Test
        @DisplayName("should convert string to UUID")
        void shouldConvertStringToUuid() {
            // Given
            String value = "550e8400-e29b-41d4-a716-446655440000";

            // When
            Object result = converter.convert(value, UUID.class, null, new Object(), "field");

            // Then
            assertEquals(UUID.fromString(value), result);
        }

        @Test
        @DisplayName("should convert string to enum with exact match")
        void shouldConvertStringToEnumWithExactMatch() {
            // Given
            String value = "ACTIVE";

            // When
            Object result = converter.convert(value, TestEnum.class, null, new Object(), "field");

            // Then
            assertEquals(TestEnum.ACTIVE, result);
        }

        @Test
        @DisplayName("should convert string to enum with case insensitive match")
        void shouldConvertStringToEnumWithCaseInsensitiveMatch() {
            // Given
            String value = "active";

            // When
            Object result = converter.convert(value, TestEnum.class, null, new Object(), "field");

            // Then
            assertEquals(TestEnum.ACTIVE, result);
        }

        @Test
        @DisplayName("should return null for invalid enum value")
        void shouldReturnNullForInvalidEnumValue() {
            // Given
            String value = "INVALID";

            // When
            Object result = converter.convert(value, TestEnum.class, null, new Object(), "field");

            // Then
            assertNull(result);
        }
    }

    // Test enum
    private enum TestEnum {
        ACTIVE, INACTIVE
    }
}