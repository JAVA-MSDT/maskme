package com.javamsdt.maskme;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.condition.MaskCondition;
import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskCondition;
import com.javamsdt.maskme.implementation.condition.MaskOnInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Comprehensive test suite for MaskMeProcessor class.
 * Tests all core functionality including regular classes, records, nested objects,
 * circular references, and edge cases.
 * 
 * @author Ahmed Samy
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MaskMeProcessor Tests")
class MaskMeProcessorTest {

    private MaskMeProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new MaskMeProcessor();
    }

    @Nested
    @DisplayName("Process Method Tests")
    class ProcessMethodTests {

        @Test
        @DisplayName("Should return null when input is null")
        void shouldReturnNullWhenInputIsNull() {
            // When
            Object result = processor.process(null);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Should process regular class with masked fields")
        void shouldProcessRegularClassWithMaskedFields() {
            // Given
            TestClass testClass = new TestClass("John Doe", "john@example.com");

            // When
            TestClass result = processor.process(testClass);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isNotSameAs(testClass);
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getEmail()).isEqualTo("john@example.com"); // Not masked
        }

        @Test
        @DisplayName("Should process record with masked fields")
        void shouldProcessRecordWithMaskedFields() {
            // Given
            TestRecord testRecord = new TestRecord("Jane Doe", "jane@example.com");

            // When
            TestRecord result = processor.process(testRecord);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isNotSameAs(testRecord);
            assertThat(result.name()).isEqualTo("****");
            assertThat(result.email()).isEqualTo("jane@example.com"); // Not masked
        }

        @Test
        @DisplayName("Should handle nested objects with masking")
        void shouldHandleNestedObjectsWithMasking() {
            // Given
            TestClass innerClass = new TestClass("Inner Name", "inner@example.com");
            NestedTestClass nestedClass = new NestedTestClass("Outer Name", innerClass);

            // When
            NestedTestClass result = processor.process(nestedClass);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getTestClass()).isNotNull();
            assertThat(result.getTestClass().getName()).isEqualTo("****");
        }

        @Test
        @DisplayName("Should handle circular references gracefully")
        void shouldHandleCircularReferencesGracefully() {
            // Given
            CircularTestClass obj1 = new CircularTestClass("Object1");
            CircularTestClass obj2 = new CircularTestClass("Object2");
            obj1.setReference(obj2);
            obj2.setReference(obj1); // Create circular reference

            // When & Then
            assertDoesNotThrow(() -> {
                CircularTestClass result = processor.process(obj1);
                assertThat(result).isNotNull();
            });
        }

        @Test
        @DisplayName("Should skip objects without MaskMe annotations")
        void shouldSkipObjectsWithoutMaskMeAnnotations() {
            // Given
            PlainClass plainClass = new PlainClass("Plain Name", "plain@example.com");

            // When
            PlainClass result = processor.process(plainClass);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Plain Name"); // Unchanged
            assertThat(result.getEmail()).isEqualTo("plain@example.com"); // Unchanged
        }

        @Test
        @DisplayName("Should handle inheritance hierarchy")
        void shouldHandleInheritanceHierarchy() {
            // Given
            ChildClass childClass = new ChildClass("Child Name", "child@example.com", "Child Value");

            // When
            ChildClass result = processor.process(childClass);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****"); // Masked from parent
            assertThat(result.getChildField()).isEqualTo("****"); // Masked from child
            assertThat(result.getEmail()).isEqualTo("child@example.com"); // Not masked
        }
    }

    @Nested
    @DisplayName("Condition Input Management Tests")
    class ConditionInputManagementTests {

        @Test
        @DisplayName("Should clear condition inputs properly")
        void shouldClearConditionInputsProperly() {
            // Given
            Map<String, Object> inputs = Map.of("key", "value");
            processor.setConditionInput(MaskOnInput.class, inputs);

            // When
            processor.clearInputs();

            // Then - Should not throw exception when clearing again
            assertDoesNotThrow(() -> processor.clearInputs());
        }

        @Test
        @DisplayName("Should handle multiple condition inputs")
        void shouldHandleMultipleConditionInputs() {
            // Given
            Map<String, Object> maskOnInputs = Map.of(
                MaskOnInput.MASK_ON_INPUT_ONE_KEY, "MASK",
                MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "MASK"
            );

            try {
                // When
                processor.setConditionInput(MaskOnInput.class, maskOnInputs);

                // Then - Should not throw exception
                assertDoesNotThrow(() -> processor.clearInputs());
            } finally {
                processor.clearInputs();
            }
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle objects with different field types")
        void shouldHandleObjectsWithDifferentFieldTypes() {
            // Given
            ComplexTypeRecord complexRecord = new ComplexTypeRecord(
                "Test Name",
                LocalDate.of(2023, 1, 1),
                new BigDecimal("100.50")
            );

            // When
            ComplexTypeRecord result = processor.process(complexRecord);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("****");
            assertThat(result.birthDate()).isEqualTo(LocalDate.of(1900, 1, 1));
            assertThat(result.amount()).isEqualTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Should handle failed condition instantiation gracefully")
        void shouldHandleFailedConditionInstantiationGracefully() {
            // Given
            InvalidConditionRecord invalidRecord = new InvalidConditionRecord("Test");

            // When
            InvalidConditionRecord result = processor.process(invalidRecord);

            // Then - Should return original object when processing fails
            assertThat(result).isNotNull();
            assertThat(result).isSameAs(invalidRecord); // Returns original object
            assertThat(result.name()).isEqualTo("Test"); // Unchanged
        }

        @Test
        @DisplayName("Should handle empty objects")
        void shouldHandleEmptyObjects() {
            // Given
            EmptyClass emptyClass = new EmptyClass();

            // When
            EmptyClass result = processor.process(emptyClass);

            // Then
            assertThat(result).isNotNull();
        }
    }

    // Test helper classes and records
    private static class TestClass {
        @MaskMe(conditions = {AlwaysMaskCondition.class})
        private String name;
        private String email;

        public TestClass() {}

        public TestClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public record TestRecord(
        @MaskMe(conditions = {AlwaysMaskCondition.class}) String name,
        String email
    ) {}


    private static class NestedTestClass {
        @MaskMe(conditions = {AlwaysMaskCondition.class})
        private String name;
        private TestClass testClass;

        public NestedTestClass() {}

        public NestedTestClass(String name, TestClass testClass) {
            this.name = name;
            this.testClass = testClass;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public TestClass getTestClass() { return testClass; }
        public void setTestClass(TestClass testClass) { this.testClass = testClass; }
    }

    private static class CircularTestClass {
        @MaskMe(conditions = {AlwaysMaskCondition.class})
        private String name;
        private CircularTestClass reference;

        public CircularTestClass() {}

        public CircularTestClass(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public CircularTestClass getReference() { return reference; }
        public void setReference(CircularTestClass reference) { this.reference = reference; }
    }

    private static class PlainClass {
        private String name;
        private String email;

        public PlainClass() {}

        public PlainClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    private static class ParentClass {
        @MaskMe(conditions = {AlwaysMaskCondition.class})
        protected String name;
        protected String email;

        public ParentClass() {}

        public ParentClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    private static class ChildClass extends ParentClass {
        @MaskMe(conditions = {AlwaysMaskCondition.class})
        private String childField;

        public ChildClass() {}

        public ChildClass(String name, String email, String childField) {
            super(name, email);
            this.childField = childField;
        }

        public String getChildField() { return childField; }
        public void setChildField(String childField) { this.childField = childField; }
    }

    public record ComplexTypeRecord(
        @MaskMe(conditions = {AlwaysMaskCondition.class}) String name,
        @MaskMe(conditions = {AlwaysMaskCondition.class}, maskValue = "1900-01-01") LocalDate birthDate,
        @MaskMe(conditions = {AlwaysMaskCondition.class}, maskValue = "0") BigDecimal amount
    ) {}

    private static class EmptyClass {
        public EmptyClass() {}
    }

    // Invalid condition for testing error handling
    private static class InvalidCondition implements MaskCondition {
        // No default constructor - will cause instantiation failure
        public InvalidCondition(String param) {}
        
        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return false;
        }
    }

    public record InvalidConditionRecord(
        @MaskMe(conditions = {InvalidCondition.class}) String name
    ) {}
}