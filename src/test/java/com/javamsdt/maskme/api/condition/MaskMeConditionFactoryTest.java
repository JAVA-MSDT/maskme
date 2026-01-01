package com.javamsdt.maskme.api.condition;

import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskMeCondition;
import com.javamsdt.maskme.implementation.condition.MaskMeOnInput;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive test suite for MaskConditionFactory class.
 * Tests factory creation patterns, framework provider integration,
 * and error handling scenarios.
 *
 * @author Ahmed Samy
 * @since 1.0.0
 */
@DisplayName("MaskConditionFactory Tests")
class MaskMeConditionFactoryTest {

    @BeforeEach
    void setUp() {
        // Clear any existing framework provider
        MaskConditionFactory.clearFrameworkProvider();
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        MaskConditionFactory.clearFrameworkProvider();
    }

    @Nested
    @DisplayName("Framework Provider Management Tests")
    class MaskMeFrameworkProviderManagementTests {

        @Test
        @DisplayName("Should set and retrieve framework provider")
        void shouldSetAndRetrieveFrameworkProvider() {
            // Given
            TestMaskMeFrameworkProvider provider = new TestMaskMeFrameworkProvider();

            // When
            MaskConditionFactory.setFrameworkProvider(provider);

            // Then
            assertThat(MaskConditionFactory.getCurrentProvider())
                    .isEqualTo("TestMaskMeFrameworkProvider");
        }

        @Test
        @DisplayName("Should clear framework provider")
        void shouldClearFrameworkProvider() {
            // Given
            TestMaskMeFrameworkProvider provider = new TestMaskMeFrameworkProvider();
            MaskConditionFactory.setFrameworkProvider(provider);

            // When
            MaskConditionFactory.clearFrameworkProvider();

            // Then
            assertThat(MaskConditionFactory.getCurrentProvider())
                    .isEqualTo("Pure-Java");
        }

        @Test
        @DisplayName("Should return Pure-Java when no provider is set")
        void shouldReturnPureJavaWhenNoProviderIsSet() {
            // When & Then
            assertThat(MaskConditionFactory.getCurrentProvider())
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
            MaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);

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
            MaskConditionFactory.setFrameworkProvider(provider);

            // When
            MaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);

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
            MaskConditionFactory.setFrameworkProvider(nullProvider);

            // When
            MaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);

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
            MaskConditionFactory.setFrameworkProvider(failingProvider);

            // When
            MaskMeCondition condition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskMeCondition.class);
        }

        @Test
        @DisplayName("Should create different condition types")
        void shouldCreateDifferentConditionTypes() {
            // When
            MaskMeCondition alwaysCondition = MaskConditionFactory.createCondition(AlwaysMaskMeCondition.class);
            MaskMeCondition inputCondition = MaskConditionFactory.createCondition(MaskMeOnInput.class);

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
            assertThatThrownBy(() -> MaskConditionFactory.createCondition(InvalidMeCondition.class))
                    .isInstanceOf(MaskMeException.class)
                    .hasMessageContaining("Failed to create condition")
                    .hasMessageContaining("InvalidMeCondition");
        }

        @Test
        @DisplayName("Should throw MaskMeException for abstract condition class")
        void shouldThrowMaskMeExceptionForAbstractConditionClass() {
            // When & Then
            assertThatThrownBy(() -> MaskConditionFactory.createCondition(AbstractMeCondition.class))
                    .isInstanceOf(MaskMeException.class)
                    .hasMessageContaining("Failed to create condition");
        }

        @Test
        @DisplayName("Should handle null condition class gracefully")
        void shouldHandleNullConditionClassGracefully() {
            // When & Then
            assertThatThrownBy(() -> MaskConditionFactory.createCondition(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("Cannot invoke \"java.lang.Class.getName()\" because \"conditionClass\" is null");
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
        public InvalidMeCondition(String param) {
        }

        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return false;
        }
    }

    private abstract static class AbstractMeCondition implements MaskMeCondition {
        // Abstract class cannot be instantiated
    }
}