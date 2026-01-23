package io.github.javamsdt.maskme.api.condition;

import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import io.github.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import io.github.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.*;

import java.lang.reflect.Constructor;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Comprehensive test suite for MaskMeConditionFactory class.
 * Tests factory creation patterns, framework provider integration,
 * and error handling scenarios.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskMeConditionFactory Tests")
class MaskMeConditionFactoryTest {

    @BeforeEach
    void setUp() {
        // Clear any existing framework provider
        MaskMeConditionFactory.clearFrameworkProvider();
        MaskMeLogger.enable(Level.FINE);
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        MaskMeConditionFactory.clearFrameworkProvider();
        MaskMeLogger.disable();
    }

    @Nested
    @DisplayName("Framework Provider Management Tests")
    class MaskMeFrameworkProviderManagementTests {

        @DisplayName("Test Constructor Throws Exception.")
        @Test
        void testConstructorThrowsException() {
            assertThrows(MaskMeException.class, () -> {
                try {
                    Constructor<MaskMeConditionFactory> constructor = MaskMeConditionFactory.class.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    constructor.newInstance();
                } catch (Exception e) {
                    if (e.getCause() instanceof MaskMeException) {
                        throw e.getCause();
                    }
                    throw new RuntimeException(e);
                }
            });
        }

        @Test
        @DisplayName("Should set and retrieve framework provider")
        void shouldSetAndRetrieveFrameworkProvider() {
            // Given
            TestMaskMeFrameworkProvider provider = new TestMaskMeFrameworkProvider();

            // When
            MaskMeConditionFactory.setFrameworkProvider(provider);

            // Then
            assertThat(MaskMeConditionFactory.getCurrentProvider())
                    .isEqualTo("TestMaskMeFrameworkProvider");
        }

        @Test
        @DisplayName("Should clear framework provider")
        void shouldClearFrameworkProvider() {
            // Given
            TestMaskMeFrameworkProvider provider = new TestMaskMeFrameworkProvider();
            MaskMeConditionFactory.setFrameworkProvider(provider);

            // When
            MaskMeConditionFactory.clearFrameworkProvider();

            // Then
            assertThat(MaskMeConditionFactory.getCurrentProvider())
                    .isEqualTo("Pure-Java");
        }

        @Test
        @DisplayName("Should return Pure-Java when no provider is set")
        void shouldReturnPureJavaWhenNoProviderIsSet() {
            // When & Then
            assertThat(MaskMeConditionFactory.getCurrentProvider())
                    .isEqualTo("Pure-Java");
        }
    }

    @Nested
    @DisplayName("Condition Creation Tests")
    class ConditionCreationTests {

        @Test
        @DisplayName("Should create condition using reflection when no framework provider")
        void shouldCreateConditionUsingReflectionWhenNoFrameworkProvider() {
            // When
            MaskMeCondition condition = MaskMeConditionFactory.createCondition(AlwaysMaskMeCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskMeCondition.class);
            assertThat(condition.shouldMask("test", new Object())).isTrue();
        }

        @Test
        @DisplayName("Should create condition using framework provider when available")
        void shouldCreateConditionUsingFrameworkProviderWhenAvailable() {
            // Given
            TestMaskMeFrameworkProvider provider = new TestMaskMeFrameworkProvider();
            MaskMeConditionFactory.setFrameworkProvider(provider);

            // When
            MaskMeCondition condition = MaskMeConditionFactory.createCondition(AlwaysMaskMeCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskMeCondition.class);
            assertThat(provider.wasGetInstanceCalled()).isTrue();
        }

        @Test
        @DisplayName("Should fallback to reflection when framework provider returns null")
        void shouldFallbackToReflectionWhenFrameworkProviderReturnsNull() {
            // Given
            MaskMeFrameworkProvider nullProvider = new MaskMeFrameworkProvider() {
                @Override
                public <T> T getInstance(Class<T> type) {
                    return null;
                }
            };
            MaskMeConditionFactory.setFrameworkProvider(nullProvider);

            // When
            MaskMeCondition condition = MaskMeConditionFactory.createCondition(AlwaysMaskMeCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskMeCondition.class);
        }

        @Test
        @DisplayName("Should fallback to reflection when framework provider throws exception")
        void shouldFallbackToReflectionWhenFrameworkProviderThrowsException() {
            // Given
            MaskMeFrameworkProvider failingProvider = new MaskMeFrameworkProvider() {
                @Override
                public <T> T getInstance(Class<T> type) {
                    throw new RuntimeException("Framework unavailable");
                }
            };
            MaskMeConditionFactory.setFrameworkProvider(failingProvider);

            // When
            MaskMeCondition condition = MaskMeConditionFactory.createCondition(AlwaysMaskMeCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskMeCondition.class);
        }

        @Test
        @DisplayName("Should create different condition types")
        void shouldCreateDifferentConditionTypes() {
            // When
            MaskMeCondition alwaysCondition = MaskMeConditionFactory.createCondition(AlwaysMaskMeCondition.class);
            MaskMeCondition inputCondition = MaskMeConditionFactory.createCondition(MaskMeOnInput.class);

            // Then
            assertThat(alwaysCondition).isInstanceOf(AlwaysMaskMeCondition.class);
            assertThat(inputCondition).isInstanceOf(MaskMeOnInput.class);
            assertThat(alwaysCondition).isNotSameAs(inputCondition);
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should throw MaskMeException for condition without default constructor")
        void shouldThrowMaskMeExceptionForConditionWithoutDefaultConstructor() {
            // When & Then
            assertThatThrownBy(() -> MaskMeConditionFactory.createCondition(InvalidMeCondition.class))
                    .isInstanceOf(MaskMeException.class)
                    .hasMessageContaining("Failed to create condition")
                    .hasMessageContaining("InvalidMeCondition");
        }

        @Test
        @DisplayName("Should throw MaskMeException for abstract condition class")
        void shouldThrowMaskMeExceptionForAbstractConditionClass() {
            // When & Then
            assertThatThrownBy(() -> MaskMeConditionFactory.createCondition(AbstractMeCondition.class))
                    .isInstanceOf(MaskMeException.class)
                    .hasMessageContaining("Failed to create condition");
        }

        @Test
        @DisplayName("Should handle null condition class gracefully")
        void shouldHandleNullConditionClassGracefully() {
            // When & Then
            assertThatThrownBy(() -> MaskMeConditionFactory.createCondition(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    // Test helper classes
    private static class TestMaskMeFrameworkProvider implements MaskMeFrameworkProvider {
        private boolean getInstanceCalled = false;

        @Override
        public <T> T getInstance(Class<T> type) {
            getInstanceCalled = true;
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                return null;
            }
        }

        public boolean wasGetInstanceCalled() {
            return getInstanceCalled;
        }
    }

    private static class InvalidMeCondition implements MaskMeCondition {
        // No default constructor
        public InvalidMeCondition(String ignoredParam) {
        }

        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            return false;
        }
    }

    private abstract static class AbstractMeCondition implements MaskMeCondition {
        // Abstract class cannot be instantiated
    }
}