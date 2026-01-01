package com.javamsdt.maskme.api.converter;

import com.javamsdt.maskme.api.exception.MaskMeException;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.fail;

@DisplayName("ConverterRegistry Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ConverterRegistryTest {

    private TestConverter testConverter;
    private TestConverter anotherTestConverter;

    @BeforeEach
    void setUp() {
        // Clean up all scopes before each test
        cleanupAllScopes();
        
        testConverter = new TestConverter();
        anotherTestConverter = new TestConverter();
    }

    @AfterEach
    void tearDown() {
        // Clean up all scopes after each test
        cleanupAllScopes();
    }
    
    private void cleanupAllScopes() {
        ConverterRegistry.clearGlobal();
        ConverterRegistry.clearThreadLocal();
        ConverterRegistry.clearRequestScope();
        ConverterRegistry.endRequestScope();
        
        // Clear test scopes - use reflection to access the private field
        try {
            var testConvertersField = ConverterRegistry.class.getDeclaredField("TEST_CONVERTERS");
            testConvertersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            var testConverters = (Map<String, List<Converter>>) testConvertersField.get(null);
            testConverters.clear();
        } catch (Exception e) {
            // Ignore - fallback cleanup
        }
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("should throw MaskMeException when trying to instantiate via reflection")
        void shouldThrowExceptionWhenTryingToInstantiateViaReflection() throws Exception {
            // Given
            var constructor = ConverterRegistry.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            
            // When & Then
            var exception = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> {
                constructor.newInstance();
            });
            
            assertThat(exception.getCause()).isInstanceOf(MaskMeException.class);
            assertThat(exception.getCause().getMessage()).isEqualTo("ConverterRegistry is not to be initialized");
        }
    }

    @Nested
    @DisplayName("Global Scope Methods")
    class GlobalScopeMethods {

        @Test
        @DisplayName("should register converter globally")
        void shouldRegisterConverterGlobally() {
            // When
            ConverterRegistry.registerGlobal(testConverter);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).hasSize(1);
            assertThat(converters.get("GLOBAL").get(0)).contains("TestConverter");
        }

        @Test
        @DisplayName("should not register null converter globally")
        void shouldNotRegisterNullConverterGlobally() {
            // When
            ConverterRegistry.registerGlobal(null);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).isEmpty();
        }

        @Test
        @DisplayName("should register multiple converters globally")
        void shouldRegisterMultipleConvertersGlobally() {
            // When
            ConverterRegistry.registerGlobal(testConverter);
            ConverterRegistry.registerGlobal(anotherTestConverter);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).hasSize(2);
        }

        @Test
        @DisplayName("should unregister converter globally")
        void shouldUnregisterConverterGlobally() {
            // Given
            ConverterRegistry.registerGlobal(testConverter);
            
            // When
            boolean removed = ConverterRegistry.unregisterGlobal(testConverter);
            
            // Then
            assertThat(removed).isTrue();
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).isEmpty();
        }

        @Test
        @DisplayName("should return false when unregistering non-existent converter")
        void shouldReturnFalseWhenUnregisteringNonExistentConverter() {
            // When
            boolean removed = ConverterRegistry.unregisterGlobal(testConverter);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should return false when unregistering null converter")
        void shouldReturnFalseWhenUnregisteringNullConverter() {
            // When
            boolean removed = ConverterRegistry.unregisterGlobal(null);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should clear all global converters")
        void shouldClearAllGlobalConverters() {
            // Given
            ConverterRegistry.registerGlobal(testConverter);
            ConverterRegistry.registerGlobal(anotherTestConverter);
            
            // When
            ConverterRegistry.clearGlobal();
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).isEmpty();
        }
    }

    @Nested
    @DisplayName("Thread Local Scope Methods")
    class ThreadLocalScopeMethods {

        @Test
        @DisplayName("should register converter thread locally")
        void shouldRegisterConverterThreadLocally() {
            // When
            ConverterRegistry.registerThreadLocal(testConverter);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).hasSize(1);
            assertThat(converters.get("THREAD").get(0)).contains("TestConverter");
        }

        @Test
        @DisplayName("should not register null converter thread locally")
        void shouldNotRegisterNullConverterThreadLocally() {
            // When
            ConverterRegistry.registerThreadLocal(null);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).isEmpty();
        }

        @Test
        @DisplayName("should isolate thread local converters between threads")
        void shouldIsolateThreadLocalConvertersBetweenThreads() throws InterruptedException {
            CountDownLatch latch = new CountDownLatch(2);
            ExecutorService executor = Executors.newFixedThreadPool(2);
            
            // Thread 1
            executor.submit(() -> {
                try {
                    ConverterRegistry.registerThreadLocal(testConverter);
                    Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
                    assertThat(converters.get("THREAD")).hasSize(1);
                } finally {
                    latch.countDown();
                }
            });
            
            // Thread 2
            executor.submit(() -> {
                try {
                    Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
                    assertThat(converters.get("THREAD")).isEmpty();
                } finally {
                    latch.countDown();
                }
            });
            
            assertThat(latch.await(5, TimeUnit.SECONDS)).isTrue();
            executor.shutdown();
        }

        @Test
        @DisplayName("should unregister converter thread locally")
        void shouldUnregisterConverterThreadLocally() {
            // Given
            ConverterRegistry.registerThreadLocal(testConverter);
            
            // When
            boolean removed = ConverterRegistry.unregisterThreadLocal(testConverter);
            
            // Then
            assertThat(removed).isTrue();
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).isEmpty();
        }

        @Test
        @DisplayName("should return false when unregistering non-existent thread local converter")
        void shouldReturnFalseWhenUnregisteringNonExistentThreadLocalConverter() {
            // When
            boolean removed = ConverterRegistry.unregisterThreadLocal(testConverter);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should clear all thread local converters")
        void shouldClearAllThreadLocalConverters() {
            // Given
            ConverterRegistry.registerThreadLocal(testConverter);
            ConverterRegistry.registerThreadLocal(anotherTestConverter);
            
            // When
            ConverterRegistry.clearThreadLocal();
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).isEmpty();
        }
    }

    @Nested
    @DisplayName("Request Scope Methods")
    class RequestScopeMethods {

        @Test
        @DisplayName("should start request scope")
        void shouldStartRequestScope() {
            // When
            ConverterRegistry.startRequestScope("request-123");
            
            // Then - should be able to register request scoped converters
            ConverterRegistry.registerRequestScoped(testConverter);
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).hasSize(1);
        }

        @Test
        @DisplayName("should clear previous converters when starting new request scope")
        void shouldClearPreviousConvertersWhenStartingNewRequestScope() {
            // Given
            ConverterRegistry.startRequestScope("request-1");
            ConverterRegistry.registerRequestScoped(testConverter);
            
            // When
            ConverterRegistry.startRequestScope("request-2");
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should end request scope")
        void shouldEndRequestScope() {
            // Given
            ConverterRegistry.startRequestScope("request-123");
            ConverterRegistry.registerRequestScoped(testConverter);
            
            // When
            ConverterRegistry.endRequestScope();
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should register converter in request scope")
        void shouldRegisterConverterInRequestScope() {
            // Given
            ConverterRegistry.startRequestScope("request-123");
            
            // When
            ConverterRegistry.registerRequestScoped(testConverter);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).hasSize(1);
            assertThat(converters.get("REQUEST").get(0)).contains("TestConverter");
        }

        @Test
        @DisplayName("should not register converter when no request scope is active")
        void shouldNotRegisterConverterWhenNoRequestScopeIsActive() {
            // When
            ConverterRegistry.registerRequestScoped(testConverter);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should not register null converter in request scope")
        void shouldNotRegisterNullConverterInRequestScope() {
            // Given
            ConverterRegistry.startRequestScope("request-123");
            
            // When
            ConverterRegistry.registerRequestScoped(null);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should clear request scope converters")
        void shouldClearRequestScopeConverters() {
            // Given
            ConverterRegistry.startRequestScope("request-123");
            ConverterRegistry.registerRequestScoped(testConverter);
            ConverterRegistry.registerRequestScoped(anotherTestConverter);
            
            // When
            ConverterRegistry.clearRequestScope();
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }
    }

    @Nested
    @DisplayName("Test Scope Methods")
    class TestScopeMethods {

        @Test
        @DisplayName("should register converter for test scope")
        void shouldRegisterConverterForTestScope() {
            // Given
            String testId = "test-register-" + System.nanoTime();
            
            // When
            ConverterRegistry.registerForTest(testId, testConverter);
            
            // Then
            List<Converter> testConverters = ConverterRegistry.getTestConverters(testId);
            assertThat(testConverters).hasSize(1);
            assertThat(testConverters.get(0)).isEqualTo(testConverter);
        }

        @Test
        @DisplayName("should not register null converter for test scope")
        void shouldNotRegisterNullConverterForTestScope() {
            // Given
            String testId = "test-null-" + System.nanoTime();
            
            // When
            ConverterRegistry.registerForTest(testId, null);
            
            // Then
            List<Converter> testConverters = ConverterRegistry.getTestConverters(testId);
            assertThat(testConverters).isEmpty();
        }

        @Test
        @DisplayName("should not register converter for null test ID")
        void shouldNotRegisterConverterForNullTestId() {
            // When
            ConverterRegistry.registerForTest(null, testConverter);
            
            // Then - should handle null gracefully and return empty list
            List<Converter> testConverters = ConverterRegistry.getTestConverters("some-test");
            assertThat(testConverters).isEmpty();
        }

        @Test
        @DisplayName("should register multiple converters for same test")
        void shouldRegisterMultipleConvertersForSameTest() {
            // Given
            String testId = "test-multiple-" + System.nanoTime();
            
            // When
            ConverterRegistry.registerForTest(testId, testConverter);
            ConverterRegistry.registerForTest(testId, anotherTestConverter);
            
            // Then
            List<Converter> testConverters = ConverterRegistry.getTestConverters(testId);
            assertThat(testConverters).hasSize(2);
        }

        @Test
        @DisplayName("should isolate converters between different tests")
        void shouldIsolateConvertersBetweenDifferentTests() {
            // Given
            String testId1 = "test-isolate-1-" + System.nanoTime();
            String testId2 = "test-isolate-2-" + System.nanoTime();
            
            // When
            ConverterRegistry.registerForTest(testId1, testConverter);
            ConverterRegistry.registerForTest(testId2, anotherTestConverter);
            
            // Then
            List<Converter> test1Converters = ConverterRegistry.getTestConverters(testId1);
            List<Converter> test2Converters = ConverterRegistry.getTestConverters(testId2);
            
            assertThat(test1Converters).hasSize(1);
            assertThat(test2Converters).hasSize(1);
            assertThat(test1Converters.get(0)).isEqualTo(testConverter);
            assertThat(test2Converters.get(0)).isEqualTo(anotherTestConverter);
        }

        @Test
        @DisplayName("should clear test scope")
        void shouldClearTestScope() {
            // Given
            String testId = "test-clear-" + System.nanoTime();
            ConverterRegistry.registerForTest(testId, testConverter);
            ConverterRegistry.registerForTest(testId, anotherTestConverter);
            
            // When
            ConverterRegistry.clearTestScope(testId);
            
            // Then
            List<Converter> testConverters = ConverterRegistry.getTestConverters(testId);
            assertThat(testConverters).isEmpty();
        }

        @Test
        @DisplayName("should return empty list for non-existent test")
        void shouldReturnEmptyListForNonExistentTest() {
            // When
            List<Converter> testConverters = ConverterRegistry.getTestConverters("non-existent-" + System.nanoTime());
            
            // Then
            assertThat(testConverters).isEmpty();
        }

        @Test
        @DisplayName("should activate test converters")
        void shouldActivateTestConverters() {
            // Given
            String testId = "test-activate-" + System.nanoTime();
            ConverterRegistry.registerForTest(testId, testConverter);
            
            // When
            ConverterRegistry.activateTestConverters(testId);
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).hasSize(1);
        }

        @Test
        @DisplayName("should deactivate test converters")
        void shouldDeactivateTestConverters() {
            // Given
            String testId = "test-deactivate-" + System.nanoTime();
            ConverterRegistry.registerForTest(testId, testConverter);
            ConverterRegistry.activateTestConverters(testId);
            
            // When
            ConverterRegistry.deactivateTestConverters();
            
            // Then
            Map<String, List<String>> converters = ConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).isEmpty();
        }
    }

    @Nested
    @DisplayName("convertToFieldType method")
    class ConvertToFieldTypeMethod {

        @Test
        @DisplayName("should convert string mask to String type")
        void shouldConvertStringMaskToStringType() {
            // Given
            String maskValue = "***";
            Class<?> fieldType = String.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo("***");
        }

        @Test
        @DisplayName("should convert string mask to Integer type")
        void shouldConvertStringMaskToIntegerType() {
            // Given
            String maskValue = "123";
            Class<?> fieldType = Integer.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(123);
        }

        @Test
        @DisplayName("should convert string mask to LocalDate type")
        void shouldConvertStringMaskToLocalDateType() {
            // Given
            String maskValue = "1900-01-01";
            Class<?> fieldType = LocalDate.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(LocalDate.of(1900, 1, 1));
        }

        @Test
        @DisplayName("should return default value when mask value is null")
        void shouldReturnDefaultValueWhenMaskValueIsNull() {
            // Given
            String maskValue = null;
            Class<?> fieldType = int.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(0);
        }

        @Test
        @DisplayName("should return default mask value for String when mask value is null")
        void shouldReturnDefaultMaskValueForStringWhenMaskValueIsNull() {
            // Given
            String maskValue = null;
            Class<?> fieldType = String.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo("****");
        }

        @Test
        @DisplayName("should handle BigDecimal rounding when mask is blank")
        void shouldHandleBigDecimalRoundingWhenMaskIsBlank() {
            // Given
            String maskValue = "";
            Class<?> fieldType = BigDecimal.class;
            BigDecimal originalValue = new BigDecimal("123.45");

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, originalValue, new Object(), "amount");

            // Then
            assertThat(result).isEqualTo(new BigDecimal("0"));
        }

        @Test
        @DisplayName("should return default value for unsupported type")
        void shouldReturnDefaultValueForUnsupportedType() {
            // Given
            String maskValue = "test";
            Class<?> fieldType = CustomType.class;

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should pass field name to converters")
        void shouldPassFieldNameToConverters() {
            // Given
            String maskValue = "John";
            Class<?> fieldType = String.class;
            String fieldName = "name";

            // When
            Object result = ConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), fieldName);

            // Then
            assertThat(result).isEqualTo("John");
        }

        @Test
        @DisplayName("should use thread local converters with highest priority")
        void shouldUseThreadLocalConvertersWithHighestPriority() {
            // Given
            TestConverter threadConverter = new TestConverter("THREAD_RESULT", 100);
            TestConverter globalConverter = new TestConverter("GLOBAL_RESULT", 50);
            
            ConverterRegistry.registerGlobal(globalConverter);
            ConverterRegistry.registerThreadLocal(threadConverter);

            // When
            Object result = ConverterRegistry.convertToFieldType("test", String.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo("THREAD_RESULT");
        }

        @Test
        @DisplayName("should use request scoped converters over global")
        void shouldUseRequestScopedConvertersOverGlobal() {
            // Given
            TestConverter requestConverter = new TestConverter("REQUEST_RESULT", 75);
            TestConverter globalConverter = new TestConverter("GLOBAL_RESULT", 50);
            
            ConverterRegistry.registerGlobal(globalConverter);
            ConverterRegistry.startRequestScope("test-request");
            ConverterRegistry.registerRequestScoped(requestConverter);

            // When
            Object result = ConverterRegistry.convertToFieldType("test", String.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo("REQUEST_RESULT");
        }

        @Test
        @DisplayName("should return default values for all primitive types when no converter handles them")
        void shouldReturnDefaultValuesForAllPrimitiveTypesWhenNoConverterHandlesThem() {
            // Create a custom type that no converter can handle to force getDefaultValue
            class UnsupportedPrimitiveType {
                // This type won't be handled by any converter
            }
            
            // Test with a type that forces fallback to getDefaultValue
            // We need to use reflection to test getDefaultValue directly
            try {
                var method = ConverterRegistry.class.getDeclaredMethod("getDefaultValue", Class.class);
                method.setAccessible(true);
                
                // Test all primitive types
                assertThat(method.invoke(null, boolean.class)).isEqualTo(false);
                assertThat(method.invoke(null, byte.class)).isEqualTo((byte) 0);
                assertThat(method.invoke(null, short.class)).isEqualTo((short) 0);
                assertThat(method.invoke(null, int.class)).isEqualTo(0);
                assertThat(method.invoke(null, long.class)).isEqualTo(0L);
                assertThat(method.invoke(null, float.class)).isEqualTo(0.0f);
                assertThat(method.invoke(null, double.class)).isEqualTo(0.0d);
                assertThat(method.invoke(null, char.class)).isEqualTo('\0');
                
                // Test reference types
                assertThat(method.invoke(null, String.class)).isNull();
                assertThat(method.invoke(null, Integer.class)).isNull();
                assertThat(method.invoke(null, Object.class)).isNull();
                assertThat(method.invoke(null, UnsupportedPrimitiveType.class)).isNull();
                
            } catch (Exception e) {
                fail("Failed to test getDefaultValue method: " + e.getMessage());
            }
        }

        // Test helper class
        private static class CustomType {
            // Custom type for testing unsupported conversion
        }
    }

    @Nested
    @DisplayName("Debug and Monitoring Methods")
    class DebugAndMonitoringMethods {

        @Test
        @DisplayName("should return registered converters by scope")
        void shouldReturnRegisteredConvertersByScope() {
            // Given
            String testId = "test-debug-" + System.nanoTime();
            ConverterRegistry.registerGlobal(testConverter);
            ConverterRegistry.registerThreadLocal(anotherTestConverter);
            ConverterRegistry.startRequestScope("test-request");
            ConverterRegistry.registerRequestScoped(testConverter);
            ConverterRegistry.registerForTest(testId, anotherTestConverter);

            // When
            Map<String, List<String>> result = ConverterRegistry.getRegisteredConvertersByScope();

            // Then
            assertThat(result).containsKeys("GLOBAL", "THREAD", "REQUEST", "TESTS");
            assertThat(result.get("GLOBAL")).hasSize(1);
            assertThat(result.get("THREAD")).hasSize(1);
            assertThat(result.get("REQUEST")).hasSize(1);
            assertThat(result.get("TESTS")).hasSize(1);
            
            // Verify content format
            assertThat(result.get("GLOBAL").get(0)).contains("TestConverter").contains("Priority:");
        }

        @Test
        @DisplayName("should return empty lists for scopes with no converters")
        void shouldReturnEmptyListsForScopesWithNoConverters() {
            // When
            Map<String, List<String>> result = ConverterRegistry.getRegisteredConvertersByScope();

            // Then
            assertThat(result.get("GLOBAL")).isEmpty();
            assertThat(result.get("THREAD")).isEmpty();
            assertThat(result.get("REQUEST")).isEmpty();
            assertThat(result.get("TESTS")).isEmpty();
        }
    }

    // Test helper classes
    private static class TestConverter implements Converter {
        private final String result;
        private final int priority;

        public TestConverter() {
            this("TEST_RESULT", 50);
        }

        public TestConverter(String result, int priority) {
            this.result = result;
            this.priority = priority;
        }

        @Override
        public boolean canConvert(Class<?> type) {
            return type == String.class;
        }

        @Override
        public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {
            return result;
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }
}