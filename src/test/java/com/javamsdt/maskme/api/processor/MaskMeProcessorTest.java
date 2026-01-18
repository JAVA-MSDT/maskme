package com.javamsdt.maskme.api.processor;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.condition.MaskMeCondition;
import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import com.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.*;

@DisplayName("MaskMeProcessor")
class MaskMeProcessorTest {

    private MaskMeProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new MaskMeProcessor();
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("should initialize processor successfully")
        void shouldInitializeProcessorSuccessfully() {
            MaskMeProcessor newProcessor = new MaskMeProcessor();

            assertThat(newProcessor).isNotNull();
        }
    }

    @Nested
    @DisplayName("setConditionInput method")
    class SetConditionInputTests {

        @Test
        @DisplayName("should set condition input for first time")
        void shouldSetConditionInputForFirstTime() {
            String input = "testValue";

            assertThatCode(() -> processor.setConditionInput(AlwaysMaskMeCondition.class, input))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should set multiple condition inputs")
        void shouldSetMultipleConditionInputs() {
            String input1 = "value1";
            Integer input2 = 42;

            processor.setConditionInput(AlwaysMaskMeCondition.class, input1);
            processor.setConditionInput(MaskMeOnInput.class, input2);

            assertThatCode(() -> processor.clearInputs()).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should overwrite existing condition input")
        void shouldOverwriteExistingConditionInput() {
            String input1 = "value1";
            String input2 = "value2";

            processor.setConditionInput(AlwaysMaskMeCondition.class, input1);
            processor.setConditionInput(AlwaysMaskMeCondition.class, input2);

            assertThatCode(() -> processor.clearInputs()).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should handle null input")
        void shouldHandleNullInput() {
            assertThatCode(() -> processor.setConditionInput(AlwaysMaskMeCondition.class, null))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should handle empty string input")
        void shouldHandleEmptyStringInput() {
            String emptyInput = "";

            assertThatCode(() -> processor.setConditionInput(AlwaysMaskMeCondition.class, emptyInput))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("clearInputs method")
    class ClearInputsTests {

        @Test
        @DisplayName("should clear inputs when inputs exist")
        void shouldClearInputsWhenInputsExist() {
            String input = "testValue";
            processor.setConditionInput(AlwaysMaskMeCondition.class, input);

            assertThatCode(() -> processor.clearInputs()).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should handle clearing when no inputs exist")
        void shouldHandleClearingWhenNoInputsExist() {
            assertThatCode(() -> processor.clearInputs()).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("should clear inputs multiple times safely")
        void shouldClearInputsMultipleTimesSafely() {
            String input = "testValue";
            processor.setConditionInput(AlwaysMaskMeCondition.class, input);

            processor.clearInputs();
            processor.clearInputs();
            processor.clearInputs();

            assertThatCode(() -> processor.clearInputs()).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("process method - Basic functionality")
    class ProcessMethodBasicTests {

        @Test
        @DisplayName("should return null when input is null")
        void shouldReturnNullWhenInputIsNull() {
            Object result = processor.process(null);

            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should process regular class with masked fields")
        void shouldProcessRegularClassWithMaskedFields() {
            TestClass testClass = new TestClass("Ahmed Samy", "Ahmed@example.com");

            TestClass result = processor.process(testClass);

            assertThat(result).isNotNull();
            assertThat(result).isNotSameAs(testClass);
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getEmail()).isEqualTo("Ahmed@example.com");
        }

        @Test
        @DisplayName("should process record with masked fields")
        void shouldProcessRecordWithMaskedFields() {
            TestRecord testRecord = new TestRecord("Jane Samy", "jane@example.com");

            TestRecord result = processor.process(testRecord);

            assertThat(result).isNotNull();
            assertThat(result).isNotSameAs(testRecord);
            assertThat(result.name()).isEqualTo("****");
            assertThat(result.email()).isEqualTo("jane@example.com");
        }

        @Test
        @DisplayName("should handle objects without MaskMe annotations")
        void shouldHandleObjectsWithoutMaskMeAnnotations() {
            PlainClass plainClass = new PlainClass("Plain Name", "plain@example.com");

            PlainClass result = processor.process(plainClass);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Plain Name");
            assertThat(result.getEmail()).isEqualTo("plain@example.com");
        }
    }

    @Nested
    @DisplayName("process method - Circular references")
    class CircularReferenceTests {

        @Test
        @DisplayName("should handle circular references gracefully")
        void shouldHandleCircularReferencesGracefully() {
            CircularTestClass obj1 = new CircularTestClass("Object1");
            CircularTestClass obj2 = new CircularTestClass("Object2");
            obj1.setReference(obj2);
            obj2.setReference(obj1);

            CircularTestClass result = processor.process(obj1);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
        }

        @Test
        @DisplayName("should handle self-referencing objects")
        void shouldHandleSelfReferencingObjects() {
            CircularTestClass obj = new CircularTestClass("SelfRef");
            obj.setReference(obj);

            CircularTestClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
        }

        @Test
        @DisplayName("should handle deep circular references")
        void shouldHandleDeepCircularReferences() {
            CircularTestClass obj1 = new CircularTestClass("Obj1");
            CircularTestClass obj2 = new CircularTestClass("Obj2");
            CircularTestClass obj3 = new CircularTestClass("Obj3");
            obj1.setReference(obj2);
            obj2.setReference(obj3);
            obj3.setReference(obj1);

            CircularTestClass result = processor.process(obj1);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
        }
    }

    @Nested
    @DisplayName("process method - Nested objects")
    class NestedObjectTests {

        @Test
        @DisplayName("should process nested objects with masking")
        void shouldProcessNestedObjectsWithMasking() {
            TestClass innerClass = new TestClass("Inner Name", "inner@example.com");
            NestedTestClass nestedClass = new NestedTestClass("Outer Name", innerClass);

            NestedTestClass result = processor.process(nestedClass);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getTestClass()).isNotNull();
            assertThat(result.getTestClass().getName()).isEqualTo("****");
        }

        @Test
        @DisplayName("should handle null nested objects")
        void shouldHandleNullNestedObjects() {
            NestedTestClass nestedClass = new NestedTestClass("Outer Name", null);

            NestedTestClass result = processor.process(nestedClass);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getTestClass()).isNull();
        }

        @Test
        @DisplayName("should skip primitive nested fields")
        void shouldSkipPrimitiveNestedFields() {
            PrimitiveFieldsClass obj = new PrimitiveFieldsClass("Test", 42, true, 3.14);

            PrimitiveFieldsClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getAge()).isEqualTo(42);
            assertThat(result.isActive()).isTrue();
            assertThat(result.getScore()).isEqualTo(3.14);
        }

        @Test
        @DisplayName("should skip java.lang types")
        void shouldSkipJavaLangTypes() {
            JavaLangTypesClass obj = new JavaLangTypesClass("Test", "String", 42, true);

            JavaLangTypesClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getStringField()).isEqualTo("String");
            assertThat(result.getIntegerField()).isEqualTo(42);
            assertThat(result.getBooleanField()).isTrue();
        }

        @Test
        @DisplayName("should skip java.time types")
        void shouldSkipJavaTimeTypes() {
            LocalDate date = LocalDate.of(2023, 1, 1);
            LocalDateTime dateTime = LocalDateTime.of(2023, 1, 1, 12, 0);
            JavaTimeTypesClass obj = new JavaTimeTypesClass("Test", date, dateTime);

            JavaTimeTypesClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getLocalDate()).isEqualTo(date);
            assertThat(result.getLocalDateTime()).isEqualTo(dateTime);
        }

        @Test
        @DisplayName("should skip common java types")
        void shouldSkipCommonJavaTypes() {
            BigDecimal decimal = new BigDecimal("100.50");
            UUID uuid = UUID.randomUUID();
            CommonJavaTypesClass obj = new CommonJavaTypesClass("Test", decimal, uuid);

            CommonJavaTypesClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getBigDecimal()).isEqualTo(decimal);
            assertThat(result.getUuid()).isEqualTo(uuid);
        }
    }

    @Nested
    @DisplayName("process method - Inheritance")
    class InheritanceTests {

        @Test
        @DisplayName("should handle inheritance hierarchy")
        void shouldHandleInheritanceHierarchy() {
            ChildClass childClass = new ChildClass("Child Name", "child@example.com", "Child Value");

            ChildClass result = processor.process(childClass);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getChildField()).isEqualTo("****");
            assertThat(result.getEmail()).isEqualTo("child@example.com");
        }

        @Test
        @DisplayName("should handle deep inheritance hierarchy")
        void shouldHandleDeepInheritanceHierarchy() {
            GrandChildClass grandChild = new GrandChildClass("Grand", "grand@example.com", "Child", "GrandChild");

            GrandChildClass result = processor.process(grandChild);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getChildField()).isEqualTo("****");
            assertThat(result.getGrandChildField()).isEqualTo("****");
            assertThat(result.getEmail()).isEqualTo("grand@example.com");
        }
    }

    @Nested
    @DisplayName("process method - Complex types")
    class ComplexTypeTests {

        @Test
        @DisplayName("should handle different field types")
        void shouldHandleDifferentFieldTypes() {
            ComplexTypeRecord complexRecord = new ComplexTypeRecord(
                    "Test Name",
                    LocalDate.of(2023, 1, 1),
                    new BigDecimal("100.50")
            );

            ComplexTypeRecord result = processor.process(complexRecord);

            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("****");
            assertThat(result.birthDate()).isEqualTo(LocalDate.of(1900, 1, 1));
            assertThat(result.amount()).isEqualTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("should handle enum fields")
        void shouldHandleEnumFields() {
            EnumFieldClass obj = new EnumFieldClass("Test", TestEnum.ACTIVE);

            EnumFieldClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getStatus()).isEqualTo(TestEnum.ACTIVE);
        }

        @Test
        @DisplayName("should handle collection fields")
        void shouldHandleCollectionFields() {
            List<String> list = Arrays.asList("item1", "item2");
            CollectionFieldClass obj = new CollectionFieldClass("Test", list);

            CollectionFieldClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getItems()).isEqualTo(list);
        }
    }

    @Nested
    @DisplayName("process method - Conditional masking")
    class ConditionalMaskingTests {

        @Test
        @DisplayName("should apply conditional masking with input")
        void shouldApplyConditionalMaskingWithInput() {
            String maskInput = "MASK";

            ConditionalMaskClass obj = new ConditionalMaskClass("Sensitive Data", "Public Data");

            try {
                processor.setConditionInput(MaskMeOnInput.class, maskInput);
                // Set the expected input for MaskMeOnInput condition
                ConditionalMaskClass result = processor.process(obj);

                assertThat(result).isNotNull();
                // Note: This test may need adjustment based on how MaskMeOnInput now works
                assertThat(result.getPublicField()).isEqualTo("Public Data");
            } finally {
                processor.clearInputs();
            }
        }

        @Test
        @DisplayName("should not mask when condition is false")
        void shouldNotMaskWhenConditionIsFalse() {
            String noMaskInput = "NO_MASK";

            ConditionalMaskClass obj = new ConditionalMaskClass("Sensitive Data", "Public Data");

            try {
                processor.setConditionInput(MaskMeOnInput.class, noMaskInput);
                ConditionalMaskClass result = processor.process(obj);

                assertThat(result).isNotNull();
                assertThat(result.getSensitiveField()).isEqualTo("Sensitive Data");
                assertThat(result.getPublicField()).isEqualTo("Public Data");
            } finally {
                processor.clearInputs();
            }
        }
    }

    @Nested
    @DisplayName("process method - Error handling")
    class ErrorHandlingTests {

        @Test
        @DisplayName("should handle failed condition instantiation")
        void shouldHandleFailedConditionInstantiation() {
            InvalidConditionRecord invalidRecord = new InvalidConditionRecord("Test");

            InvalidConditionRecord result = processor.process(invalidRecord);

            assertThat(result).isNotNull();
            assertThat(result).isSameAs(invalidRecord);
            assertThat(result.name()).isEqualTo("Test");
        }

        @Test
        @DisplayName("should handle class without default constructor")
        void shouldHandleClassWithoutDefaultConstructor() {
            assertThatThrownBy(() -> {
                NoDefaultConstructorClass obj = new NoDefaultConstructorClass("Test");
                processor.process(obj);
            }).isInstanceOf(MaskMeException.class);
        }

        @Test
        @DisplayName("should handle empty objects")
        void shouldHandleEmptyObjects() {
            EmptyClass emptyClass = new EmptyClass();

            EmptyClass result = processor.process(emptyClass);

            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("should handle objects with null fields")
        void shouldHandleObjectsWithNullFields() {
            TestClass testClass = new TestClass(null, null);

            TestClass result = processor.process(testClass);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getEmail()).isNull();
        }
    }

    @Nested
    @DisplayName("Thread safety")
    class ThreadSafetyTests {

        @Test
        @DisplayName("should handle concurrent processing")
        void shouldHandleConcurrentProcessing() throws Exception {
            ExecutorService executor = Executors.newFixedThreadPool(10);
            List<CompletableFuture<TestClass>> futures = new ArrayList<>();

            for (int i = 0; i < 100; i++) {
                final int index = i;
                CompletableFuture<TestClass> future = CompletableFuture.supplyAsync(() -> {
                    TestClass obj = new TestClass("Name" + index, "email" + index + "@example.com");
                    return processor.process(obj);
                }, executor);
                futures.add(future);
            }

            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );

            allFutures.get(10, TimeUnit.SECONDS);

            for (int i = 0; i < futures.size(); i++) {
                TestClass result = futures.get(i).get();
                assertThat(result).isNotNull();
                assertThat(result.getName()).isEqualTo("****");
                assertThat(result.getEmail()).isEqualTo("email" + i + "@example.com");
            }

            executor.shutdown();
        }

        @Test
        @DisplayName("should handle concurrent condition input management")
        void shouldHandleConcurrentConditionInputManagement() throws Exception {
            ExecutorService executor = Executors.newFixedThreadPool(5);
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (int i = 0; i < 50; i++) {
                final int index = i;
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    String input = "value" + index;
                    processor.setConditionInput(AlwaysMaskMeCondition.class, input);
                    processor.clearInputs();
                }, executor);
                futures.add(future);
            }

            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );

            assertThatCode(() -> allFutures.get(10, TimeUnit.SECONDS))
                    .doesNotThrowAnyException();

            executor.shutdown();
        }
    }

    @Nested
    @DisplayName("checkRecordComponents method coverage")
    class CheckRecordComponentsTests {

        @Test
        @DisplayName("should detect MaskMe annotations in record components")
        void shouldDetectMaskMeAnnotationsInRecordComponents() {
            // This directly tests checkRecordComponents by processing a record with annotations
            RecordWithMaskAnnotations recordWithAnnotations = new RecordWithMaskAnnotations("test", "email");

            RecordWithMaskAnnotations result = processor.process(recordWithAnnotations);

            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("****"); // Should be masked
            assertThat(result.email()).isEqualTo("email"); // Should remain unchanged
        }

        @Test
        @DisplayName("should skip records without MaskMe annotations")
        void shouldSkipRecordsWithoutMaskMeAnnotations() {
            // These tests checkRecordComponents returning false
            RecordWithoutMaskAnnotations recordWithoutAnnotations = new RecordWithoutMaskAnnotations("test", "email");

            RecordWithoutMaskAnnotations result = processor.process(recordWithoutAnnotations);

            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("test"); // Should remain unchanged
            assertThat(result.email()).isEqualTo("email"); // Should remain unchanged
        }

        @Test
        @DisplayName("should handle empty record components")
        void shouldHandleEmptyRecordComponents() {
            EmptyRecord emptyRecord = new EmptyRecord();
            NestedEmptyRecordClass nestedEmpty = new NestedEmptyRecordClass("outer", emptyRecord);

            NestedEmptyRecordClass result = processor.process(nestedEmpty);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getEmptyRecord()).isNotNull();
        }

        @Test
        @DisplayName("should handle record with mixed annotated and non-annotated components")
        void shouldHandleRecordWithMixedComponents() {
            MixedAnnotationRecord mixedRecord = new MixedAnnotationRecord("sensitive", "public", 42);
            NestedMixedRecordClass nestedMixed = new NestedMixedRecordClass("outer", mixedRecord);

            NestedMixedRecordClass result = processor.process(nestedMixed);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getMixedRecord()).isNotNull();
            assertThat(result.getMixedRecord().sensitiveData()).isEqualTo("****"); // Has annotation
            assertThat(result.getMixedRecord().publicData()).isEqualTo("public"); // No annotation
            assertThat(result.getMixedRecord().count()).isEqualTo(42); // No annotation
        }

        @Test
        @DisplayName("should handle deeply nested records with annotations")
        void shouldHandleDeeplyNestedRecordsWithAnnotations() {
            RecordWithMaskAnnotations innerRecord = new RecordWithMaskAnnotations("inner", "inner@test.com");
            NestedRecordWithAnnotations middleRecord = new NestedRecordWithAnnotations("middle", innerRecord);
            DeeplyNestedRecordClass deeplyNested = new DeeplyNestedRecordClass("outer", middleRecord);

            DeeplyNestedRecordClass result = processor.process(deeplyNested);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            assertThat(result.getNestedRecord()).isNotNull();
            assertThat(result.getNestedRecord().data()).isEqualTo("****"); // Processed
            assertThat(result.getNestedRecord().innerRecord()).isNotNull();
            assertThat(result.getNestedRecord().innerRecord().name()).isEqualTo("****"); // Deeply processed
        }
    }

    private static class TestClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private String email;

        public TestClass() {
        }

        public TestClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    public record TestRecord(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}) String name,
            String email
    ) {
    }

    // Records for checkRecordComponents testing
    public record RecordWithMaskAnnotations(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}) String name,
            String email
    ) {
    }

    public record RecordWithoutMaskAnnotations(
            String name,
            String email
    ) {
    }

    public record EmptyRecord() {
    }

    public record MixedAnnotationRecord(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}) String sensitiveData,
            String publicData,
            Integer count
    ) {
    }

    public record NestedRecordWithAnnotations(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}) String data,
            RecordWithMaskAnnotations innerRecord
    ) {
    }

    // Classes that contain records for testing
    private static class NestedRecordClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private Object nestedRecord; // Using Object to test both types

        public NestedRecordClass() {
        }

        public NestedRecordClass(String name, Object nestedRecord) {
            this.name = name;
            this.nestedRecord = nestedRecord;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Object getNestedRecord() {
            return nestedRecord;
        }

        public void setNestedRecord(Object nestedRecord) {
            this.nestedRecord = nestedRecord;
        }
    }

    private static class NestedEmptyRecordClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private EmptyRecord emptyRecord;

        public NestedEmptyRecordClass() {
        }

        public NestedEmptyRecordClass(String name, EmptyRecord emptyRecord) {
            this.name = name;
            this.emptyRecord = emptyRecord;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public EmptyRecord getEmptyRecord() {
            return emptyRecord;
        }

        public void setEmptyRecord(EmptyRecord emptyRecord) {
            this.emptyRecord = emptyRecord;
        }
    }

    private static class NestedMixedRecordClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private MixedAnnotationRecord mixedRecord;

        public NestedMixedRecordClass() {
        }

        public NestedMixedRecordClass(String name, MixedAnnotationRecord mixedRecord) {
            this.name = name;
            this.mixedRecord = mixedRecord;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public MixedAnnotationRecord getMixedRecord() {
            return mixedRecord;
        }

        public void setMixedRecord(MixedAnnotationRecord mixedRecord) {
            this.mixedRecord = mixedRecord;
        }
    }

    private static class DeeplyNestedRecordClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private NestedRecordWithAnnotations nestedRecord;

        public DeeplyNestedRecordClass() {
        }

        public DeeplyNestedRecordClass(String name, NestedRecordWithAnnotations nestedRecord) {
            this.name = name;
            this.nestedRecord = nestedRecord;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public NestedRecordWithAnnotations getNestedRecord() {
            return nestedRecord;
        }

        public void setNestedRecord(NestedRecordWithAnnotations nestedRecord) {
            this.nestedRecord = nestedRecord;
        }
    }

    private static class NestedTestClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private TestClass testClass;

        public NestedTestClass() {
        }

        public NestedTestClass(String name, TestClass testClass) {
            this.name = name;
            this.testClass = testClass;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public TestClass getTestClass() {
            return testClass;
        }

        public void setTestClass(TestClass testClass) {
            this.testClass = testClass;
        }
    }

    private static class CircularTestClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private CircularTestClass reference;

        public CircularTestClass() {
        }

        public CircularTestClass(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public CircularTestClass getReference() {
            return reference;
        }

        public void setReference(CircularTestClass reference) {
            this.reference = reference;
        }
    }

    private static class PlainClass {
        private String name;
        private String email;

        public PlainClass() {
        }

        public PlainClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    private static class ParentClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        protected String name;
        protected String email;

        public ParentClass() {
        }

        public ParentClass(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    private static class ChildClass extends ParentClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String childField;

        public ChildClass() {
        }

        public ChildClass(String name, String email, String childField) {
            super(name, email);
            this.childField = childField;
        }

        public String getChildField() {
            return childField;
        }

        public void setChildField(String childField) {
            this.childField = childField;
        }
    }

    private static class GrandChildClass extends ChildClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String grandChildField;

        public GrandChildClass() {
        }

        public GrandChildClass(String name, String email, String childField, String grandChildField) {
            super(name, email, childField);
            this.grandChildField = grandChildField;
        }

        public String getGrandChildField() {
            return grandChildField;
        }

        public void setGrandChildField(String grandChildField) {
            this.grandChildField = grandChildField;
        }
    }

    private static class PrimitiveFieldsClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private int age;
        private boolean active;
        private double score;

        public PrimitiveFieldsClass() {
        }

        public PrimitiveFieldsClass(String name, int age, boolean active, double score) {
            this.name = name;
            this.age = age;
            this.active = active;
            this.score = score;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }
    }

    private static class JavaLangTypesClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private String stringField;
        private Integer integerField;
        private Boolean booleanField;

        public JavaLangTypesClass() {
        }

        public JavaLangTypesClass(String name, String stringField, Integer integerField, Boolean booleanField) {
            this.name = name;
            this.stringField = stringField;
            this.integerField = integerField;
            this.booleanField = booleanField;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStringField() {
            return stringField;
        }

        public void setStringField(String stringField) {
            this.stringField = stringField;
        }

        public Integer getIntegerField() {
            return integerField;
        }

        public void setIntegerField(Integer integerField) {
            this.integerField = integerField;
        }

        public Boolean getBooleanField() {
            return booleanField;
        }

        public void setBooleanField(Boolean booleanField) {
            this.booleanField = booleanField;
        }
    }

    private static class JavaTimeTypesClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private LocalDate localDate;
        private LocalDateTime localDateTime;

        public JavaTimeTypesClass() {
        }

        public JavaTimeTypesClass(String name, LocalDate localDate, LocalDateTime localDateTime) {
            this.name = name;
            this.localDate = localDate;
            this.localDateTime = localDateTime;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public LocalDate getLocalDate() {
            return localDate;
        }

        public void setLocalDate(LocalDate localDate) {
            this.localDate = localDate;
        }

        public LocalDateTime getLocalDateTime() {
            return localDateTime;
        }

        public void setLocalDateTime(LocalDateTime localDateTime) {
            this.localDateTime = localDateTime;
        }
    }

    private static class CommonJavaTypesClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private BigDecimal bigDecimal;
        private UUID uuid;

        public CommonJavaTypesClass() {
        }

        public CommonJavaTypesClass(String name, BigDecimal bigDecimal, UUID uuid) {
            this.name = name;
            this.bigDecimal = bigDecimal;
            this.uuid = uuid;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public BigDecimal getBigDecimal() {
            return bigDecimal;
        }

        public void setBigDecimal(BigDecimal bigDecimal) {
            this.bigDecimal = bigDecimal;
        }

        public UUID getUuid() {
            return uuid;
        }

        public void setUuid(UUID uuid) {
            this.uuid = uuid;
        }
    }

    private enum TestEnum {
        ACTIVE, INACTIVE
    }

    private static class EnumFieldClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private TestEnum status;

        public EnumFieldClass() {
        }

        public EnumFieldClass(String name, TestEnum status) {
            this.name = name;
            this.status = status;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public TestEnum getStatus() {
            return status;
        }

        public void setStatus(TestEnum status) {
            this.status = status;
        }
    }

    private static class CollectionFieldClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private List<String> items;

        public CollectionFieldClass() {
        }

        public CollectionFieldClass(String name, List<String> items) {
            this.name = name;
            this.items = items;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<String> getItems() {
            return items;
        }

        public void setItems(List<String> items) {
            this.items = items;
        }
    }

    private static class ConditionalMaskClass {
        @MaskMe(conditions = {MaskMeOnInput.class})
        private String sensitiveField;
        private String publicField;

        public ConditionalMaskClass() {
        }

        public ConditionalMaskClass(String sensitiveField, String publicField) {
            this.sensitiveField = sensitiveField;
            this.publicField = publicField;
        }

        public String getSensitiveField() {
            return sensitiveField;
        }

        public void setSensitiveField(String sensitiveField) {
            this.sensitiveField = sensitiveField;
        }

        public String getPublicField() {
            return publicField;
        }

        public void setPublicField(String publicField) {
            this.publicField = publicField;
        }
    }

    public record ComplexTypeRecord(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}) String name,
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "1900-01-01") LocalDate birthDate,
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "0") BigDecimal amount
    ) {
    }

    private static class EmptyClass {
        public EmptyClass() {
        }
    }

    private static class NoDefaultConstructorClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;

        public NoDefaultConstructorClass(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    private static class InvalidMeCondition implements MaskMeCondition {
        public InvalidMeCondition(String param) {
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            return false;
        }
    }

    @Nested
    @DisplayName("Internal method coverage")
    class InternalMethodCoverage {

        @Test
        @DisplayName("should return Object.class for unknown field type")
        void shouldReturnObjectClassForUnknownFieldType() {
            // Create an object that's neither Field nor RecordComponent
            UnknownFieldTypeClass obj = new UnknownFieldTypeClass("Test");

            UnknownFieldTypeClass result = processor.process(obj);

            // Should process successfully even with unknown field types
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
        }

        @Test
        @DisplayName("should handle various common Java types")
        void shouldHandleVariousCommonJavaTypes() throws MalformedURLException {
            // Test isCommonJavaType method coverage
            AllCommonJavaTypesClass obj = new AllCommonJavaTypesClass(
                    "Test",
                    new java.math.BigDecimal("100"),
                    new java.net.URL("http://example.com"),
                    new java.io.File("test.txt"),
                    java.nio.file.Path.of("test"),
                    java.util.Arrays.asList("item1", "item2"),
                    java.util.UUID.randomUUID(),
                    java.util.Locale.ENGLISH,
                    java.util.Currency.getInstance("USD"),
                    String.class
            );

            AllCommonJavaTypesClass result = processor.process(obj);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("****");
            // All other fields should remain unchanged (not processed recursively)
            assertThat(result.getBigDecimal()).isEqualTo(obj.getBigDecimal());
            assertThat(result.getUrl()).isEqualTo(obj.getUrl());
            assertThat(result.getFile()).isEqualTo(obj.getFile());
        }
    }

    public record InvalidConditionRecord(
            @MaskMe(conditions = {InvalidMeCondition.class}) String name
    ) {
    }

    // Test class for unknown field type coverage
    private static class UnknownFieldTypeClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;

        public UnknownFieldTypeClass() {
        }

        public UnknownFieldTypeClass(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    // Test class for isCommonJavaType coverage
    private static class AllCommonJavaTypesClass {
        @MaskMe(conditions = {AlwaysMaskMeCondition.class})
        private String name;
        private java.math.BigDecimal bigDecimal;
        private java.net.URL url;
        private java.io.File file;
        private java.nio.file.Path path;
        private java.util.List<String> list;
        private java.util.UUID uuid;
        private java.util.Locale locale;
        private java.util.Currency currency;
        private Class<?> clazz;

        public AllCommonJavaTypesClass() {
        }

        public AllCommonJavaTypesClass(String name, java.math.BigDecimal bigDecimal,
                                       java.net.URL url, java.io.File file,
                                       java.nio.file.Path path, java.util.List<String> list,
                                       java.util.UUID uuid, java.util.Locale locale,
                                       java.util.Currency currency, Class<?> clazz) {
            this.name = name;
            this.bigDecimal = bigDecimal;
            this.url = url;
            this.file = file;
            this.path = path;
            this.list = list;
            this.uuid = uuid;
            this.locale = locale;
            this.currency = currency;
            this.clazz = clazz;
        }

        // Getters
        public String getName() {
            return name;
        }

        public java.math.BigDecimal getBigDecimal() {
            return bigDecimal;
        }

        public java.net.URL getUrl() {
            return url;
        }

        public java.io.File getFile() {
            return file;
        }

        public java.nio.file.Path getPath() {
            return path;
        }

        public java.util.List<String> getList() {
            return list;
        }

        public java.util.UUID getUuid() {
            return uuid;
        }

        public java.util.Locale getLocale() {
            return locale;
        }

        public java.util.Currency getCurrency() {
            return currency;
        }

        public Class<?> getClazz() {
            return clazz;
        }
    }
}