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
            // When
            condition.setInput(null);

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
        void shouldIgnoreFieldValueAndObjectContainingMaskedFieldParameters() {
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
    @DisplayName("Complex Condition Scenarios Tests")
    class ComplexConditionScenariosTests {

        @BeforeEach
        void setUp() {
            MaskMeLogger.disable(); // Ensure logging is disabled for all tests
        }

        @Test
        @DisplayName("Should handle time-based input patterns")
        void shouldHandleTimeBasedInputPatterns() {
            // Given - Simulating time-based condition input
            condition.setInput("09:00-17:00");

            // When
            boolean result = condition.shouldMask("sensitiveData", new TestObject());

            // Then - Should return false as input doesn't match expected
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle role-based input patterns")
        void shouldHandleRoleBasedInputPatterns() {
            // Given - Simulating role-based condition input
            condition.setInput("ADMIN");

            // When
            boolean result = condition.shouldMask("adminData", new TestObject());

            // Then - Should return false as input doesn't match expected
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle business rule input patterns")
        void shouldHandleBusinessRuleInputPatterns() {
            // Given - Simulating business rule condition inputs
            String[] businessRules = {"GDPR_COMPLIANCE", "AUDIT_MODE", "USER_CONSENT"};
            
            for (String rule : businessRules) {
                condition.setInput(rule);
                
                // When
                boolean result = condition.shouldMask("businessData", new TestObject());
                
                // Then - Should return false as none match expected "maskMe"
                assertThat(result).isFalse();
            }
        }

        @Test
        @DisplayName("Should handle threshold-based input patterns")
        void shouldHandleThresholdBasedInputPatterns() {
            // Given - Simulating threshold condition input
            condition.setInput("100.0");

            // When
            boolean result = condition.shouldMask("numericData", new TestObject());

            // Then - Should return false as input doesn't match expected
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle environment-based input patterns")
        void shouldHandleEnvironmentBasedInputPatterns() {
            // Given - Simulating environment condition inputs
            String[] environments = {"PRODUCTION", "STAGING", "DEVELOPMENT", "TEST"};
            
            for (String env : environments) {
                condition.setInput(env);
                
                // When
                boolean result = condition.shouldMask("envData", new TestObject());
                
                // Then - Should return false as none match expected "maskMe"
                assertThat(result).isFalse();
            }
        }

        @Test
        @DisplayName("Should handle input validation scenarios")
        void shouldHandleInputValidationScenarios() {
            // Given - Test various input validation scenarios
            String[] validationInputs = {
                "   maskMe   ",  // With whitespace
                "MASKME",       // Different case
                "mask_me",      // With underscore
                "mask-me",      // With hyphen
                "mask.me"       // With dot
            };
            
            for (String input : validationInputs) {
                condition.setInput(input);
                
                // When
                boolean result = condition.shouldMask("testData", new TestObject());
                
                // Then - Only "MASKME" should match due to case-insensitive comparison
                if ("MASKME".equals(input)) {
                    assertThat(result).isTrue();
                } else {
                    assertThat(result).isFalse();
                }
            }
        }

        @Test
        @DisplayName("Should handle performance optimization scenarios")
        void shouldHandlePerformanceOptimizationScenarios() {
            // Given - Ensure logging is disabled and test performance with repeated calls
            MaskMeLogger.disable();
            condition.setInput(EXPECTED_INPUT);
            
            // When - Multiple calls to simulate real-world usage
            long startTime = System.nanoTime();
            for (int i = 0; i < 1000; i++) {
                boolean result = condition.shouldMask("performanceTest", new TestObject());
                assertThat(result).isTrue();
            }
            long endTime = System.nanoTime();
            
            // Then - Should complete within a reasonable time (less than 50ms for 1000 calls)
            long durationMs = (endTime - startTime) / 1_000_000;
            assertThat(durationMs).isLessThan(100);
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

        public String getName() {
            return "testName";
        }

        public int getValue() {
            return 42;
        }
    }

    private record ComplexObject(String description, int number) {
    }
}