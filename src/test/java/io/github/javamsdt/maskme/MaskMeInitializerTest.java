package io.github.javamsdt.maskme;

import io.github.javamsdt.maskme.api.annotation.MaskMe;
import io.github.javamsdt.maskme.api.condition.MaskMeCondition;
import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import io.github.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import io.github.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("MaskMeInitializer Tests")
@Execution(ExecutionMode.CONCURRENT)
class MaskMeInitializerTest {

    private static final String EXPECTED_INPUT = "maskMe";

    @BeforeEach
    void setUp() {
        MaskMeInitializer.clearProcessor();
        MaskMeLogger.enable(Level.FINE);
    }

    @AfterEach
    void tearDown() {
        MaskMeInitializer.clearProcessor();
    }

    // Basic functionality tests
    @Test
    @DisplayName("Should mask only AlwaysMask conditions when no condition inputs provided")
    void mask_withNoConditions_shouldMaskAlwaysConditions() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto);

        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("Ahmed@email.com"); // Not masked without condition input
        assertThat(result).isNotSameAs(dto); // Should return a new instance
    }

    @Test
    @DisplayName("Should mask fields based on single condition input")
    void mask_withSingleCondition_shouldMaskCorrectly() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);

        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("CONDITIONAL");
        assertThat(result).isNotSameAs(dto);
    }

    @Test
    @DisplayName("Should mask fields based on multiple condition inputs")
    void mask_withMultipleConditions_shouldMaskCorrectly() {
        ComplexDto dto = new ComplexDto(123L, new BigDecimal("100.50"), LocalDate.of(2023, 1, 1), "unchanged");

        ComplexDto result = MaskMeInitializer.mask(dto,
                MaskMeOnInput.class, EXPECTED_INPUT,
                TestCondition.class, "MASK_DATE"
        );

        assertThat(result.id()).isEqualTo(999L);
        assertThat(result.amount()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.date()).isEqualTo(LocalDate.of(1900, 1, 1));
        assertThat(result.unmaskableField()).isEqualTo("unchanged");
        assertThat(result).isNotSameAs(dto);
    }

    // Edge cases for condition inputs
    @Test
    @DisplayName("Should throw exception when odd number of condition inputs provided")
    void mask_withOddNumberOfInputs_shouldThrowException() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        assertThatThrownBy(() -> MaskMeInitializer.mask(dto, MaskMeOnInput.class))
                .isInstanceOf(MaskMeException.class)
                .hasMessageContaining("pairs");
    }

    @Test
    @DisplayName("Should throw exception when non-Class provided at even index")
    void mask_withNonClassAtEvenIndex_shouldThrowException() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        assertThatThrownBy(() -> MaskMeInitializer.mask(dto, "NotAClass", "input"))
                .isInstanceOf(MaskMeException.class)
                .hasMessageContaining("Expected Class at index 0");
    }

    @Test
    @DisplayName("Should return null when null object provided")
    void mask_withNullObject_shouldReturnNull() {
        SimpleDto result = MaskMeInitializer.mask(null, MaskMeOnInput.class, EXPECTED_INPUT);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should handle null condition input gracefully")
    void mask_withNullConditionInput_shouldWork() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, null);

        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("Ahmed@email.com"); // Condition should not mask with null input
    }

    @Test
    @DisplayName("Should mask only AlwaysMask conditions when no condition inputs provided")
    void mask_withEmptyConditionInputs_shouldMaskOnlyAlways() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto);

        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("Ahmed@email.com");
    }

    // Type safety tests
    @Test
    @DisplayName("Should ignore invalid condition class and continue processing")
    void mask_withWrongConditionClass_shouldWorkButIgnoreCondition() {
        // String.class is a valid Class<?> but not a MaskMeCondition
        // The library should handle this gracefully by ignoring the invalid condition
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto, String.class, "input");

        // Should still mask AlwaysMask conditions but ignore the invalid String.class condition
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("Ahmed@email.com"); // Not masked due to an invalid condition
        assertThat(result).isNotSameAs(dto);
    }

    @Test
    @DisplayName("Should work with non-existent condition class by ignoring it")
    void mask_withNonExistentConditionClass_shouldWork() {
        // This should work, but the condition won't be found/used
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        SimpleDto result = MaskMeInitializer.mask(dto, TestCondition.class, EXPECTED_INPUT);

        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("Ahmed@email.com");
    }

    // Thread safety tests
    @Test
    @DisplayName("Should handle concurrent access safely across multiple threads")
    void mask_concurrentAccess_shouldBeThreadSafe() throws Exception {
        int threadCount = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicReference<Exception> exception = new AtomicReference<>();

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    SimpleDto dto = new SimpleDto("Thread" + threadId, "email" + threadId);
                    SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT + threadId);

                    assertThat(result.name()).isEqualTo("MASKED");
                    assertThat(result.email()).isEqualTo("CONDITIONAL");
                    assertThat(result).isNotSameAs(dto);
                } catch (Exception e) {
                    exception.set(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertThat(exception.get()).withFailMessage("Thread safety test failed").isNull();
    }

    @Test
    @DisplayName("Should isolate different thread inputs without interference")
    void mask_differentThreadsWithDifferentInputs_shouldNotInterfere() throws Exception {
        CompletableFuture<SimpleDto> future1 = CompletableFuture.supplyAsync(() -> {
            SimpleDto dto = new SimpleDto("Thread1", "email1");
            return MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        });

        CompletableFuture<SimpleDto> future2 = CompletableFuture.supplyAsync(() -> {
            SimpleDto dto = new SimpleDto("Thread2", "email2");
            return MaskMeInitializer.mask(dto, MaskMeOnInput.class, "NO_MASK");
        });

        SimpleDto result1 = future1.get();
        SimpleDto result2 = future2.get();

        assertThat(result1.name()).isEqualTo("MASKED");
        assertThat(result1.email()).isEqualTo("CONDITIONAL");

        assertThat(result2.name()).isEqualTo("MASKED");
        assertThat(result2.email()).isEqualTo("email2"); // Should not be masked
    }

    // Memory management tests
    @Test
    @DisplayName("Should clear ThreadLocal processor and continue working")
    void clearProcessor_shouldClearThreadLocalProcessor() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        // Use the processor
        SimpleDto firstResult = MaskMeInitializer.mask(dto);
        assertThat(firstResult.name()).isEqualTo("MASKED");

        // Clear it
        MaskMeInitializer.clearProcessor();

        // Should still work (creates new processor)
        SimpleDto result = MaskMeInitializer.mask(dto);
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result).isNotSameAs(firstResult);
    }

    @Test
    @DisplayName("Should not leak condition inputs between multiple calls")
    void mask_multipleCallsInSameThread_shouldNotLeakInputs() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        // First call with condition
        SimpleDto result1 = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        assertThat(result1.email()).isEqualTo("CONDITIONAL");

        // Second call without condition - should not use previous input
        SimpleDto result2 = MaskMeInitializer.mask(dto);
        assertThat(result2.email()).isEqualTo("Ahmed@email.com");

        // Verify no cross-contamination
        assertThat(result1).isNotSameAs(result2);
    }

    // Complex object tests
    @Test
    @DisplayName("Should handle nested objects according to library capabilities")
    void mask_withNestedObjects_shouldMaskCorrectly() {

        ParentDto dto = new ParentDto("parent", new NestedDto("nested"));

        ParentDto result = MaskMeInitializer.mask(dto);

        assertThat(result.parentField()).isEqualTo("PARENT");
        assertThat(result.nested().nestedField()).isEqualTo("NESTED");
        assertThat(result).isNotSameAs(dto);
        assertThat(result.nested()).isNotNull();
    }

    // Performance and stress tests
    @Test
    @DisplayName("Should perform well with large number of masking operations")
    void mask_largeNumberOfCalls_shouldPerformWell() {
        SimpleDto dto = new SimpleDto("Ahmed", "Ahmed@email.com");

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
            assertThat(result).isNotNull();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assertThat(duration).withFailMessage("Performance test failed: took %d ms", duration).isLessThan(5000);
    }

    @Test
    @DisplayName("Should handle field reference patterns")
    void mask_withFieldReferencePatterns_shouldReplaceCorrectly() {
        // Given - Test the field reference patterns
        FieldReferenceDto dto = new FieldReferenceDto(
                "Ahmed", "Samy", "TechCorp", "Engineering", 123L, "Senior"
        );

        // When
        FieldReferenceDto result = MaskMeInitializer.mask(dto);

        // Then - Verify field references are replaced correctly
        assertThat(result.email()).isEqualTo("Ahmed.Samy@TechCorp.com");
        assertThat(result.employeeCode()).isEqualTo("Engineering-123-Senior");
        assertThat(result.displayName()).isEqualTo("Ahmed_Samy");
        assertThat(result).isNotSameAs(dto);
    }

    @Test
    @DisplayName("Should handle business rule condition scenarios")
    void mask_withBusinessRuleConditions_shouldWork() {
        // Given - Test business rule scenarios
        BusinessDataDto dto = new BusinessDataDto(
                "sensitive-data", "audit-info", "user-consent-data"
        );

        // When - Test different business rule inputs
        BusinessDataDto gdprResult = MaskMeInitializer.mask(dto,
                BusinessRuleCondition.class, "GDPR_COMPLIANCE");
        BusinessDataDto auditResult = MaskMeInitializer.mask(dto,
                BusinessRuleCondition.class, "AUDIT_MODE");
        BusinessDataDto consentResult = MaskMeInitializer.mask(dto,
                BusinessRuleCondition.class, "USER_CONSENT");

        // Then - Each should mask based on the rule type
        assertThat(gdprResult.gdprData()).isEqualTo("GDPR_MASKED");
        assertThat(auditResult.auditData()).isEqualTo("AUDIT_MASKED");
        assertThat(consentResult.consentData()).isEqualTo("CONSENT_MASKED");
    }

    @Test
    @DisplayName("Should handle threshold-based condition scenarios")
    void mask_withThresholdConditions_shouldWork() {
        // Given - Test threshold scenarios
        ThresholdDataDto dto = new ThresholdDataDto(
                new BigDecimal("150.0"), new BigDecimal("50.0")
        );

        // When - Test with different threshold values
        ThresholdDataDto result1 = MaskMeInitializer.mask(dto,
                ThresholdCondition.class, "100.0");
        ThresholdDataDto result2 = MaskMeInitializer.mask(dto,
                ThresholdCondition.class, "200.0");

        // Then - Should mask based on threshold comparison
        assertThat(result1.highValue()).isEqualTo(new BigDecimal("999.99")); // 150 > 100, so masked
        assertThat(result1.lowValue()).isEqualTo(new BigDecimal("50.0"));    // 50 < 100, not masked

        assertThat(result2.highValue()).isEqualTo(new BigDecimal("150.0"));  // 150 < 200, not masked
        assertThat(result2.lowValue()).isEqualTo(new BigDecimal("50.0"));    // 50 < 200, not masked
    }

    @Test
    @DisplayName("Should handle time-based condition scenarios")
    void mask_withTimeBasedConditions_shouldWork() {
        // Given - Test time-based scenarios
        TimeBasedDataDto dto = new TimeBasedDataDto(
                "business-hours-data", "after-hours-data"
        );

        // When - Test with time range input
        TimeBasedDataDto result = MaskMeInitializer.mask(dto,
                TimeBasedCondition.class, "09:00-17:00");

        // Then - Should mask based on current time (this is a simplified test)
        // In a real scenario, this would depend on actual current time
        assertThat(result).isNotNull();
        assertThat(result).isNotSameAs(dto);
    }

    @Test
    @DisplayName("Should handle multiple conditions correctly")
    void mask_withManyConditions_shouldHandleCorrectly() {
        ManyConditionsDto dto = new ManyConditionsDto("value1", "value2", "value3");

        ManyConditionsDto result = MaskMeInitializer.mask(dto,
                MaskMeOnInput.class, EXPECTED_INPUT,
                TestCondition.class, "MASK_DATE",
                AlwaysMaskMeCondition.class, "ignored" // This input is ignored for AlwaysMask
        );

        assertThat(result.field1()).isEqualTo("MASK1");
        assertThat(result.field2()).isEqualTo("MASK2");
        assertThat(result.field3()).isEqualTo("MASK3");
        assertThat(result).isNotSameAs(dto);
    }

    // Test Data for Field Reference Patterns
    public record FieldReferenceDto(
            String firstName,
            String lastName,
            String company,
            String department,
            Long id,
            String level,

            @MaskMe(conditions = {AlwaysMaskMeCondition.class},
                    maskValue = "{firstName}.{lastName}@{company}.com")
            String email,

            @MaskMe(conditions = {AlwaysMaskMeCondition.class},
                    maskValue = "{department}-{id}-{level}")
            String employeeCode,

            @MaskMe(conditions = {AlwaysMaskMeCondition.class},
                    maskValue = "{firstName}_{lastName}")
            String displayName
    ) {
        public FieldReferenceDto(String firstName, String lastName, String company,
                                 String department, Long id, String level) {
            this(firstName, lastName, company, department, id, level,
                    null, null, null); // email, employeeCode, displayName will be set by masking
        }
    }

    // Test Data for Complex Condition Scenarios
    public record BusinessDataDto(
            @MaskMe(conditions = {BusinessRuleCondition.class}, maskValue = "GDPR_MASKED")
            String gdprData,

            @MaskMe(conditions = {BusinessRuleCondition.class}, maskValue = "AUDIT_MASKED")
            String auditData,

            @MaskMe(conditions = {BusinessRuleCondition.class}, maskValue = "CONSENT_MASKED")
            String consentData
    ) {
    }

    public record ThresholdDataDto(
            @MaskMe(conditions = {ThresholdCondition.class}, maskValue = "999.99")
            BigDecimal highValue,

            @MaskMe(conditions = {ThresholdCondition.class}, maskValue = "0.00")
            BigDecimal lowValue
    ) {
    }

    public record TimeBasedDataDto(
            @MaskMe(conditions = {TimeBasedCondition.class}, maskValue = "BUSINESS_HOURS_MASKED")
            String businessData,

            @MaskMe(conditions = {TimeBasedCondition.class}, maskValue = "AFTER_HOURS_MASKED")
            String afterHoursData
    ) {
    }

    // Complex Condition Implementations
    public static class BusinessRuleCondition implements MaskMeCondition {
        private String ruleType;

        @Override
        public void setInput(Object input) {
            if (input instanceof String) {
                this.ruleType = (String) input;
            }
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            return switch (ruleType) {
                case "GDPR_COMPLIANCE" -> maskedFieldValue != null && maskedFieldValue.toString().contains("sensitive");
                case "AUDIT_MODE" -> maskedFieldValue != null && maskedFieldValue.toString().contains("audit");
                case "USER_CONSENT" -> maskedFieldValue != null && maskedFieldValue.toString().contains("consent");
                default -> false;
            };
        }
    }

    public static class ThresholdCondition implements MaskMeCondition {
        private BigDecimal threshold;

        @Override
        public void setInput(Object input) {
            if (input instanceof String) {
                try {
                    this.threshold = new BigDecimal((String) input);
                } catch (NumberFormatException e) {
                    this.threshold = null;
                }
            }
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            if (threshold == null || !(maskedFieldValue instanceof BigDecimal fieldVal)) {
                return false;
            }
            return fieldVal.compareTo(threshold) > 0;
        }
    }

    public static class TimeBasedCondition implements MaskMeCondition {
        private String timeRange;

        @Override
        public void setInput(Object input) {
            if (input instanceof String) {
                this.timeRange = (String) input;
            }
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            // Simplified implementation - in a real scenario would check the current time
            return timeRange != null && timeRange.contains("-");
        }
    }

    // Edge case: Empty objects
    @Test
    @DisplayName("Should handle empty records without errors")
    void mask_withEmptyRecord_shouldReturnSameObject() {
        EmptyDto dto = new EmptyDto();
        EmptyDto result = MaskMeInitializer.mask(dto);

        assertThat(result).isNotNull();
        assertThat(result).isNotSameAs(dto); // Should return a new instance even for empty objects
    }

    // Edge case: Primitive types
    @Test
    @DisplayName("Should convert and mask primitive types correctly")
    void mask_withPrimitiveTypes_shouldWork() {
        PrimitiveDto dto = new PrimitiveDto(123, false);
        PrimitiveDto result = MaskMeInitializer.mask(dto);

        assertThat(result.intField()).isEqualTo(999);
        assertThat(result.boolField()).isTrue();
        assertThat(result).isNotSameAs(dto);
    }

    // Test Data
    public record ManyConditionsDto(
            @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "MASK1")
            String field1,
            @MaskMe(conditions = {TestCondition.class}, maskValue = "MASK2")
            String field2,
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "MASK3")
            String field3
    ) {
    }

    public record PrimitiveDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "999")
            int intField,
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "true")
            boolean boolField
    ) {
    }

    public record SimpleDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "MASKED")
            String name,

            @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "CONDITIONAL")
            String email
    ) {
    }

    public record ComplexDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "999")
            Long id,

            @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "0.00")
            BigDecimal amount,

            @MaskMe(conditions = {TestCondition.class}, maskValue = "1900-01-01")
            LocalDate date,

            String unmaskableField
    ) {
    }

    public static class TestCondition implements MaskMeCondition {
        private Object input;

        @Override
        public void setInput(Object input) {
            this.input = input;
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            return "MASK_DATE".equals(input);
        }
    }

    public record EmptyDto() {
    }

    public record ParentDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "PARENT")
            String parentField,
            NestedDto nested
    ) {
    }

    public record NestedDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "NESTED")
            String nestedField
    ) {
    }

}