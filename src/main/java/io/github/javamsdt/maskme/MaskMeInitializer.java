package io.github.javamsdt.maskme;

import io.github.javamsdt.maskme.api.condition.MaskMeCondition;
import io.github.javamsdt.maskme.api.exception.MaskMeException;
import io.github.javamsdt.maskme.api.processor.MaskMeProcessor;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

/**
 * Utility class for simplified masking operations with automatic processor management.
 * Provides static methods to mask objects without manual processor lifecycle management.
 * Uses ThreadLocal to ensure thread safety and automatic cleanup.
 *
 * <p>Key benefits:
 * - No need to inject MaskMeProcessor
 * - Automatic ThreadLocal cleanup
 * - Thread-safe operation
 * - Simplified API for common use cases
 *
 * <p>Usage examples:
 * <pre>{@code
 * // Simple masking without conditions
 * UserDto masked = MaskMeInitializer.mask(userDto);
 *
 * // Masking with condition inputs
 * UserDto masked = MaskMeInitializer.mask(userDto,
 *     MaskMeOnInput.class, "maskMe",
 *     MaskPhone.class, "YES");
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeInitializer {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeInitializer.class);

    /**
     * ThreadLocal processor instance for thread-safe operations.
     * Each thread gets its own processor instance.
     */
    private static final ThreadLocal<MaskMeProcessor> PROCESSOR = ThreadLocal.withInitial(MaskMeProcessor::new);

    /**
     * Private constructor to prevent instantiation.
     */
    private MaskMeInitializer() {
        throw new MaskMeException("MaskMeInitializer is a utility class and should not be instantiated");
    }

    /**
     * Masks an object with condition inputs specified as class-input pairs.
     * Automatically manages processor lifecycle with proper cleanup.
     *
     * @param <T>             the type of object to mask
     * @param object          the object to mask
     * @param conditionInputs pairs of [ConditionClass, input, ConditionClass, input, ...]
     * @return masked object with applied conditions
     * @throws MaskMeException if condition inputs are not provided in pairs or invalid types
     *
     *                         <p>Usage:
     *                         <pre>{@code
     *                                                                                                 UserDto masked = MaskMeInitializer.mask(userDto,
     *                                                                                                     MaskMeOnInput.class, "maskMe",
     *                                                                                                     MaskPhone.class, "YES");
     *                                                                                                 }</pre>
     */
    @SuppressWarnings("unchecked")
    public static <T> T mask(T object, Object... conditionInputs) {
        if (conditionInputs.length % 2 != 0) {
            logger.error(() -> "Invalid condition inputs - must be in pairs");
            throw new MaskMeException("Condition inputs must be provided in pairs: [Class, input, Class, input, ...]");
        }

        logger.debug(() -> "Masking object with " + (conditionInputs.length / 2) + " conditions");
        MaskMeProcessor processor = PROCESSOR.get();

        try {
            // Set condition inputs in pairs
            for (int i = 0; i < conditionInputs.length; i += 2) {
                if (!(conditionInputs[i] instanceof Class<?>)) {
                    int finalI = i;
                    logger.error(() -> "Expected Class at index " + finalI + ", got: " + conditionInputs[finalI].getClass());
                    throw new MaskMeException("Expected Class at index " + i + ", got: " + conditionInputs[i].getClass());
                }

                Class<? extends MaskMeCondition> conditionClass = (Class<? extends MaskMeCondition>) conditionInputs[i];
                Object input = conditionInputs[i + 1];

                processor.setConditionInput(conditionClass, input);
            }

            return processor.process(object);
        } finally {
            processor.clearInputs();
        }
    }

    /**
     * Masks an object without any condition inputs.
     * Only conditions that don't require input (like AlwaysMaskMeCondition) will trigger.
     *
     * @param <T>    the type of object to mask
     * @param object the object to mask
     * @return masked object with unconditional masking applied
     */
    public static <T> T mask(T object) {
        logger.debug(() -> "Masking object without conditions");
        return PROCESSOR.get().process(object);
    }

    /**
     * Clears the ThreadLocal processor for the current thread.
     * Optional cleanup method - ThreadLocal cleanup happens automatically when the thread ends.
     * Useful for explicit cleanup in long-running threads.
     */
    public static void clearProcessor() {
        PROCESSOR.remove();
    }
}