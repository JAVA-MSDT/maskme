package com.javamsdt.maskme;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.condition.MaskMeCondition;
import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import com.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import com.javamsdt.maskme.testdata.EmptyDto;
import com.javamsdt.maskme.testdata.NestedDto;
import com.javamsdt.maskme.testdata.ParentDto;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("MaskMeInitializer Tests")
@Execution(ExecutionMode.CONCURRENT)
class MaskMeInitializerTest {

    private static final String EXPECTED_INPUT = "maskMe";

    // Test DTOs - moved to static to avoid access issues
    public static record ExceptionDto(
        @MaskMe(conditions = {ExceptionCondition.class})
        String field
    ) {}
    
    public static record ManyConditionsDto(
        @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "MASK1")
        String field1,
        @MaskMe(conditions = {TestCondition.class}, maskValue = "MASK2")
        String field2,
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "MASK3")
        String field3
    ) {}
    
    public static record PrimitiveDto(
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "999")
        int intField,
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "true")
        boolean boolField
    ) {}

    public record SimpleDto(
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "MASKED")
        String name,
        
        @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "CONDITIONAL")
        String email
    ) {}

    public record ComplexDto(
        @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "999")
        Long id,
        
        @MaskMe(conditions = {MaskMeOnInput.class}, maskValue = "0.00")
        BigDecimal amount,
        
        @MaskMe(conditions = {TestCondition.class}, maskValue = "1900-01-01")
        LocalDate date,
        
        String unmaskableField
    ) {}

    public static class TestCondition implements MaskMeCondition {
        private Object input;
        
        @Override
        public void setInput(Object input) {
            this.input = input;
        }
        
        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return "MASK_DATE".equals(input);
        }
    }

    public static class ExceptionCondition implements MaskMeCondition {
        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            throw new RuntimeException("Test exception");
        }
    }

    @BeforeEach
    void setUp() {
        MaskMeInitializer.clearProcessor();
    }

    @AfterEach
    void tearDown() {
        MaskMeInitializer.clearProcessor();
    }

    // Basic functionality tests
    @Test
    @DisplayName("Should mask only AlwaysMask conditions when no condition inputs provided")
    void mask_withNoConditions_shouldMaskAlwaysConditions() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto);
        
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("john@email.com"); // Not masked without condition input
        assertThat(result).isNotSameAs(dto); // Should return new instance
    }

    @Test
    @DisplayName("Should mask fields based on single condition input")
    void mask_withSingleCondition_shouldMaskCorrectly() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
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
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        assertThatThrownBy(() -> MaskMeInitializer.mask(dto, MaskMeOnInput.class))
            .isInstanceOf(MaskMeException.class)
            .hasMessageContaining("pairs");
    }

    @Test
    @DisplayName("Should throw exception when non-Class provided at even index")
    void mask_withNonClassAtEvenIndex_shouldThrowException() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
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
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, null);
        
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("john@email.com"); // Condition should not mask with null input
    }

    @Test
    @DisplayName("Should mask only AlwaysMask conditions when no condition inputs provided")
    void mask_withEmptyConditionInputs_shouldMaskOnlyAlways() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto);
        
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("john@email.com");
    }

    // Type safety tests
    @Test
    @DisplayName("Should ignore invalid condition class and continue processing")
    void mask_withWrongConditionClass_shouldWorkButIgnoreCondition() {
        // String.class is a valid Class<?> but not a MaskMeCondition
        // The library should handle this gracefully by ignoring the invalid condition
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, String.class, "input");
        
        // Should still mask AlwaysMask conditions but ignore the invalid String.class condition
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("john@email.com"); // Not masked due to invalid condition
        assertThat(result).isNotSameAs(dto);
    }

    @Test
    @DisplayName("Should work with non-existent condition class by ignoring it")
    void mask_withNonExistentConditionClass_shouldWork() {
        // This should work, but the condition won't be found/used
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, TestCondition.class, EXPECTED_INPUT);
        
        assertThat(result.name()).isEqualTo("MASKED");
        assertThat(result.email()).isEqualTo("john@email.com");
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
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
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
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        // First call with condition
        SimpleDto result1 = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        assertThat(result1.email()).isEqualTo("CONDITIONAL");
        
        // Second call without condition - should not use previous input
        SimpleDto result2 = MaskMeInitializer.mask(dto);
        assertThat(result2.email()).isEqualTo("john@email.com");
        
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
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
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

    // Edge case: Empty objects
    @Test
    @DisplayName("Should handle empty records without errors")
    void mask_withEmptyRecord_shouldReturnSameObject() {
        EmptyDto dto = new EmptyDto();
        EmptyDto result = MaskMeInitializer.mask(dto);
        
        assertThat(result).isNotNull();
        assertThat(result).isNotSameAs(dto); // Should return new instance even for empty objects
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
}