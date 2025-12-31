package com.javamsdt.maskme.api.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMeException")
class MaskMeExceptionTest {

    @Nested
    @DisplayName("Constructor with message and cause")
    class MessageAndCauseConstructor {

        @Test
        @DisplayName("should create exception with message and cause")
        void shouldCreateExceptionWithMessageAndCause() {
            String message = "Test error message";
            RuntimeException cause = new RuntimeException("Root cause");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should create exception with null message and valid cause")
        void shouldCreateExceptionWithNullMessageAndValidCause() {
            String message = null;
            RuntimeException cause = new RuntimeException("Root cause");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isNull();
            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("should create exception with valid message and null cause")
        void shouldCreateExceptionWithValidMessageAndNullCause() {
            String message = "Test error message";
            Throwable cause = null;

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("should create exception with both null message and cause")
        void shouldCreateExceptionWithBothNullMessageAndCause() {
            String message = null;
            Throwable cause = null;

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isNull();
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("should create exception with empty message and valid cause")
        void shouldCreateExceptionWithEmptyMessageAndValidCause() {
            String message = "";
            RuntimeException cause = new RuntimeException("Root cause");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEmpty();
            assertThat(exception.getCause()).isSameAs(cause);
        }

        @Test
        @DisplayName("should create exception with different exception types as cause")
        void shouldCreateExceptionWithDifferentExceptionTypesAsCause() {
            String message = "Test message";
            IllegalArgumentException cause = new IllegalArgumentException("Invalid argument");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Constructor with message only")
    class MessageOnlyConstructor {

        @Test
        @DisplayName("should create exception with message only")
        void shouldCreateExceptionWithMessageOnly() {
            String message = "Test error message";

            MaskMeException exception = new MaskMeException(message);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isNull();
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should create exception with null message")
        void shouldCreateExceptionWithNullMessage() {
            String message = null;

            MaskMeException exception = new MaskMeException(message);

            assertThat(exception.getMessage()).isNull();
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("should create exception with empty message")
        void shouldCreateExceptionWithEmptyMessage() {
            String message = "";

            MaskMeException exception = new MaskMeException(message);

            assertThat(exception.getMessage()).isEmpty();
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("should create exception with whitespace message")
        void shouldCreateExceptionWithWhitespaceMessage() {
            String message = "   ";

            MaskMeException exception = new MaskMeException(message);

            assertThat(exception.getMessage()).isEqualTo("   ");
            assertThat(exception.getCause()).isNull();
        }

        @Test
        @DisplayName("should create exception with long message")
        void shouldCreateExceptionWithLongMessage() {
            String message = "This is a very long error message that contains multiple words and should be handled properly by the exception constructor without any issues";

            MaskMeException exception = new MaskMeException(message);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isNull();
        }
    }

    @Nested
    @DisplayName("Constructor with cause only")
    class CauseOnlyConstructor {

        @Test
        @DisplayName("should create exception with cause only")
        void shouldCreateExceptionWithCauseOnly() {
            RuntimeException cause = new RuntimeException("Root cause");

            MaskMeException exception = new MaskMeException(cause);

            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getMessage()).isEqualTo(cause.toString());
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should create exception with null cause")
        void shouldCreateExceptionWithNullCause() {
            Throwable cause = null;

            MaskMeException exception = new MaskMeException(cause);

            assertThat(exception.getCause()).isNull();
            assertThat(exception.getMessage()).isNull();
        }

        @Test
        @DisplayName("should create exception with different exception types as cause")
        void shouldCreateExceptionWithDifferentExceptionTypesAsCause() {
            IllegalStateException cause = new IllegalStateException("Invalid state");

            MaskMeException exception = new MaskMeException(cause);

            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(IllegalStateException.class);
            assertThat(exception.getMessage()).isEqualTo(cause.toString());
        }

        @Test
        @DisplayName("should create exception with nested cause")
        void shouldCreateExceptionWithNestedCause() {
            RuntimeException rootCause = new RuntimeException("Root cause");
            IllegalArgumentException intermediateCause = new IllegalArgumentException("Intermediate cause", rootCause);

            MaskMeException exception = new MaskMeException(intermediateCause);

            assertThat(exception.getCause()).isSameAs(intermediateCause);
            assertThat(exception.getCause().getCause()).isSameAs(rootCause);
            assertThat(exception.getMessage()).isEqualTo(intermediateCause.toString());
        }

        @Test
        @DisplayName("should create exception with Error as cause")
        void shouldCreateExceptionWithErrorAsCause() {
            OutOfMemoryError cause = new OutOfMemoryError("Out of memory");

            MaskMeException exception = new MaskMeException(cause);

            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(OutOfMemoryError.class);
            assertThat(exception.getMessage()).isEqualTo(cause.toString());
        }
    }

    @Nested
    @DisplayName("Exception inheritance and behavior")
    class InheritanceAndBehavior {

        @Test
        @DisplayName("should be instance of RuntimeException")
        void shouldBeInstanceOfRuntimeException() {
            MaskMeException exception = new MaskMeException("Test message");

            assertThat(exception).isInstanceOf(RuntimeException.class);
            assertThat(exception).isInstanceOf(Exception.class);
            assertThat(exception).isInstanceOf(Throwable.class);
        }

        @Test
        @DisplayName("should maintain stack trace")
        void shouldMaintainStackTrace() {
            MaskMeException exception = new MaskMeException("Test message");

            assertThat(exception.getStackTrace()).isNotEmpty();
            assertThat(exception.getStackTrace()[0].getMethodName()).isEqualTo("shouldMaintainStackTrace");
        }

        @Test
        @DisplayName("should support suppressed exceptions")
        void shouldSupportSuppressedExceptions() {
            MaskMeException exception = new MaskMeException("Test message");
            RuntimeException suppressed = new RuntimeException("Suppressed exception");

            exception.addSuppressed(suppressed);

            assertThat(exception.getSuppressed()).hasSize(1);
            assertThat(exception.getSuppressed()[0]).isSameAs(suppressed);
        }
    }

    @Nested
    @DisplayName("Real-world usage scenarios")
    class RealWorldScenarios {

        @Test
        @DisplayName("should handle condition instantiation failure scenario")
        void shouldHandleConditionInstantiationFailureScenario() {
            String message = "Failed to instantiate condition: com.example.CustomCondition";
            NoSuchMethodException cause = new NoSuchMethodException("No default constructor");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(NoSuchMethodException.class);
        }

        @Test
        @DisplayName("should handle field access error scenario")
        void shouldHandleFieldAccessErrorScenario() {
            String message = "Failed to access field 'sensitiveData' on object";
            IllegalAccessException cause = new IllegalAccessException("Field is not accessible");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(IllegalAccessException.class);
        }

        @Test
        @DisplayName("should handle type conversion failure scenario")
        void shouldHandleTypeConversionFailureScenario() {
            String message = "Failed to convert mask value '***' to type java.time.LocalDate";
            ClassCastException cause = new ClassCastException("Cannot cast String to LocalDate");

            MaskMeException exception = new MaskMeException(message, cause);

            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isSameAs(cause);
            assertThat(exception.getCause()).isInstanceOf(ClassCastException.class);
        }
    }
}