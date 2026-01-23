package io.github.javamsdt.maskme.implementation.condition;

import io.github.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for AlwaysMaskMeCondition class.
 * Tests unconditional masking behavior across various scenarios
 * and data types to ensure consistent security behavior.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("AlwaysMaskMeCondition Tests")
class AlwaysMaskMeConditionTest {

    private AlwaysMaskMeCondition condition;

    @BeforeEach
    void setUp() {
        condition = new AlwaysMaskMeCondition();
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("ShouldMask Method Tests")
    class ShouldMaskMethodTests {

        @Test
        @DisplayName("Should always return true regardless of field value")
        void shouldAlwaysReturnTrueRegardlessOfFieldValue() {
            // Given
            Object fieldValue = "sensitive data";
            Object objectContainingMaskedField = new TestObject("test", 123);

            // When
            boolean result = condition.shouldMask(fieldValue, objectContainingMaskedField);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when field value is null")
        void shouldReturnTrueWhenFieldValueIsNull() {
            // Given
            Object fieldValue = null;
            Object objectContainingMaskedField = new TestObject("test", 123);

            // When
            boolean result = condition.shouldMask(fieldValue, objectContainingMaskedField);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when containing object is null")
        void shouldReturnTrueWhenObjectContainingMaskedFieldIsNull() {
            // Given
            Object fieldValue = "sensitive information";
            Object objectContainingMaskedField = null;

            // When
            boolean result = condition.shouldMask(fieldValue, objectContainingMaskedField);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when both parameters are null")
        void shouldReturnTrueWhenBothParametersAreNull() {
            // Given
            Object fieldValue = null;
            Object objectContainingMaskedField = null;

            // When
            boolean result = condition.shouldMask(fieldValue, objectContainingMaskedField);

            // Then
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("Different Data Types Tests")
    class DifferentDataTypesTests {

        @Test
        @DisplayName("Should return true for string field values")
        void shouldReturnTrueForStringFieldValues() {
            // Given
            List<String> testStrings = Arrays.asList(
                    "password123",
                    "user@email.com",
                    "",
                    "   ",
                    "special!@#$%characters",
                    "unicode测试🚀"
            );

            for (String testString : testStrings) {
                // When
                boolean result = condition.shouldMask(testString, new TestObject("test", 1));

                // Then
                assertThat(result).isTrue();
            }
        }

        @Test
        @DisplayName("Should return true for numeric field values")
        void shouldReturnTrueForNumericFieldValues() {
            // Given
            List<Object> numericValues = Arrays.asList(
                    42,
                    3.14159,
                    -100L,
                    new BigDecimal("999.99"),
                    Float.MAX_VALUE,
                    Double.MIN_VALUE
            );

            for (Object numericValue : numericValues) {
                // When
                boolean result = condition.shouldMask(numericValue, new TestObject("test", 1));

                // Then
                assertThat(result).isTrue();
            }
        }

        @Test
        @DisplayName("Should return true for date and time field values")
        void shouldReturnTrueForDateAndTimeFieldValues() {
            // Given
            List<Object> dateTimeValues = Arrays.asList(
                    LocalDate.now(),
                    LocalDate.of(1990, 1, 1),
                    java.time.Instant.now(),
                    new java.util.Date()
            );

            for (Object dateTimeValue : dateTimeValues) {
                // When
                boolean result = condition.shouldMask(dateTimeValue, new TestObject("test", 1));

                // Then
                assertThat(result).isTrue();
            }
        }

        @Test
        @DisplayName("Should return true for boolean field values")
        void shouldReturnTrueForBooleanFieldValues() {
            // When
            boolean result1 = condition.shouldMask(true, new TestObject("test", 1));
            boolean result2 = condition.shouldMask(false, new TestObject("test", 1));
            boolean result3 = condition.shouldMask(Boolean.TRUE, new TestObject("test", 1));
            boolean result4 = condition.shouldMask(Boolean.FALSE, new TestObject("test", 1));

            // Then
            assertThat(result1).isTrue();
            assertThat(result2).isTrue();
            assertThat(result3).isTrue();
            assertThat(result4).isTrue();
        }

        @Test
        @DisplayName("Should return true for collection field values")
        void shouldReturnTrueForCollectionFieldValues() {
            // Given
            List<Object> collectionValues = Arrays.asList(
                    Arrays.asList("item1", "item2", "item3"),
                    List.of(),
                    new String[]{"array", "elements"},
                    new int[]{1, 2, 3, 4, 5}
            );

            for (Object collectionValue : collectionValues) {
                // When
                boolean result = condition.shouldMask(collectionValue, new TestObject("test", 1));

                // Then
                assertThat(result).isTrue();
            }
        }
    }

    @Nested
    @DisplayName("Different Containing Object Types Tests")
    class DifferentObjectContainingMaskedFieldTypesTests {

        @Test
        @DisplayName("Should return true with simple containing objects")
        void shouldReturnTrueWithSimpleObjectContainingMaskedFields() {
            // Given
            List<Object> objectContainingMaskedFields = Arrays.asList(
                    new TestObject("simple", 42),
                    new ComplexObject("complex", LocalDate.now(), new BigDecimal("100.50")),
                    "string as containing object",
                    123,
                    true
            );

            for (Object objectContainingMaskedField : objectContainingMaskedFields) {
                // When
                boolean result = condition.shouldMask("sensitive", objectContainingMaskedField);

                // Then
                assertThat(result).isTrue();
            }
        }

        @Test
        @DisplayName("Should return true with nested containing objects")
        void shouldReturnTrueWithNestedObjectContainingMaskedFields() {
            // Given
            TestObject innerObject = new TestObject("inner", 1);
            ComplexObject outerObject = new ComplexObject("outer", LocalDate.now(), new BigDecimal("50.25"));
            outerObject.setNestedObject(innerObject);

            // When
            boolean result = condition.shouldMask("field value", outerObject);

            // Then
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("Consistency Tests")
    class ConsistencyTests {

        @Test
        @DisplayName("Should return consistent results for multiple calls")
        void shouldReturnConsistentResultsForMultipleCalls() {
            // Given
            Object fieldValue = "consistent test";
            Object objectContainingMaskedField = new TestObject("consistency", 999);

            // When
            boolean result1 = condition.shouldMask(fieldValue, objectContainingMaskedField);
            boolean result2 = condition.shouldMask(fieldValue, objectContainingMaskedField);
            boolean result3 = condition.shouldMask(fieldValue, objectContainingMaskedField);

            // Then
            assertThat(result1).isTrue();
            assertThat(result2).isTrue();
            assertThat(result3).isTrue();
            assertThat(result1).isEqualTo(result2).isEqualTo(result3);
        }

        @Test
        @DisplayName("Should return true regardless of parameter order or values")
        void shouldReturnTrueRegardlessOfParameterOrderOrValues() {
            // Given
            Object value1 = "first";
            Object value2 = "second";
            Object obj1 = new TestObject("obj1", 1);
            Object obj2 = new TestObject("obj2", 2);

            // When
            boolean result1 = condition.shouldMask(value1, obj1);
            boolean result2 = condition.shouldMask(value2, obj2);
            boolean result3 = condition.shouldMask(obj1, value1); // Swapped parameters
            boolean result4 = condition.shouldMask(obj2, value2); // Swapped parameters

            // Then
            assertThat(result1).isTrue();
            assertThat(result2).isTrue();
            assertThat(result3).isTrue();
            assertThat(result4).isTrue();
        }
    }

    // Test helper classes
    private record TestObject(String name, int value) {
    }

    private static class ComplexObject {
        private final String description;
        private final LocalDate date;
        private final BigDecimal amount;
        private Object nestedObject;

        public ComplexObject(String description, LocalDate date, BigDecimal amount) {
            this.description = description;
            this.date = date;
            this.amount = amount;
        }

        public String getDescription() {
            return description;
        }

        public LocalDate getDate() {
            return date;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public Object getNestedObject() {
            return nestedObject;
        }

        public void setNestedObject(Object nestedObject) {
            this.nestedObject = nestedObject;
        }
    }
}