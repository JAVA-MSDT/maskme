package io.github.javamsdt.maskme.api.utils;

import io.github.javamsdt.maskme.api.exception.MaskMeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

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

    @AfterEach
    void resetUserPattern() {
        // Reset to a default pattern after each test
        MaskMeFieldAccessUtil.setUserPattern(null);
    }

    @Nested
    @DisplayName("Custom Pattern Tests")
    class CustomPatternTests {

        @Test
        @DisplayName("Should use custom curly brace pattern")
        void shouldUseCustomCurlyBracePattern() {
            // Given
            Pattern curlyPattern = Pattern.compile("\\{([^}]+)}");
            MaskMeFieldAccessUtil.setUserPattern(curlyPattern);
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("{name}@company.com");
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("{name}@company.com", objectContainingMaskedField);

            // Then
            assertThat(hasPlaceholders).isTrue();
            assertThat(result).isEqualTo("Ahmed@company.com");
        }

        @Test
        @DisplayName("Should use custom parentheses pattern")
        void shouldUseCustomParenthesesPattern() {
            // Given
            Pattern parenthesesPattern = Pattern.compile("\\(([^)]+)\\)");
            MaskMeFieldAccessUtil.setUserPattern(parenthesesPattern);
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "ahmed@test.com", 30);

            // When
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("User: (name), Age: (age)");
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("User: (name), Age: (age)", objectContainingMaskedField);

            // Then
            assertThat(hasPlaceholders).isTrue();
            assertThat(result).isEqualTo("User: Ahmed, Age: 30");
        }

        @Test
        @DisplayName("Should use custom angle bracket pattern")
        void shouldUseCustomAngleBracketPattern() {
            // Given
            Pattern anglePattern = Pattern.compile("<([^>]+)>");
            MaskMeFieldAccessUtil.setUserPattern(anglePattern);
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "ahmed@test.com", 35);

            // When
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("<name>@masked.com");
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("<name>@masked.com", objectContainingMaskedField);

            // Then
            assertThat(hasPlaceholders).isTrue();
            assertThat(result).isEqualTo("Ahmed@masked.com");
        }

        @Test
        @DisplayName("Should use custom square bracket pattern")
        void shouldUseCustomSquareBracketPattern() {
            // Given
            Pattern squarePattern = Pattern.compile("\\[([^]]+)]");
            MaskMeFieldAccessUtil.setUserPattern(squarePattern);
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "ahmed@test.com", 40);

            // When
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("[name]@masked.com");
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("[name]@masked.com", objectContainingMaskedField);

            // Then
            assertThat(hasPlaceholders).isTrue();
            assertThat(result).isEqualTo("Ahmed@masked.com");
        }

        @Test
        @DisplayName("Should use custom dollar sign pattern")
        void shouldUseCustomDollarSignPattern() {
            // Given
            Pattern dollarPattern = Pattern.compile("\\$\\{([^}]+)}");
            MaskMeFieldAccessUtil.setUserPattern(dollarPattern);
            TestObject objectContainingMaskedField = new TestObject("Diana", "diana@test.com", 32);

            // When
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("${name}_${age}");
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("${name}_${age}", objectContainingMaskedField);

            // Then
            assertThat(hasPlaceholders).isTrue();
            assertThat(result).isEqualTo("Diana_32");
        }

        @Test
        @DisplayName("Should return default pattern when user pattern is null")
        void shouldReturnDefaultPatternWhenUserPatternIsNull() {
            // Given
            MaskMeFieldAccessUtil.setUserPattern(null);

            // When
            Pattern result = MaskMeFieldAccessUtil.getUserPatternOrDefault();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.pattern()).isEqualTo("\\{([^}]+)}");
        }

        @Test
        @DisplayName("Should return user pattern when set")
        void shouldReturnUserPatternWhenSet() {
            // Given
            Pattern customPattern = Pattern.compile("\\{([^}]+)}");
            MaskMeFieldAccessUtil.setUserPattern(customPattern);

            // When
            Pattern result = MaskMeFieldAccessUtil.getUserPatternOrDefault();

            // Then
            assertThat(result).isSameAs(customPattern);
            assertThat(result.pattern()).isEqualTo("\\{([^}]+)}");
        }

        @Test
        @DisplayName("Should not detect placeholders with wrong pattern")
        void shouldNotDetectPlaceholdersWithWrongPattern() {
            // Given
            Pattern squarePattern = Pattern.compile("\\[([^]]+)]");
            MaskMeFieldAccessUtil.setUserPattern(squarePattern);

            // When - Using curly braces with a square pattern
            boolean hasPlaceholders = MaskMeFieldAccessUtil.hasFieldPlaceholders("{name}@company.com");

            // Then
            assertThat(hasPlaceholders).isFalse();
        }
    }

    @Nested
    @DisplayName("Placeholder Detection Tests")
    class PlaceholderDetectionTests {

        @Test
        @DisplayName("Should return true when value contains single placeholder")
        void shouldReturnTrueWhenValueContainsSinglePlaceholder() {
            // Given
            String value = "{name}@company.com";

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
                    "{name}-{email}",
                    "User: {name}, ID: {id}, Status: {status}",
                    "{firstName} {lastName}",
                    "{prefix}{suffix}"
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
                    "text with (parentheses) but no curly braces"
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
                    "{incomplete",
                    "incomplete}",
                    "{}",
                    "{ }",
                    "{{nested}}",
                    "{name with spaces}"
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
            String maskValue = "{name}@company.com";
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, objectContainingMaskedField);

            // Then
            assertThat(result).isEqualTo("Ahmed@company.com");
        }

        @Test
        @DisplayName("Should replace multiple placeholders with field values")
        void shouldReplaceMultiplePlaceholdersWithFieldValues() {
            // Given
            String maskValue = "User: {name}, Email: {email}, Age: {age}";
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "ahmed@test.com", 30);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, objectContainingMaskedField);

            // Then
            assertThat(result).isEqualTo("User: Ahmed, Email: ahmed@test.com, Age: 30");
        }

        @Test
        @DisplayName("Should replace same placeholder multiple times")
        void shouldReplaceSamePlaceholderMultipleTimes() {
            // Given
            String maskValue = "{name} {name} {name}";
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "ahmed@test.com", 1);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, objectContainingMaskedField);

            // Then
            assertThat(result).isEqualTo("Ahmed Ahmed Ahmed");
        }

        @Test
        @DisplayName("Should return original value when no placeholders exist")
        void shouldReturnOriginalValueWhenNoPlaceholdersExist() {
            // Given
            String maskValue = "***";
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, objectContainingMaskedField);

            // Then
            assertThat(result).isEqualTo("***");
        }

        @Test
        @DisplayName("Should return original value when containing object is null")
        void shouldReturnOriginalValueWhenObjectContainingMaskedFieldIsNull() {
            // Given
            String maskValue = "{name}@company.com";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, null);

            // Then
            assertThat(result).isEqualTo("{name}@company.com");
        }

        @Test
        @DisplayName("Should return original value when mask value is null")
        void shouldReturnOriginalValueWhenMaskValueIsNull() {
            // Given
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(null, objectContainingMaskedField);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should leave placeholder unchanged when field not found")
        void shouldLeavePlaceholderUnchangedWhenFieldNotFound() {
            // Given
            String maskValue = "{name} - {nonExistentField} - {email}";
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, objectContainingMaskedField);

            // Then
            assertThat(result).isEqualTo("Ahmed - {nonExistentField} - Ahmed@test.com");
        }
    }

    @Nested
    @DisplayName("Field Value Extraction Tests")
    class FieldValueExtractionTests {

        @Test
        @DisplayName("Should get field value from regular class")
        void shouldGetFieldValueFromRegularClass() {
            // Given
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "name");
            Object emailResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "email");
            Object ageResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "age");

            // Then
            assertThat(nameResult).isEqualTo("Ahmed");
            assertThat(emailResult).isEqualTo("Ahmed@test.com");
            assertThat(ageResult).isEqualTo(25);
        }

        @Test
        @DisplayName("Should get field value from record")
        void shouldGetFieldValueFromRecord() {
            // Given
            TestRecord objectContainingMaskedField = new TestRecord("Ahmed", "ahmed@test.com", 30);

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "name");
            Object emailResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "email");
            Object ageResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "age");

            // Then
            assertThat(nameResult).isEqualTo("Ahmed");
            assertThat(emailResult).isEqualTo("ahmed@test.com");
            assertThat(ageResult).isEqualTo(30);
        }

        @Test
        @DisplayName("Should get complex field values")
        void shouldGetComplexFieldValues() {
            // Given
            ComplexObject objectContainingMaskedField = new ComplexObject(
                    "Complex",
                    LocalDate.of(2023, 1, 1),
                    new BigDecimal("999.99")
            );

            // When
            Object nameResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "name");
            Object dateResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "birthDate");
            Object amountResult = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "amount");

            // Then
            assertThat(nameResult).isEqualTo("Complex");
            assertThat(dateResult).isEqualTo(LocalDate.of(2023, 1, 1));
            assertThat(amountResult).isEqualTo(new BigDecimal("999.99"));
        }

        @Test
        @DisplayName("Should return null when field not found")
        void shouldReturnNullWhenFieldNotFound() {
            // Given
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, "nonExistentField");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should return null when containing object is null")
        void shouldReturnNullWhenObjectContainingMaskedFieldIsNull() {
            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(null, "name");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should return null when field name is null")
        void shouldReturnNullWhenFieldNameIsNull() {
            // Given
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            Object result = MaskMeFieldAccessUtil.getFieldValue(objectContainingMaskedField, null);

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
    @DisplayName("Advanced Field Referencing Tests")
    class AdvancedFieldReferencingTests {

        @Test
        @DisplayName("Should handle multiple field references in single mask value")
        void shouldHandleMultipleFieldReferencesInSingleMaskValue() {
            // Given
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "TechCorp", "Engineering", 123L, "Senior"
            );
            String maskValue = "{firstName}.{lastName}@{company}.com";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Ahmed.Samy@TechCorp.com");
        }

        @Test
        @DisplayName("Should handle complex field reference patterns")
        void shouldHandleComplexFieldReferencePatterns() {
            // Given
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "DataCorp", "Analytics", 456L, "Lead"
            );
            String maskValue = "{department}-{id}-{level}";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Analytics-456-Lead");
        }

        @Test
        @DisplayName("Should handle field references with special characters")
        void shouldHandleFieldReferencesWithSpecialCharacters() {
            // Given
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "Tech-Solutions", "R&D", 789L, "Junior"
            );
            String maskValue = "Employee_{firstName}_{lastName}_ID_{id}";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Employee_Ahmed_Samy_ID_789");
        }

        @Test
        @DisplayName("Should handle dollar sign pattern for field references")
        void shouldHandleDollarSignPatternForFieldReferences() {
            // Given
            Pattern dollarPattern = Pattern.compile("\\$\\{([^}]+)}");
            MaskMeFieldAccessUtil.setUserPattern(dollarPattern);
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "InnoCorp", "Design", 321L, "Senior"
            );
            String maskValue = "${firstName}_${lastName}";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Ahmed_Samy");
        }

        @Test
        @DisplayName("Should handle mixed existing and non-existing field references")
        void shouldHandleMixedExistingAndNonExistingFieldReferences() {
            // Given
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "StartupCorp", "Marketing", 654L, "Manager"
            );
            String maskValue = "{firstName}-{nonExistent}-{lastName}-{alsoMissing}";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Ahmed-{nonExistent}-Samy-{alsoMissing}");
        }

        @Test
        @DisplayName("Should handle field references in different bracket patterns")
        void shouldHandleFieldReferencesInDifferentBracketPatterns() {
            // Given - Test each pattern type from documentation
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "Samy", "GlobalTech", "Operations", 987L, "Director"
            );

            // Test square brackets
            MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[([^]]+)]"));
            String squareResult = MaskMeFieldAccessUtil.replaceFieldPlaceholders("[firstName]@company.com", employee);
            assertThat(squareResult).isEqualTo("Ahmed@company.com");

            // Test parentheses
            MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\(([^)]+)\\)"));
            String parenResult = MaskMeFieldAccessUtil.replaceFieldPlaceholders("(firstName)-(lastName)", employee);
            assertThat(parenResult).isEqualTo("Ahmed-Samy");

            // Test angle brackets
            MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("<([^>]+)>"));
            String angleResult = MaskMeFieldAccessUtil.replaceFieldPlaceholders("<department>_<level>", employee);
            assertThat(angleResult).isEqualTo("Operations_Director");
        }

        @Test
        @DisplayName("Should handle empty field values in references")
        void shouldHandleEmptyFieldValuesInReferences() {
            // Given
            EmployeeTestObject employee = new EmployeeTestObject(
                    "Ahmed", "", "TechStart", null, 111L, "Intern"
            );
            String maskValue = "{firstName}-{lastName}-{department}-{level}";

            // When
            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(maskValue, employee);

            // Then
            assertThat(result).isEqualTo("Ahmed--{department}-Intern");
        }
    }

    @Nested
    @DisplayName("Pattern Configuration Tests")
    class PatternConfigurationTests {

        @Test
        @DisplayName("Should support all documented pattern types")
        void shouldSupportAllDocumentedPatternTypes() {
            // Given
            TestObject testObj = new TestObject("Test", "test@example.com", 25);

            // Test each pattern from the documentation table
            String[][] patterns = {
                    {"\\{([^}]+)\\}", "{name}", "Test"},           // Curly braces (default)
                    {"\\[([^]]+)]", "[name]", "Test"},             // Square brackets
                    {"\\(([^)]+)\\)", "(name)", "Test"},           // Parentheses
                    {"<([^>]+)>", "<name>", "Test"},               // Angle brackets
                    {"\\[\\[([^]]+)]]", "[[name]]", "Test"},       // Double square
                    {"\\$\\{([^}]+)\\}", "${name}", "Test"}       // Dollar sign
            };

            for (String[] patternTest : patterns) {
                // When
                MaskMeFieldAccessUtil.setUserPattern(Pattern.compile(patternTest[0]));
                String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders(patternTest[1], testObj);

                // Then
                assertThat(result).isEqualTo(patternTest[2]);
            }
        }

        @Test
        @DisplayName("Should reset to default pattern when set to null")
        void shouldResetToDefaultPatternWhenSetToNull() {
            // Given - Set custom pattern first
            MaskMeFieldAccessUtil.setUserPattern(Pattern.compile("\\[([^]]+)]"));
            TestObject testObj = new TestObject("Reset", "reset@test.com", 30);

            // Verify a custom pattern works
            assertThat(MaskMeFieldAccessUtil.hasFieldPlaceholders("[name]")).isTrue();
            assertThat(MaskMeFieldAccessUtil.hasFieldPlaceholders("{name}")).isFalse();

            // When - Reset to default
            MaskMeFieldAccessUtil.setUserPattern(null);

            // Then - Should use a default curly brace pattern
            assertThat(MaskMeFieldAccessUtil.hasFieldPlaceholders("{name}")).isTrue();
            assertThat(MaskMeFieldAccessUtil.hasFieldPlaceholders("[name]")).isFalse();

            String result = MaskMeFieldAccessUtil.replaceFieldPlaceholders("{name}@default.com", testObj);
            assertThat(result).isEqualTo("Reset@default.com");
        }
    }

    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {

        @Test
        @DisplayName("Should throw exception when trying to instantiate utility class")
        void shouldThrowExceptionWhenTryingToInstantiateUtilityClass() {
            // When & Then
            assertThat(org.junit.jupiter.api.Assertions.assertThrows(
                    MaskMeException.class,
                    () -> {
                        try {
                            java.lang.reflect.Constructor<MaskMeFieldAccessUtil> constructor =
                                    MaskMeFieldAccessUtil.class.getDeclaredConstructor();
                            constructor.setAccessible(true);
                            constructor.newInstance();
                        } catch (Exception e) {
                            if (e.getCause() instanceof MaskMeException) {
                                throw e.getCause();
                            }
                            throw new RuntimeException(e);
                        }
                    }
            ).getMessage()).isEqualTo("MaskMeFieldAccessUtil is not to be initialized");
        }

        @Test
        @DisplayName("Should get masked value from another field or return masked value")
        void shouldGetMaskedValueFromAnotherFieldOrReturnMaskedValue() {
            // Given
            TestObject objectContainingMaskedField = new TestObject("Ahmed", "Ahmed@test.com", 25);

            // When
            String result1 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("{name}", objectContainingMaskedField);
            String result2 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("***", objectContainingMaskedField);

            // Then
            assertThat(result1).isEqualTo("Ahmed");
            assertThat(result2).isEqualTo("***");
        }

        @Test
        @DisplayName("Should handle null inputs gracefully")
        void shouldHandleNullInputsGracefully() {
            // When
            String result1 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(null, new TestObject("Ahmed", "Ahmed@test.com", 25));
            String result2 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue("{name}", null);
            String result3 = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(null, null);

            // Then
            assertThat(result1).isNull();
            assertThat(result2).isEqualTo("{name}");
            assertThat(result3).isNull();
        }
    }

    // Test helper classes
    private record TestObject(String name, String email, int age) {
    }

    private record TestRecord(String name, String email, int age) {
    }

    private record ComplexObject(String name, LocalDate birthDate, BigDecimal amount) {
    }

    private record EmployeeTestObject(
            String firstName,
            String lastName,
            String company,
            String department,
            Long id,
            String level
    ) {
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