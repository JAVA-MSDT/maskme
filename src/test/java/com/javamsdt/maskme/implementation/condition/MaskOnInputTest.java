package com.javamsdt.maskme.implementation.condition;

import com.javamsdt.maskme.api.condition.MaskCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for MaskOnInput condition class.
 * Tests input comparison logic, runtime configuration scenarios,
 * and edge cases for conditional masking behavior.
 * 
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskOnInput Tests")
class MaskOnInputTest {

    private MaskOnInput condition;

    @BeforeEach
    void setUp() {
        condition = new MaskOnInput();
    }

    @Nested
    @DisplayName("Input Setting Tests")
    class InputSettingTests {

        @Test
        @DisplayName("Should set input value from String correctly")
        void shouldSetInputValueFromStringCorrectly() {
            // Given
            String input = "testInput";

            // When
            condition.setInput(input);
            condition.setExpectedInput("testInput");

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
            condition.setExpectedInput("test");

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
            condition.setExpectedInput("test");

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
            condition.setExpectedInput("");

            // Then - Should handle empty strings
            assertThat(condition.shouldMask("anyValue", new Object())).isTrue();
        }

        @Test
        @DisplayName("Should set expected input correctly")
        void shouldSetExpectedInputCorrectly() {
            // Given
            String expectedInput = "expectedValue";

            // When
            condition.setExpectedInput(expectedInput);
            condition.setInput("expectedValue");

            // Then - Should match when both are set correctly
            assertThat(condition.shouldMask("anyValue", new Object())).isTrue();
        }
    }

    @Nested
    @DisplayName("Masking Decision Tests")
    class MaskingDecisionTests {

        @Test
        @DisplayName("Should return true when inputs match case-sensitively")
        void shouldReturnTrueWhenInputsMatchCaseSensitively() {
            // Given
            condition.setInput("MASK");
            condition.setExpectedInput("MASK");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when inputs match case-insensitively")
        void shouldReturnTrueWhenInputsMatchCaseInsensitively() {
            // Given
            condition.setInput("mask");
            condition.setExpectedInput("MASK");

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
            condition.setExpectedInput("NOMASK");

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
            condition.setExpectedInput("MASK");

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
            condition.setExpectedInput(null);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should ignore field value and containing object parameters")
        void shouldIgnoreFieldValueAndContainingObjectParameters() {
            // Given
            condition.setInput("MATCH");
            condition.setExpectedInput("MATCH");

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
            condition.setExpectedInput("");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue(); // Empty strings should match
        }

        @Test
        @DisplayName("Should handle whitespace-only inputs")
        void shouldHandleWhitespaceOnlyInputs() {
            // Given
            condition.setInput("   ");
            condition.setExpectedInput("   ");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue(); // Whitespace strings should match
        }

        @Test
        @DisplayName("Should handle special characters in inputs")
        void shouldHandleSpecialCharactersInInputs() {
            // Given
            String specialInput = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
            condition.setInput(specialInput);
            condition.setExpectedInput(specialInput);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should handle unicode characters in inputs")
        void shouldHandleUnicodeCharactersInInputs() {
            // Given
            String unicodeInput = "测试输入αβγδε🚀🎉";
            condition.setInput(unicodeInput);
            condition.setExpectedInput(unicodeInput);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should handle case insensitive matching with mixed case")
        void shouldHandleCaseInsensitiveMatchingWithMixedCase() {
            // Given
            condition.setInput("MiXeD cAsE");
            condition.setExpectedInput("mixed CASE");

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should handle object input types gracefully")
        void shouldHandleObjectInputTypesGracefully() {
            // Given - Various object types
            condition.setInput(new TestObject());
            condition.setExpectedInput("test");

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

    @Nested
    @DisplayName("Constants Tests")
    class ConstantsTests {

        @Test
        @DisplayName("Should have correct constant values")
        void shouldHaveCorrectConstantValues() {
            // Then
            assertThat(MaskOnInput.MASK_ON_INPUT_ONE_KEY).isEqualTo("inputOne");
            assertThat(MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY).isEqualTo("inputOneConfirmation");
        }
    }

    // Test helper classes
    private static class TestObject {
        private String name = "testName";
        private int value = 42;

        public String getName() { return name; }
        public int getValue() { return value; }
    }

    private static class ComplexObject {
        private String description;
        private int number;

        public ComplexObject(String description, int number) {
            this.description = description;
            this.number = number;
        }

        public String getDescription() { return description; }
        public int getNumber() { return number; }
    }
}