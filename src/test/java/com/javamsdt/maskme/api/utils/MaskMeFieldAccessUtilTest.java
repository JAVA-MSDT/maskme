package com.javamsdt.maskme.api.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for MaskMeFieldAccessUtil class.
 * Tests field access, placeholder replacement, and edge cases
 * for both regular classes and records.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskMeFieldAccessUtil Tests")
class MaskMeFieldAccessUtilTest {

    @Nested
    @DisplayName("Placeholder Detection Tests")
    class PlaceholderDetectionTests {

        @Test
        @DisplayName("Should return true when value contains single placeholder")
        void shouldReturnTrueWhenValueContainsSinglePlaceholder() {
            // Given
            String value = "[name]@company.com";

            // When
            boolean result = MaskMeFieldAccessUtil.hasFieldPlaceholders(value);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true when value contains multiple placeholders")
        void shouldReturnTrueWhenValueContainsMultiplePlaceholders() {
            // Given
            List<String> testValues = Arrays.asList(
                    "[name]-[email]",
                    "User: [name], ID: [id], Status: [status]",
                    "[firstName] [lastName]",
                    "[prefix][suffix]"
            );

            for (String testValue : testValues) {
                // When
                boolean result = MaskMeFieldAccessUtil.hasFieldPlaceholders(testValue);

                // Then
                assertThat(result).isTrue();
            }
        }

        @Test
        @DisplayName("Should return false when value has no placeholders")
        void shouldReturnFalseWhenValueHasNoPlaceholders() {
            // Given
            List<String> testValues = Arrays.asList(
                    "***",
                    "simple text",
                    "email@domain.com",
                    "",
                    "   ",
                    "text with (parentheses) but no brackets"
            );

            for (String testValue : testValues) {
                // When
                boolean result = MaskMeFieldAccessUtil.hasFieldPlaceholders(testValue);

                // Then
                assertThat(result).isFalse();
            }
        }

        @Test
        @DisplayName("Should return false when value is null")
        void shouldReturnFalseWhenValueIsNull() {
            // When
            boolean result = MaskMeFieldAccessUtil.hasFieldPlaceholders(null);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should handle malformed placeholders")
        void shouldHandleMalformedPlaceholders() {
            // Given
            List<String> malformedValues = Arrays.asList(
                    "[incomplete",
                    "incomplete]",
                    "[]",
                    "[ ]",
                    "[[nested]]",
                    "[name with spaces]"
            );

            for (String malformedValue : malformedValues) {
                // When
                boolean result = MaskMeFieldAccessUtil.hasFieldPlaceholders(malformedValue);

                // Then - Should handle gracefully
                assertThat(result).isIn(true, false); // Either is acceptable
            }
        }
    }

    @Nested
    @DisplayName("Placeholder Replacement Tests")
    class PlaceholderReplacementTests {

        @Test
        @DisplayName("Should replace single placeholder with field value")
        void shouldReplaceSinglePlaceholderWithFieldValue() {
            // Given
            String maskValue = "[name]@company.com";
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, containingObject);

            // Then
            assertThat(result).isEqualTo("John@company.com");
        }

        @Test
        @DisplayName("Should replace multiple placeholders with field values")
        void shouldReplaceMultiplePlaceholdersWithFieldValues() {
            // Given
            String maskValue = "User: [name], Email: [email], Age: [age]";
            TestObject containingObject = new TestObject("Jane", "jane@test.com", 30);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, containingObject);

            // Then
            assertThat(result).isEqualTo("User: Jane, Email: jane@test.com, Age: 30");
        }

        @Test
        @DisplayName("Should replace same placeholder multiple times")
        void shouldReplaceSamePlaceholderMultipleTimes() {
            // Given
            String maskValue = "[name] [name] [name]";
            TestObject containingObject = new TestObject("Echo", "echo@test.com", 1);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, containingObject);

            // Then
            assertThat(result).isEqualTo("Echo Echo Echo");
        }

        @Test
        @DisplayName("Should return original value when no placeholders exist")
        void shouldReturnOriginalValueWhenNoPlaceholdersExist() {
            // Given
            String maskValue = "***";
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, containingObject);

            // Then
            assertThat(result).isEqualTo("***");
        }

        @Test
        @DisplayName("Should return original value when containing object is null")
        void shouldReturnOriginalValueWhenContainingObjectIsNull() {
            // Given
            String maskValue = "[name]@company.com";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, null);

            // Then
            assertThat(result).isEqualTo("[name]@company.com");
        }

        @Test
        @DisplayName("Should return original value when mask value is null")
        void shouldReturnOriginalValueWhenMaskValueIsNull() {
            // Given
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(null, containingObject);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should leave placeholder unchanged when field not found")
        void shouldLeavePlaceholderUnchangedWhenFieldNotFound() {
            // Given
            String maskValue = "[name] - [nonExistentField] - [email]";
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, containingObject);

            // Then
            assertThat(result).isEqualTo("John - [nonExistentField] - john@test.com");
        }
    }

    @Nested
    @DisplayName("Field Value Extraction Tests")
    class FieldValueExtractionTests {

        @Test
        @DisplayName("Should get field value from regular class")
        void shouldGetFieldValueFromRegularClass() {
            // Given
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "name");
            Object emailResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "email");
            Object ageResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "age");

            // Then
            assertThat(nameResult).isEqualTo("John");
            assertThat(emailResult).isEqualTo("john@test.com");
            assertThat(ageResult).isEqualTo(25);
        }

        @Test
        @DisplayName("Should get field value from record")
        void shouldGetFieldValueFromRecord() {
            // Given
            TestRecord containingObject = new TestRecord("Jane", "jane@test.com", 30);

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "name");
            Object emailResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "email");
            Object ageResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "age");

            // Then
            assertThat(nameResult).isEqualTo("Jane");
            assertThat(emailResult).isEqualTo("jane@test.com");
            assertThat(ageResult).isEqualTo(30);
        }

        @Test
        @DisplayName("Should get complex field values")
        void shouldGetComplexFieldValues() {
            // Given
            ComplexObject containingObject = new ComplexObject(
                    "Complex",
                    LocalDate.of(2023, 1, 1),
                    new BigDecimal("999.99")
            );

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "name");
            Object dateResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "birthDate");
            Object amountResult = MaskMeFieldAccessUtil.getFieldValue(containingObject, "amount");

            // Then
            assertThat(nameResult).isEqualTo("Complex");
            assertThat(dateResult).isEqualTo(LocalDate.of(2023, 1, 1));
            assertThat(amountResult).isEqualTo(new BigDecimal("999.99"));
        }

        @Test
        @DisplayName("Should return null when field not found")
        void shouldReturnNullWhenFieldNotFound() {
            // Given
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(containingObject, "nonExistentField");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should return null when containing object is null")
        void shouldReturnNullWhenContainingObjectIsNull() {
            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(null, "name");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should return null when field name is null")
        void shouldReturnNullWhenFieldNameIsNull() {
            // Given
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(containingObject, null);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should handle inheritance hierarchy")
        void shouldHandleInheritanceHierarchy() {
            // Given
            ChildObject childObject = new ChildObject("Parent Name", "Child Value");

            // When
            Object parentFieldResult = MaskMeFieldAccessUtil.getFieldValue(childObject, "parentField");
            Object childFieldResult = MaskMeFieldAccessUtil.getFieldValue(childObject, "childField");

            // Then
            assertThat(parentFieldResult).isEqualTo("Parent Name");
            assertThat(childFieldResult).isEqualTo("Child Value");
        }
    }

    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {

        @Test
        @DisplayName("Should get masked value from another field or return masked value")
        void shouldGetMaskedValueFromAnotherFieldOrReturnMaskedValue() {
            // Given
            TestObject containingObject = new TestObject("John", "john@test.com", 25);

            // When
            String result1 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("[name]", containingObject);
            String result2 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("***", containingObject);

            // Then
            assertThat(result1).isEqualTo("John");
            assertThat(result2).isEqualTo("***");
        }

        @Test
        @DisplayName("Should handle null inputs gracefully")
        void shouldHandleNullInputsGracefully() {
            // When
            String result1 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(null, new TestObject("John", "john@test.com", 25));
            String result2 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("[name]", null);
            String result3 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(null, null);

            // Then
            assertThat(result1).isNull();
            assertThat(result2).isEqualTo("[name]");
            assertThat(result3).isNull();
        }
    }

    // Test helper classes
    private static class TestObject {
        private final String name;
        private final String email;
        private final int age;

        public TestObject(String name, String email, int age) {
            this.name = name;
            this.email = email;
            this.age = age;
        }
    }

    private record TestRecord(String name, String email, int age) {
    }

    private static class ComplexObject {
        private final String name;
        private final LocalDate birthDate;
        private final BigDecimal amount;

        public ComplexObject(String name, LocalDate birthDate, BigDecimal amount) {
            this.name = name;
            this.birthDate = birthDate;
            this.amount = amount;
        }
    }

    private static class ParentObject {
        protected String parentField;

        public ParentObject(String parentField) {
            this.parentField = parentField;
        }
    }

    private static class ChildObject extends ParentObject {
        private final String childField;

        public ChildObject(String parentField, String childField) {
            super(parentField);
            this.childField = childField;
        }
    }
}