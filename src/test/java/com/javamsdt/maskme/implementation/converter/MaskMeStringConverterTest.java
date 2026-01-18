package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for MaskMeStringConverter class.
 * Tests string conversion, placeholder replacement, null handling,
 * and edge cases following best practices.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskMeStringConverter Tests")
class MaskMeStringConverterTest {

    private MaskMeStringConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MaskMeStringConverter();
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("CanConvert Method Tests")
    class CanConvertMethodTests {

        @Test
        @DisplayName("Should return true for String class")
        void shouldReturnTrueForStringClass() {
            // When
            boolean result = converter.canConvert(String.class);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false for non-String types")
        void shouldReturnFalseForNonStringTypes() {
            // When & Then
            assertThat(converter.canConvert(Integer.class)).isFalse();
            assertThat(converter.canConvert(int.class)).isFalse();
            assertThat(converter.canConvert(Object.class)).isFalse();
            assertThat(converter.canConvert(StringBuilder.class)).isFalse();
            assertThat(converter.canConvert(CharSequence.class)).isFalse();
        }
    }

    @Nested
    @DisplayName("Convert Method Tests")
    class ConvertMethodTests {

        @Nested
        @DisplayName("String Type Conversion Tests")
        class StringTypeConversionTests {

            @Test
            @DisplayName("Should return mask value directly for String type")
            void shouldReturnMaskValueDirectlyForStringType() {
                // Given
                String maskValue = "***";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("***");
            }

            @Test
            @DisplayName("Should return default mask value for blank string")
            void shouldReturnDefaultMaskValueForBlankString() {
                // Given
                String maskValue = "";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo(MaskMe.DEFAULT_MASK_VALUE);
            }

            @Test
            @DisplayName("Should return default mask value for whitespace-only string")
            void shouldReturnDefaultMaskValueForWhitespaceOnlyString() {
                // Given
                String maskValue = "   ";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo(MaskMe.DEFAULT_MASK_VALUE);
            }

            @Test
            @DisplayName("Should process placeholder replacement")
            void shouldProcessPlaceholderReplacement() {
                // Given
                String maskValue = "{name}@masked.com";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "email");

                // Then
                assertThat(result).isEqualTo("Ahmed@masked.com");
            }

            @Test
            @DisplayName("Should process multiple placeholder replacements")
            void shouldProcessMultiplePlaceholderReplacements() {
                // Given
                String maskValue = "User: {name}, Email: {email}";
                TestObject objectContainingMaskedField = new TestObject("Jane", "jane@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "description");

                // Then
                assertThat(result).isEqualTo("User: Jane, Email: jane@test.com");
            }

            @Test
            @DisplayName("Should handle mask value without placeholders")
            void shouldHandleMaskValueWithoutPlaceholders() {
                // Given
                String maskValue = "CONFIDENTIAL";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("CONFIDENTIAL");
            }
        }

        @Nested
        @DisplayName("Null Handling Tests")
        class NullHandlingTests {

            @Test
            @DisplayName("Should return default mask value when mask value is null and target is String")
            void shouldReturnDefaultMaskValueWhenMaskValueIsNullAndTargetIsString() {
                // Given
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(null, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo(MaskMe.DEFAULT_MASK_VALUE);
            }

            @Test
            @DisplayName("Should return null when mask value is null and target is not String")
            void shouldReturnNullWhenMaskValueIsNullAndTargetIsNotString() {
                // Given
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(null, Integer.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isNull();
            }

            @Test
            @DisplayName("Should handle null containing object gracefully")
            void shouldHandleNullobjectContainingMaskedFieldGracefully() {
                // Given
                String maskValue = "test value";

                // When
                Object result = converter.convert(maskValue, String.class, null, null, "field");

                // Then
                assertThat(result).isEqualTo("test value");
            }

            @Test
            @DisplayName("Should handle placeholder with null containing object")
            void shouldHandlePlaceholderWithNullobjectContainingMaskedField() {
                // Given
                String maskValue = "[name]@masked.com";

                // When
                Object result = converter.convert(maskValue, String.class, null, null, "field");

                // Then
                assertThat(result).isEqualTo("[name]@masked.com"); // Placeholder unchanged
            }
        }

        @Nested
        @DisplayName("Non-String Type Tests")
        class NonStringTypeTests {

            @Test
            @DisplayName("Should return null for non-String target types")
            void shouldReturnNullForNonStringTargetTypes() {
                // Given
                String maskValue = "test";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When & Then
                assertThat(converter.convert(maskValue, Integer.class, null, objectContainingMaskedField, "field")).isNull();
                assertThat(converter.convert(maskValue, Object.class, null, objectContainingMaskedField, "field")).isNull();
                assertThat(converter.convert(maskValue, StringBuilder.class, null, objectContainingMaskedField, "field")).isNull();
            }
        }

        @Nested
        @DisplayName("Edge Cases Tests")
        class EdgeCasesTests {

            @Test
            @DisplayName("Should handle special characters in mask value")
            void shouldHandleSpecialCharactersInMaskValue() {
                // Given
                String maskValue = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("!@#$%^&*()_+-=[]{}|;':\",./<>?");
            }

            @Test
            @DisplayName("Should handle unicode characters in mask value")
            void shouldHandleUnicodeCharactersInMaskValue() {
                // Given
                String maskValue = "测试数据αβγδε🚀🎉";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("测试数据αβγδε🚀🎉");
            }

            @Test
            @DisplayName("Should handle very long mask values")
            void shouldHandleVeryLongMaskValues() {
                // Given
                String maskValue = "MASK".repeat(1000);
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo(maskValue);
            }

            @Test
            @DisplayName("Should handle empty placeholder")
            void shouldHandleEmptyPlaceholder() {
                // Given
                String maskValue = "[]@masked.com";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("[]@masked.com"); // Empty placeholder unchanged
            }

            @Test
            @DisplayName("Should handle malformed placeholders")
            void shouldHandleMalformedPlaceholders() {
                // Given
                String maskValue = "[incomplete@masked.com";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("[incomplete@masked.com"); // Malformed placeholder unchanged
            }

            @Test
            @DisplayName("Should handle nested placeholders")
            void shouldHandleNestedPlaceholders() {
                // Given
                String maskValue = "[[name]]@masked.com";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isNotNull();
                // Result depends on MaskMeFieldAccessUtil implementation
            }
        }

        @Nested
        @DisplayName("Parameter Handling Tests")
        class ParameterHandlingTests {

            @Test
            @DisplayName("Should ignore original value parameter")
            void shouldIgnoreOriginalValueParameter() {
                // Given
                String maskValue = "test";
                String originalValue = "original";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result = converter.convert(maskValue, String.class, originalValue, objectContainingMaskedField, "field");

                // Then
                assertThat(result).isEqualTo("test"); // Original value ignored
            }

            @Test
            @DisplayName("Should ignore field name parameter")
            void shouldIgnoreFieldNameParameter() {
                // Given
                String maskValue = "test";
                TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com");

                // When
                Object result1 = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field1");
                Object result2 = converter.convert(maskValue, String.class, null, objectContainingMaskedField, "field2");

                // Then
                assertThat(result1).isEqualTo("test");
                assertThat(result2).isEqualTo("test");
                assertThat(result1).isEqualTo(result2); // Field name doesn't affect result
            }
        }
    }

    // Test helper classes
    private record TestObject(String name, String email) {
    }
}