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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

@DisplayName("MaskMeConverterRegistry Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MaskMeMaskMeConverterRegistryTest {

    private TestMaskMeConverter testConverter;
    private TestMaskMeConverter anotherTestConverter;

    @BeforeEach
    void setUp() {
        // Clean up all scopes before each test
        cleanupAllScopes();
        
        testConverter = new TestMaskMeConverter();
        anotherTestConverter = new TestMaskMeConverter();
    }

    @AfterEach
    void tearDown() {
        // Clean up all scopes after each test
        cleanupAllScopes();
    }
    
    private void cleanupAllScopes() {
        MaskMeConverterRegistry.clearGlobal();
        MaskMeConverterRegistry.clearThreadLocal();
        MaskMeConverterRegistry.clearRequestScope();
        MaskMeConverterRegistry.endRequestScope();
        
        // Clear test scopes - use reflection to access the private field
        try {
            var testConvertersField = MaskMeConverterRegistry.class.getDeclaredField("TEST_CONVERTERS");
            testConvertersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            var testConverters = (Map<String, List<MaskMeConverter>>) testConvertersField.get(null);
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
            var constructor = MaskMeConverterRegistry.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            
            // When & Then
            var exception = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> {
                constructor.newInstance();
            });
            
            assertThat(exception.getCause()).isInstanceOf(MaskMeException.class);
            assertThat(exception.getCause().getMessage()).isEqualTo("MaskMeConverterRegistry is not to be initialized");
        }
    }

    @Nested
    @DisplayName("Global Scope Methods")
    class GlobalScopeMethods {

        @Test
        @DisplayName("should register converter globally")
        void shouldRegisterConverterGlobally() {
            // When
            MaskMeConverterRegistry.registerGlobal(testConverter);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).hasSize(1);
            assertThat(converters.get("GLOBAL").get(0)).contains("TestMaskMeConverter");
        }

        @Test
        @DisplayName("should not register null converter globally")
        void shouldNotRegisterNullConverterGlobally() {
            // When
            MaskMeConverterRegistry.registerGlobal(null);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).isEmpty();
        }

        @Test
        @DisplayName("should register multiple converters globally")
        void shouldRegisterMultipleConvertersGlobally() {
            // When
            MaskMeConverterRegistry.registerGlobal(testConverter);
            MaskMeConverterRegistry.registerGlobal(anotherTestConverter);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).hasSize(2);
        }

        @Test
        @DisplayName("should unregister converter globally")
        void shouldUnregisterConverterGlobally() {
            // Given
            MaskMeConverterRegistry.registerGlobal(testConverter);
            
            // When
            boolean removed = MaskMeConverterRegistry.unregisterGlobal(testConverter);
            
            // Then
            assertThat(removed).isTrue();
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("GLOBAL")).isEmpty();
        }

        @Test
        @DisplayName("should return false when unregistering non-existent converter")
        void shouldReturnFalseWhenUnregisteringNonExistentConverter() {
            // When
            boolean removed = MaskMeConverterRegistry.unregisterGlobal(testConverter);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should return false when unregistering null converter")
        void shouldReturnFalseWhenUnregisteringNullConverter() {
            // When
            boolean removed = MaskMeConverterRegistry.unregisterGlobal(null);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should clear all global converters")
        void shouldClearAllGlobalConverters() {
            // Given
            MaskMeConverterRegistry.registerGlobal(testConverter);
            MaskMeConverterRegistry.registerGlobal(anotherTestConverter);
            
            // When
            MaskMeConverterRegistry.clearGlobal();
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
            MaskMeConverterRegistry.registerThreadLocal(testConverter);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).hasSize(1);
            assertThat(converters.get("THREAD").get(0)).contains("TestMaskMeConverter");
        }

        @Test
        @DisplayName("should not register null converter thread locally")
        void shouldNotRegisterNullConverterThreadLocally() {
            // When
            MaskMeConverterRegistry.registerThreadLocal(null);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
                    MaskMeConverterRegistry.registerThreadLocal(testConverter);
                    Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
                    assertThat(converters.get("THREAD")).hasSize(1);
                } finally {
                    latch.countDown();
                }
            });
            
            // Thread 2
            executor.submit(() -> {
                try {
                    Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
            MaskMeConverterRegistry.registerThreadLocal(testConverter);
            
            // When
            boolean removed = MaskMeConverterRegistry.unregisterThreadLocal(testConverter);
            
            // Then
            assertThat(removed).isTrue();
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).isEmpty();
        }

        @Test
        @DisplayName("should return false when unregistering non-existent thread local converter")
        void shouldReturnFalseWhenUnregisteringNonExistentThreadLocalConverter() {
            // When
            boolean removed = MaskMeConverterRegistry.unregisterThreadLocal(testConverter);
            
            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("should clear all thread local converters")
        void shouldClearAllThreadLocalConverters() {
            // Given
            MaskMeConverterRegistry.registerThreadLocal(testConverter);
            MaskMeConverterRegistry.registerThreadLocal(anotherTestConverter);
            
            // When
            MaskMeConverterRegistry.clearThreadLocal();
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
            MaskMeConverterRegistry.startRequestScope("request-123");
            
            // Then - should be able to register request scoped converters
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).hasSize(1);
        }

        @Test
        @DisplayName("should clear previous converters when starting new request scope")
        void shouldClearPreviousConvertersWhenStartingNewRequestScope() {
            // Given
            MaskMeConverterRegistry.startRequestScope("request-1");
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            
            // When
            MaskMeConverterRegistry.startRequestScope("request-2");
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should end request scope")
        void shouldEndRequestScope() {
            // Given
            MaskMeConverterRegistry.startRequestScope("request-123");
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            
            // When
            MaskMeConverterRegistry.endRequestScope();
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should register converter in request scope")
        void shouldRegisterConverterInRequestScope() {
            // Given
            MaskMeConverterRegistry.startRequestScope("request-123");
            
            // When
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).hasSize(1);
            assertThat(converters.get("REQUEST").get(0)).contains("TestMaskMeConverter");
        }

        @Test
        @DisplayName("should not register converter when no request scope is active")
        void shouldNotRegisterConverterWhenNoRequestScopeIsActive() {
            // When
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should not register null converter in request scope")
        void shouldNotRegisterNullConverterInRequestScope() {
            // Given
            MaskMeConverterRegistry.startRequestScope("request-123");
            
            // When
            MaskMeConverterRegistry.registerRequestScoped(null);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("REQUEST")).isEmpty();
        }

        @Test
        @DisplayName("should clear request scope converters")
        void shouldClearRequestScopeConverters() {
            // Given
            MaskMeConverterRegistry.startRequestScope("request-123");
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            MaskMeConverterRegistry.registerRequestScoped(anotherTestConverter);
            
            // When
            MaskMeConverterRegistry.clearRequestScope();
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
            MaskMeConverterRegistry.registerForTest(testId, testConverter);
            
            // Then
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId);
            assertThat(testMaskMeConverters).hasSize(1);
            assertThat(testMaskMeConverters.get(0)).isEqualTo(testConverter);
        }

        @Test
        @DisplayName("should not register null converter for test scope")
        void shouldNotRegisterNullConverterForTestScope() {
            // Given
            String testId = "test-null-" + System.nanoTime();
            
            // When
            MaskMeConverterRegistry.registerForTest(testId, null);
            
            // Then
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId);
            assertThat(testMaskMeConverters).isEmpty();
        }

        @Test
        @DisplayName("should not register converter for null test ID")
        void shouldNotRegisterConverterForNullTestId() {
            // When
            MaskMeConverterRegistry.registerForTest(null, testConverter);
            
            // Then - should handle null gracefully and return empty list
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters("some-test");
            assertThat(testMaskMeConverters).isEmpty();
        }

        @Test
        @DisplayName("should register multiple converters for same test")
        void shouldRegisterMultipleConvertersForSameTest() {
            // Given
            String testId = "test-multiple-" + System.nanoTime();
            
            // When
            MaskMeConverterRegistry.registerForTest(testId, testConverter);
            MaskMeConverterRegistry.registerForTest(testId, anotherTestConverter);
            
            // Then
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId);
            assertThat(testMaskMeConverters).hasSize(2);
        }

        @Test
        @DisplayName("should isolate converters between different tests")
        void shouldIsolateConvertersBetweenDifferentTests() {
            // Given
            String testId1 = "test-isolate-1-" + System.nanoTime();
            String testId2 = "test-isolate-2-" + System.nanoTime();
            
            // When
            MaskMeConverterRegistry.registerForTest(testId1, testConverter);
            MaskMeConverterRegistry.registerForTest(testId2, anotherTestConverter);
            
            // Then
            List<MaskMeConverter> test1MaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId1);
            List<MaskMeConverter> test2MaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId2);
            
            assertThat(test1MaskMeConverters).hasSize(1);
            assertThat(test2MaskMeConverters).hasSize(1);
            assertThat(test1MaskMeConverters.get(0)).isEqualTo(testConverter);
            assertThat(test2MaskMeConverters.get(0)).isEqualTo(anotherTestConverter);
        }

        @Test
        @DisplayName("should clear test scope")
        void shouldClearTestScope() {
            // Given
            String testId = "test-clear-" + System.nanoTime();
            MaskMeConverterRegistry.registerForTest(testId, testConverter);
            MaskMeConverterRegistry.registerForTest(testId, anotherTestConverter);
            
            // When
            MaskMeConverterRegistry.clearTestScope(testId);
            
            // Then
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters(testId);
            assertThat(testMaskMeConverters).isEmpty();
        }

        @Test
        @DisplayName("should return empty list for non-existent test")
        void shouldReturnEmptyListForNonExistentTest() {
            // When
            List<MaskMeConverter> testMaskMeConverters = MaskMeConverterRegistry.getTestConverters("non-existent-" + System.nanoTime());
            
            // Then
            assertThat(testMaskMeConverters).isEmpty();
        }

        @Test
        @DisplayName("should activate test converters")
        void shouldActivateTestConverters() {
            // Given
            String testId = "test-activate-" + System.nanoTime();
            MaskMeConverterRegistry.registerForTest(testId, testConverter);
            
            // When
            MaskMeConverterRegistry.activateTestConverters(testId);
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
            assertThat(converters.get("THREAD")).hasSize(1);
        }

        @Test
        @DisplayName("should deactivate test converters")
        void shouldDeactivateTestConverters() {
            // Given
            String testId = "test-deactivate-" + System.nanoTime();
            MaskMeConverterRegistry.registerForTest(testId, testConverter);
            MaskMeConverterRegistry.activateTestConverters(testId);
            
            // When
            MaskMeConverterRegistry.deactivateTestConverters();
            
            // Then
            Map<String, List<String>> converters = MaskMeConverterRegistry.getRegisteredConvertersByScope();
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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, originalValue, new Object(), "amount");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), "field");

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
            Object result = MaskMeConverterRegistry.convertToFieldType(maskValue, fieldType, null, new Object(), fieldName);

            // Then
            assertThat(result).isEqualTo("John");
        }

        @Test
        @DisplayName("should use thread local converters with highest priority")
        void shouldUseThreadLocalConvertersWithHighestPriority() {
            // Given
            TestMaskMeConverter threadConverter = new TestMaskMeConverter("THREAD_RESULT", 100);
            TestMaskMeConverter globalConverter = new TestMaskMeConverter("GLOBAL_RESULT", 50);
            
            MaskMeConverterRegistry.registerGlobal(globalConverter);
            MaskMeConverterRegistry.registerThreadLocal(threadConverter);

            // When
            Object result = MaskMeConverterRegistry.convertToFieldType("test", String.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo("THREAD_RESULT");
        }

        @Test
        @DisplayName("should use request scoped converters over global")
        void shouldUseRequestScopedConvertersOverGlobal() {
            // Given
            TestMaskMeConverter requestConverter = new TestMaskMeConverter("REQUEST_RESULT", 75);
            TestMaskMeConverter globalConverter = new TestMaskMeConverter("GLOBAL_RESULT", 50);
            
            MaskMeConverterRegistry.registerGlobal(globalConverter);
            MaskMeConverterRegistry.startRequestScope("test-request");
            MaskMeConverterRegistry.registerRequestScoped(requestConverter);

            // When
            Object result = MaskMeConverterRegistry.convertToFieldType("test", String.class, null, new Object(), "field");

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
                var method = MaskMeConverterRegistry.class.getDeclaredMethod("getDefaultValue", Class.class);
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
            MaskMeConverterRegistry.registerGlobal(testConverter);
            MaskMeConverterRegistry.registerThreadLocal(anotherTestConverter);
            MaskMeConverterRegistry.startRequestScope("test-request");
            MaskMeConverterRegistry.registerRequestScoped(testConverter);
            MaskMeConverterRegistry.registerForTest(testId, anotherTestConverter);

            // When
            Map<String, List<String>> result = MaskMeConverterRegistry.getRegisteredConvertersByScope();

            // Then
            assertThat(result).containsKeys("GLOBAL", "THREAD", "REQUEST", "TESTS");
            assertThat(result.get("GLOBAL")).hasSize(1);
            assertThat(result.get("THREAD")).hasSize(1);
            assertThat(result.get("REQUEST")).hasSize(1);
            assertThat(result.get("TESTS")).hasSize(1);
            
            // Verify content format
            assertThat(result.get("GLOBAL").get(0)).contains("TestMaskMeConverter").contains("Priority:");
        }

        @Test
        @DisplayName("should return empty lists for scopes with no converters")
        void shouldReturnEmptyListsForScopesWithNoConverters() {
            // When
            Map<String, List<String>> result = MaskMeConverterRegistry.getRegisteredConvertersByScope();

            // Then
            assertThat(result.get("GLOBAL")).isEmpty();
            assertThat(result.get("THREAD")).isEmpty();
            assertThat(result.get("REQUEST")).isEmpty();
            assertThat(result.get("TESTS")).isEmpty();
        }
    }

    // Test helper classes
    private static class TestMaskMeConverter implements MaskMeConverter {
        private final String result;
        private final int priority;

        public TestMaskMeConverter() {
            this("TEST_RESULT", 50);
        }

        public TestMaskMeConverter(String result, int priority) {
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