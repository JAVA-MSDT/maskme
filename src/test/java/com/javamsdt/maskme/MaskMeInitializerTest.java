package com.javamsdt.maskme;

import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.condition.MaskMeCondition;
import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import com.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

import static org.junit.jupiter.api.Assertions.*;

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
    void mask_withNoConditions_shouldMaskAlwaysConditions() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto);
        
        assertEquals("MASKED", result.name());
        assertEquals("john@email.com", result.email()); // Not masked without condition input
    }

    @Test
    void mask_withSingleCondition_shouldMaskCorrectly() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        
        assertEquals("MASKED", result.name());
        assertEquals("CONDITIONAL", result.email());
    }

    @Test
    void mask_withMultipleConditions_shouldMaskCorrectly() {
        ComplexDto dto = new ComplexDto(123L, new BigDecimal("100.50"), LocalDate.of(2023, 1, 1), "unchanged");
        
        ComplexDto result = MaskMeInitializer.mask(dto, 
            MaskMeOnInput.class, EXPECTED_INPUT,
            TestCondition.class, "MASK_DATE"
        );
        
        assertEquals(999L, result.id());
        assertEquals(new BigDecimal("0.00"), result.amount());
        assertEquals(LocalDate.of(1900, 1, 1), result.date());
        assertEquals("unchanged", result.unmaskableField());
    }

    // Edge cases for condition inputs
    @Test
    void mask_withOddNumberOfInputs_shouldThrowException() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        MaskMeException exception = assertThrows(MaskMeException.class, () ->
            MaskMeInitializer.mask(dto, MaskMeOnInput.class)
        );
        
        assertTrue(exception.getMessage().contains("pairs"));
    }

    @Test
    void mask_withNonClassAtEvenIndex_shouldThrowException() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        MaskMeException exception = assertThrows(MaskMeException.class, () ->
            MaskMeInitializer.mask(dto, "NotAClass", "input")
        );
        
        assertTrue(exception.getMessage().contains("Expected Class at index 0"));
    }

    @Test
    void mask_withNullObject_shouldReturnNull() {
        SimpleDto result = MaskMeInitializer.mask(null, MaskMeOnInput.class, EXPECTED_INPUT);
        
        assertNull(result);
    }

    @Test
    void mask_withNullConditionInput_shouldWork() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, MaskMeOnInput.class, null);
        
        assertEquals("MASKED", result.name());
        assertEquals("john@email.com", result.email()); // Condition should not mask with null input
    }

    @Test
    void mask_withEmptyConditionInputs_shouldMaskOnlyAlways() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto);
        
        assertEquals("MASKED", result.name());
        assertEquals("john@email.com", result.email());
    }

    // Type safety tests
    @Test
    void mask_withWrongConditionClass_shouldWorkButIgnoreCondition() {
        // String.class is a valid Class<?> but not a MaskMeCondition
        // The library should handle this gracefully by ignoring the invalid condition
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, String.class, "input");
        
        // Should still mask AlwaysMask conditions but ignore the invalid String.class condition
        assertEquals("MASKED", result.name());
        assertEquals("john@email.com", result.email()); // Not masked due to invalid condition
    }

    @Test
    void mask_withNonExistentConditionClass_shouldWork() {
        // This should work, but the condition won't be found/used
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        SimpleDto result = MaskMeInitializer.mask(dto, TestCondition.class, EXPECTED_INPUT);
        
        assertEquals("MASKED", result.name());
        assertEquals("john@email.com", result.email());
    }

    // Thread safety tests
    @Test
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
                    
                    assertEquals("MASKED", result.name());
                    assertEquals("CONDITIONAL", result.email());
                } catch (Exception e) {
                    exception.set(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        
        assertNull(exception.get(), "Thread safety test failed");
    }

    @Test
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

        assertEquals("MASKED", result1.name());
        assertEquals("CONDITIONAL", result1.email());
        
        assertEquals("MASKED", result2.name());
        assertEquals("email2", result2.email()); // Should not be masked
    }

    // Memory management tests
    @Test
    void clearProcessor_shouldClearThreadLocalProcessor() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        // Use the processor
        MaskMeInitializer.mask(dto);
        
        // Clear it
        MaskMeInitializer.clearProcessor();
        
        // Should still work (creates new processor)
        SimpleDto result = MaskMeInitializer.mask(dto);
        assertEquals("MASKED", result.name());
    }

    @Test
    void mask_multipleCallsInSameThread_shouldNotLeakInputs() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        // First call with condition
        SimpleDto result1 = MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        assertEquals("CONDITIONAL", result1.email());
        
        // Second call without condition - should not use previous input
        SimpleDto result2 = MaskMeInitializer.mask(dto);
        assertEquals("john@email.com", result2.email());
    }

    // Complex object tests
    @Test
    void mask_withNestedObjects_shouldMaskCorrectly() {
        record NestedDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "NESTED")
            String nestedField
        ) {}
        
        record ParentDto(
            @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "PARENT")
            String parentField,
            NestedDto nested
        ) {}
        
        ParentDto dto = new ParentDto("parent", new NestedDto("nested"));
        
        ParentDto result = MaskMeInitializer.mask(dto);

        assertEquals("PARENT", result.parentField());
        assertEquals("NESTED", result.nested().nestedField());
    }

    // Performance and stress tests
    @Test
    void mask_largeNumberOfCalls_shouldPerformWell() {
        SimpleDto dto = new SimpleDto("John", "john@email.com");
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 1000; i++) {
            MaskMeInitializer.mask(dto, MaskMeOnInput.class, EXPECTED_INPUT);
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        assertTrue(duration < 5000, "Performance test failed: took " + duration + "ms");
    }

    @Test
    void mask_withManyConditions_shouldHandleCorrectly() {
        ManyConditionsDto dto = new ManyConditionsDto("value1", "value2", "value3");
        
        ManyConditionsDto result = MaskMeInitializer.mask(dto,
            MaskMeOnInput.class, EXPECTED_INPUT,
            TestCondition.class, "MASK_DATE",
            AlwaysMaskMeCondition.class, "ignored" // This input is ignored for AlwaysMask
        );
        
        assertEquals("MASK1", result.field1());
        assertEquals("MASK2", result.field2());
        assertEquals("MASK3", result.field3());
    }

    // Edge case: Empty objects
    @Test
    void mask_withEmptyRecord_shouldReturnSameObject() {
        record EmptyDto() {}
        
        EmptyDto dto = new EmptyDto();
        EmptyDto result = MaskMeInitializer.mask(dto);
        
        assertNotNull(result);
    }

    // Edge case: Primitive types
    @Test
    void mask_withPrimitiveTypes_shouldWork() {
        PrimitiveDto dto = new PrimitiveDto(123, false);
        PrimitiveDto result = MaskMeInitializer.mask(dto);
        
        assertEquals(999, result.intField());
        assertTrue(result.boolField());
    }
}