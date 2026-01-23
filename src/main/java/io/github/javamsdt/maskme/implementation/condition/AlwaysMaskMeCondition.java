/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.implementation.condition;


import io.github.javamsdt.maskme.api.condition.MaskMeCondition;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

/**
 * Simple mask condition that always returns true for masking evaluation.
 * This condition provides unconditional masking behavior, ensuring that
 * any field annotated with this condition will always be masked regardless
 * of runtime context, field values, or containing object state.
 *
 * <p>Use cases as below and not only:
 * - Always mask sensitive fields like passwords, SSNs, or credit card numbers
 * - Provide default masking behavior for fields that should never be exposed
 * - Implement fail-safe masking for critical security fields
 * - Use as a base condition when no conditional logic is needed
 *
 * <p>Example usage:
 * <pre>{@code
 * public record UserDto(
 *     @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "***")
 *     String password,
 *
 *     @MaskMe(conditions = {AlwaysMaskMeCondition.class})
 *     String ssn
 * ) {}
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class AlwaysMaskMeCondition implements MaskMeCondition {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(AlwaysMaskMeCondition.class);

    /**
     * Always returns true to indicate that masking should occur.
     * This method provides unconditional masking behavior and ignores
     * all input parameters since the decision is predetermined.
     *
     * <p>This implementation ensures that any field annotated with
     * AlwaysMaskMeCondition will be masked in all scenarios, providing
     * consistent security behavior regardless of runtime conditions.
     *
     * @param maskedFieldValue            the current value of the field being evaluated (ignored)
     * @param objectContainingMaskedField the object that contains this field (ignored)
     * @return always true to indicate masking should occur
     */
    @Override
    public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
        logger.debug(() -> "AlwaysMaskMeCondition: returning true");
        return true;
    }
}
