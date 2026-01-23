package io.github.javamsdt.maskme.api.exception;

/**
 * Runtime exception thrown when masking operations encounter unrecoverable errors.
 * Wraps underlying exceptions from reflection, instantiation, or conversion failures
 * to provide consistent error handling across the masking library.
 *
 * <p>Common scenarios:
 * - Failed to create MaskMeCondition instances
 * - Field access errors during processing
 * - Type conversion failures in converters
 * - Missing required fields or methods
 *
 * <p>Use cases:
 * - Condition factory instantiation failures
 * - Reflection-based field access errors
 * - Invalid converter configurations
 * - Missing Spring context dependencies
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeException extends RuntimeException {

    /**
     * Creates a new MaskMeException with a detailed message and root cause.
     *
     * @param message descriptive error message
     * @param cause   the underlying exception that triggered this error
     */
    public MaskMeException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new MaskMeException with a descriptive message only.
     *
     * @param message descriptive error message
     */
    public MaskMeException(String message) {
        super(message);
    }

    /**
     * Creates a new MaskMeException wrapping an underlying cause.
     *
     * @param cause the underlying exception that triggered this error
     */
    public MaskMeException(Throwable cause) {
        super(cause);
    }
}
