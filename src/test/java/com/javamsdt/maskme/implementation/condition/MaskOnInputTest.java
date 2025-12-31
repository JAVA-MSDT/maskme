package com.javamsdt.maskme.implementation.condition;

import com.javamsdt.maskme.api.condition.MaskCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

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
        @DisplayName("Should set input values from map correctly")
        void shouldSetInputValuesFromMapCorrectly() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "testInput",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "testConfirmation"
            );

            // When
            condition.setInput(inputs);

            // Then - Verify by testing shouldMask behavior
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle empty input map")
        void shouldHandleEmptyInputMap() {
            // Given
            Map<String, Object> emptyInputs = Map.of();

            // When
            condition.setInput(emptyInputs);

            // Then - Should not throw exception and shouldMask should return false
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle map with only input key")
        void shouldHandleMapWithOnlyInputKey() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "testInput"
            );

            // When
            condition.setInput(inputs);

            // Then - Should handle gracefully
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle map with only confirmation key")
        void shouldHandleMapWithOnlyConfirmationKey() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "testConfirmation"
            );

            // When
            condition.setInput(inputs);

            // Then - Should handle gracefully
            assertThat(condition.shouldMask("anyValue", new Object())).isFalse();
        }

        @Test
        @DisplayName("Should handle map with irrelevant keys")
        void shouldHandleMapWithIrrelevantKeys() {
            // Given
            Map<String, Object> inputs = Map.of(
                "irrelevantKey", "irrelevantValue",
                "anotherKey", "anotherValue"
            );

            // When
            condition.setInput(inputs);

            // Then - Should ignore irrelevant keys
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
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MASK",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MASK"
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when inputs match case-insensitively")
        void shouldReturnTrueWhenInputsMatchCaseInsensitively() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "mask",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MASK"
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when inputs do not match")
        void shouldReturnFalseWhenInputsDoNotMatch() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MASK",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "NOMASK"
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when input is null")
        void shouldReturnFalseWhenInputIsNull() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MASK"
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when expected input is null")
        void shouldReturnFalseWhenExpectedInputIsNull() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MASK"
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should ignore field value and containing object parameters")
        void shouldIgnoreFieldValueAndContainingObjectParameters() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MATCH",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MATCH"
            );
            condition.setInput(inputs);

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
        @DisplayName("Should handle null values in input map")
        void shouldHandleNullValuesInInputMap() {
            // Given
            Map<String, Object> inputs = new HashMap<>();
            inputs.put(MaskOnInput.MASK_ON_INPUT_ONE_KEY, null);
            inputs.put(MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MASK");

            // When
            condition.setInput(inputs);

            // Then - Should handle null gracefully
            assertThat(condition.shouldMask("fieldValue", new TestObject())).isFalse();
        }

        @Test
        @DisplayName("Should handle empty string inputs")
        void shouldHandleEmptyStringInputs() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, ""
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue(); // Empty strings should match
        }

        @Test
        @DisplayName("Should handle whitespace-only inputs")
        void shouldHandleWhitespaceOnlyInputs() {
            // Given
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "   ",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "   "
            );
            condition.setInput(inputs);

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
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, specialInput,
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, specialInput
            );
            condition.setInput(inputs);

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
            Map<String, Object> inputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, unicodeInput,
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, unicodeInput
            );
            condition.setInput(inputs);

            // When
            boolean result = condition.shouldMask("fieldValue", new TestObject());

            // Then
            assertThat(result).isTrue();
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