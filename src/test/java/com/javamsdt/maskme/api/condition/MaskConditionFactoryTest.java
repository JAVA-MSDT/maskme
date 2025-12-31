package com.javamsdt.maskme.api.condition;

import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.implementation.condition.AlwaysMaskCondition;
import com.javamsdt.maskme.implementation.condition.MaskOnInput;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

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
class MaskConditionFactoryTest {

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
    class FrameworkProviderManagementTests {

        @Test
        @DisplayName("Should set and retrieve framework provider")
        void shouldSetAndRetrieveFrameworkProvider() {
            // Given
            TestFrameworkProvider provider = new TestFrameworkProvider();

            // When
            MaskConditionFactory.setFrameworkProvider(provider);

            // Then
            assertThat(MaskConditionFactory.getCurrentProvider())
                .isEqualTo("TestFrameworkProvider");
        }

        @Test
        @DisplayName("Should clear framework provider")
        void shouldClearFrameworkProvider() {
            // Given
            TestFrameworkProvider provider = new TestFrameworkProvider();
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
            MaskCondition condition = MaskConditionFactory.createCondition(AlwaysMaskCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskCondition.class);
            assertThat(condition.shouldMask("test", new Object())).isTrue();
        }

        @Test
        @DisplayName("Should create condition using framework provider when available")
        void shouldCreateConditionUsingFrameworkProviderWhenAvailable() {
            // Given
            TestFrameworkProvider provider = new TestFrameworkProvider();
            MaskConditionFactory.setFrameworkProvider(provider);

            // When
            MaskCondition condition = MaskConditionFactory.createCondition(AlwaysMaskCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskCondition.class);
            assertThat(provider.wasGetInstanceCalled()).isTrue();
        }

        @Test
        @DisplayName("Should fallback to reflection when framework provider returns null")
        void shouldFallbackToReflectionWhenFrameworkProviderReturnsNull() {
            // Given
            FrameworkProvider nullProvider = new FrameworkProvider() {
                @Override
                public <T> T getInstance(Class<T> type) {
                    return null;
                }
            };
            MaskConditionFactory.setFrameworkProvider(nullProvider);

            // When
            MaskCondition condition = MaskConditionFactory.createCondition(AlwaysMaskCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskCondition.class);
        }

        @Test
        @DisplayName("Should fallback to reflection when framework provider throws exception")
        void shouldFallbackToReflectionWhenFrameworkProviderThrowsException() {
            // Given
            FrameworkProvider failingProvider = new FrameworkProvider() {
                @Override
                public <T> T getInstance(Class<T> type) {
                    throw new RuntimeException("Framework unavailable");
                }
            };
            MaskConditionFactory.setFrameworkProvider(failingProvider);

            // When
            MaskCondition condition = MaskConditionFactory.createCondition(AlwaysMaskCondition.class);

            // Then
            assertThat(condition).isNotNull();
            assertThat(condition).isInstanceOf(AlwaysMaskCondition.class);
        }

        @Test
        @DisplayName("Should create different condition types")
        void shouldCreateDifferentConditionTypes() {
            // When
            MaskCondition alwaysCondition = MaskConditionFactory.createCondition(AlwaysMaskCondition.class);
            MaskCondition inputCondition = MaskConditionFactory.createCondition(MaskOnInput.class);

            // Then
            assertThat(alwaysCondition).isInstanceOf(AlwaysMaskCondition.class);
            assertThat(inputCondition).isInstanceOf(MaskOnInput.class);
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
            assertThatThrownBy(() -> MaskConditionFactory.createCondition(InvalidCondition.class))
                .isInstanceOf(MaskMeException.class)
                .hasMessageContaining("Failed to create condition")
                .hasMessageContaining("InvalidCondition");
        }

        @Test
        @DisplayName("Should throw MaskMeException for abstract condition class")
        void shouldThrowMaskMeExceptionForAbstractConditionClass() {
            // When & Then
            assertThatThrownBy(() -> MaskConditionFactory.createCondition(AbstractCondition.class))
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
    private static class TestFrameworkProvider implements FrameworkProvider {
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

    private static class InvalidCondition implements MaskCondition {
        // No default constructor
        public InvalidCondition(String param) {}

        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return false;
        }
    }

    private abstract static class AbstractCondition implements MaskCondition {
        // Abstract class cannot be instantiated
    }
}