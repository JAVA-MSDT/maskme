package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMeSpecialTypeMaskMeConverter")
class MaskMeSpecialTypeMaskMeConverterTest {

    private final MaskMeSpecialTypeMaskMeConverter converter = new MaskMeSpecialTypeMaskMeConverter();

    @BeforeEach
    void setUp() {
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should return true for UUID type")
        void shouldReturnTrueForUuidType() {
            boolean result = converter.canConvert(UUID.class);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true for File type")
        void shouldReturnTrueForFileType() {
            boolean result = converter.canConvert(File.class);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true for Path type")
        void shouldReturnTrueForPathType() {
            boolean result = converter.canConvert(Path.class);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true for enum types")
        void shouldReturnTrueForEnumTypes() {
            boolean statusResult = converter.canConvert(TestStatus.class);
            boolean priorityResult = converter.canConvert(TestPriority.class);

            assertThat(statusResult).isTrue();
            assertThat(priorityResult).isTrue();
        }

        @Test
        @DisplayName("should return false for unsupported types")
        void shouldReturnFalseForUnsupportedTypes() {
            boolean stringResult = converter.canConvert(String.class);
            boolean integerResult = converter.canConvert(Integer.class);
            boolean objectResult = converter.canConvert(Object.class);

            assertThat(stringResult).isFalse();
            assertThat(integerResult).isFalse();
            assertThat(objectResult).isFalse();
        }
    }

    @Nested
    @DisplayName("convert method - UUID conversion")
    class UuidConversion {

        @Test
        @DisplayName("should convert valid UUID string to UUID")
        void shouldConvertValidUuidStringToUuid() {
            String value = "550e8400-e29b-41d4-a716-446655440000";

            Object result = converter.convert(value, UUID.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(UUID.class);
            assertThat(result).isEqualTo(UUID.fromString(value));
        }

        @Test
        @DisplayName("should return default UUID for invalid UUID string")
        void shouldReturnDefaultUuidForInvalidUuidString() {
            String value = "invalid-uuid";

            Object result = converter.convert(value, UUID.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(UUID.class);
            assertThat(result).isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        }

        @Test
        @DisplayName("should return default UUID for empty string")
        void shouldReturnDefaultUuidForEmptyString() {
            String value = "";

            Object result = converter.convert(value, UUID.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(UUID.class);
            assertThat(result).isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        }

        @Test
        @DisplayName("should return null for null string due to exception handling")
        void shouldReturnNullForNullString() {
            String value = null;

            Object result = converter.convert(value, UUID.class, null, new Object(), "field");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("convert method - File conversion")
    class FileConversion {

        @Test
        @DisplayName("should convert string to File")
        void shouldConvertStringToFile() {
            String value = "/path/to/file.txt";

            Object result = converter.convert(value, File.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(File.class);
            assertThat(((File) result).getPath()).isEqualTo(new File(value).getPath());
        }

        @Test
        @DisplayName("should convert empty string to File")
        void shouldConvertEmptyStringToFile() {
            String value = "";

            Object result = converter.convert(value, File.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(File.class);
            assertThat(((File) result).getPath()).isEqualTo("");
        }

        @Test
        @DisplayName("should convert Windows path to File")
        void shouldConvertWindowsPathToFile() {
            String value = "C:\\Users\\test\\file.txt";

            Object result = converter.convert(value, File.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(File.class);
            assertThat(((File) result).getPath()).isEqualTo(value);
        }
    }

    @Nested
    @DisplayName("convert method - Path conversion")
    class PathConversion {

        @Test
        @DisplayName("should convert valid string to Path")
        void shouldConvertValidStringToPath() {
            String value = "/valid/path";

            Object result = converter.convert(value, Path.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(Path.class);
            assertThat(result).isEqualTo(Path.of(value));
        }

        @Test
        @DisplayName("should return fallback path for blank string")
        void shouldReturnFallbackPathForBlankString() {
            String value = "";

            Object result = converter.convert(value, Path.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(Path.class);
            assertThat(result).isEqualTo(Path.of("/path-to-the-heaven"));
        }

        @Test
        @DisplayName("should return fallback path for whitespace string")
        void shouldReturnFallbackPathForWhitespaceString() {
            String value = "   ";

            Object result = converter.convert(value, Path.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(Path.class);
            assertThat(result).isEqualTo(Path.of("/path-to-the-heaven"));
        }

        @Test
        @DisplayName("should return fallback path for invalid path characters")
        void shouldReturnFallbackPathForInvalidPathCharacters() {
            String value = "\0invalid\0path";

            Object result = converter.convert(value, Path.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(Path.class);
            assertThat(result).isEqualTo(Path.of("/path-to-the-heaven"));
        }
    }

    @Nested
    @DisplayName("convert method - Enum conversion")
    class EnumConversion {

        @Test
        @DisplayName("should convert exact match enum value")
        void shouldConvertExactMatchEnumValue() {
            String value = "ACTIVE";

            Object result = converter.convert(value, TestStatus.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(TestStatus.class);
            assertThat(result).isEqualTo(TestStatus.ACTIVE);
        }

        @Test
        @DisplayName("should convert lowercase enum value with case insensitive match")
        void shouldConvertLowercaseEnumValueWithCaseInsensitiveMatch() {
            String value = "active";

            Object result = converter.convert(value, TestStatus.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(TestStatus.class);
            assertThat(result).isEqualTo(TestStatus.ACTIVE);
        }

        @Test
        @DisplayName("should convert mixed case enum value with case insensitive match")
        void shouldConvertMixedCaseEnumValueWithCaseInsensitiveMatch() {
            String value = "InAcTiVe";

            Object result = converter.convert(value, TestStatus.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(TestStatus.class);
            assertThat(result).isEqualTo(TestStatus.INACTIVE);
        }

        @Test
        @DisplayName("should use case insensitive fallback when exact uppercase match fails")
        void shouldUseCaseInsensitiveFallbackWhenExactUppercaseMatchFails() {
            // Use a value that won't match when converted to uppercase
            String value = "Active"; // This will become "ACTIVE" but enum constant is "ACTIVE"
            
            Object result = converter.convert(value, TestStatusMixed.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(TestStatusMixed.class);
            assertThat(result).isEqualTo(TestStatusMixed.Active);
        }

        @Test
        @DisplayName("should return null for invalid enum value")
        void shouldReturnNullForInvalidEnumValue() {
            String value = "INVALID_STATUS";

            Object result = converter.convert(value, TestStatus.class, null, new Object(), "field");

            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should convert different enum type")
        void shouldConvertDifferentEnumType() {
            String value = "HIGH";

            Object result = converter.convert(value, TestPriority.class, null, new Object(), "field");

            assertThat(result).isInstanceOf(TestPriority.class);
            assertThat(result).isEqualTo(TestPriority.HIGH);
        }

        @Test
        @DisplayName("should handle empty string for enum conversion")
        void shouldHandleEmptyStringForEnumConversion() {
            String value = "";

            Object result = converter.convert(value, TestStatus.class, null, new Object(), "field");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("convert method - Unsupported types")
    class UnsupportedTypes {

        @Test
        @DisplayName("should return null for unsupported type")
        void shouldReturnNullForUnsupportedType() {
            String value = "test";

            Object result = converter.convert(value, String.class, null, new Object(), "field");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("convert method - Exception handling")
    class ExceptionHandling {

        @Test
        @DisplayName("should return null when exception occurs during conversion")
        void shouldReturnNullWhenExceptionOccursDuringConversion() {
            String value = "test";

            Object result = converter.convert(value, Integer.class, null, new Object(), "field");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("getPriority method")
    class GetPriorityMethod {

        @Test
        @DisplayName("should return default priority of 0")
        void shouldReturnDefaultPriorityOfZero() {
            int priority = converter.priority();

            assertThat(priority).isEqualTo(0);
        }
    }

    private enum TestStatus {
        ACTIVE, INACTIVE
    }

    private enum TestPriority {
        LOW, MEDIUM, HIGH
    }

    // Enum with mixed case constants to test case-insensitive fallback
    private enum TestStatusMixed {
        Active, Inactive
    }
}