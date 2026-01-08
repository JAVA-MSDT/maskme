package com.javamsdt.maskme.implementation.condition;

import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for MaskMeOnInput condition class.
 * Tests input comparison logic, runtime configuration scenarios,
 * and edge cases for conditional masking behavior.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskMeOnInput Tests")
class MaskOnInputTest {

    private static final String EXPECTED_INPUT = "maskMe";
    private MaskMeOnInput condition;

    @BeforeEach
    void setUp() {
        condition = new MaskMeOnInput();
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("Input Setting Tests")
    class InputSettingTests {

        @Test
        @DisplayName("Should set input value from String correctly")
        void shouldSetInputValueFromStringCorrectly() {
            // Given
            // When
            condition.setInput(EXPECTED_INPUT);

            // Then - Verify by testing shouldMask behavior
            assertThat(condition.shouldMask("anyValue", new Object())).isTrue();
        }

        @Test
        @DisplayName("Should handle null input")
        void shouldHandleNullInput() {
            // Given
            Object input = null;

            // When
            condition.setInput(input);

            // Then - Should not throw exception and shouldMask should return false
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle non-string input")
        void shouldHandleNonStringInput() {
            // Given
            Integer input = 123;

            // When
            condition.setInput(input);

            // Then - Should ignore non-string input
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle empty string input")
        void shouldHandleEmptyStringInput() {
            // Given
            String input = "";

            // When
            condition.setInput(input);

            // Then - Should handle empty strings
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }
    }

    @Nested
    @DisplayName("Masking Decision Tests")
    class MaskingDecisionTests {

        @Test
        @DisplayName("Should return true when inputs match case-sensitively")
        void shouldReturnTrueWhenInputsMatchCaseSensitively() {
            // Given
            condition.setInput(EXPECTED_INPUT);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when inputs match case-insensitively")
        void shouldReturnTrueWhenInputsMatchCaseInsensitively() {
            // Given
            condition.setInput("MaskME");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when inputs do not match")
        void shouldReturnFalseWhenInputsDoNotMatch() {
            // Given
            condition.setInput("MASK");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when input is null")
        void shouldReturnFalseWhenInputIsNull() {
            // Given
            condition.setInput(null);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when expected input is null")
        void shouldReturnFalseWhenExpectedInputIsNull() {
            // Given
            condition.setInput("MASK");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should ignore field value and containing object parameters")
        void shouldIgnoreFieldValueAndContainingObjectParameters() {
            // Given
            condition.setInput(EXPECTED_INPUT);

            // When
            boolean result1 = condition.shouldMask(null, null);
            boolean result2 = condition.shouldMask("someValue", new TestObject());
            boolean result3 = condition.shouldMask(123, new ComplexObject("test", 456));

            // Then - All should return true regardless of parameters
            assertThat(result1).isTrue();
            assertThat(result2).isTrue();
            assertThat(result3).isTrue();
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle empty string inputs")
        void shouldHandleEmptyStringInputs() {
            // Given
            condition.setInput("");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle special characters in inputs")
        void shouldHandleSpecialCharactersInInputs() {
            // Given
            String specialInput = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
            condition.setInput(specialInput);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle unicode characters in inputs")
        void shouldHandleUnicodeCharactersInInputs() {
            // Given
            String unicodeInput = "测试输入αβγδε🚀🎉";
            condition.setInput(unicodeInput);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle object input types gracefully")
        void shouldHandleObjectInputTypesGracefully() {
            // Given - Various object types
            condition.setInput(new TestObject());

            // When
            boolean result1 = condition.shouldMask("fieldValue", new TestObject());

            // Given - Array input
            condition.setInput(new String[]{"test"});
            boolean result2 = condition.shouldMask("fieldValue", new TestObject());

            // Then - Should return false for non-string inputs
            assertThat(result1).isFalse();
            assertThat(result2).isFalse();
        }
    }

    // Test helper classes
    private static class TestObject {
        private final String name = "testName";
        private final int value = 42;

        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }
    }

    private static class ComplexObject {
        private final String description;
        private final int number;

        public ComplexObject(String description, int number) {
            this.description = description;
            this.number = number;
        }

        public String getDescription() {
            return description;
        }

        public int getNumber() {
            return number;
        }
    }
}