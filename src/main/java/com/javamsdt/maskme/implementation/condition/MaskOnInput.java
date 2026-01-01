/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.condition;

import com.javamsdt.maskme.api.condition.MaskCondition;

import java.util.Map;

/**
 * Conditional mask implementation that compares runtime input values to determine masking behavior.
 * This condition enables dynamic masking based on external inputs such as request headers,
 * user permissions, or configuration flags passed at runtime.
 * 
 * <p>The condition compares two input values:
 * <ul>
 *   <li><b>inputOne:</b> The actual runtime input value</li>
 *   <li><b>inputOneConfirmation:</b> The expected value for comparison</li>
 * </ul>
 * 
 * <p>Masking occurs when both values are present and match (case-insensitive).
 * 
 * <p>Use cases:
 * - Mask fields based on request headers (e.g., "Mask-Sensitive: true")
 * - Apply role-based masking with user permission flags
 * - Enable/disable masking based on client type or environment
 * - Implement feature flags for conditional data hiding
 * 
 * <p>Example usage:
 * <pre>{@code
 * // In controller:
 * processor.setConditionInput(MaskOnInput.class, "ADMIN");
 * condition.setExpectedInput("ADMIN");
 * 
 * // In DTO:
 * @MaskMe(conditions = {MaskOnInput.class}, maskValue = "[CLASSIFIED]")
 * String sensitiveData;
 * }</pre>
 * 
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskOnInput implements MaskCondition {

    /**
     * Key for the primary input value in the input map.
     * Use this constant when setting the actual runtime input value.
     */
    public static final String MASK_ON_INPUT_ONE_KEY = "inputOne";
    
    /**
     * Key for the confirmation input value in the input map.
     * Use this constant when setting the expected value for comparison.
     */
    public static final String MASK_ON_INPUT_ONE_CONFIRMATION_KEY = "inputOneConfirmation";
    
    private String input;
    private String expectedInput;

    /**
     * Determines whether masking should occur by comparing input values.
     * Returns true when both input and expectedInput are non-null and match
     * using case-insensitive string comparison.
     * 
     * <p>Masking logic:
     * - Returns true if input.equalsIgnoreCase(expectedInput)
     * - Returns false if either value is null or they don't match
     * - Ignores fieldValue and containingObject parameters
     * 
     * @param fieldValue the current value of the field being evaluated (ignored)
     * @param containingObject the object that contains this field (ignored)
     * @return true if input matches expectedInput (case-insensitive), false otherwise
     */
    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return input != null && input.equalsIgnoreCase(expectedInput);
    }

    /**
     * Accepts a runtime input object for masking decisions.
     * Expects a String input that will be used for comparison.
     * 
     * <p>Expected input: String value to compare against expectedInput
     * 
     * <p>The method safely handles:
     * - Null input objects
     * - Non-string values (ignored)
     * 
     * @param input String value for comparison
     */
    @Override
    public void setInput(Object input) {
        if (input instanceof String) {
            this.input = (String) input;
        }
    }

    /**
     * Sets the expected input value for comparison.
     * This method allows setting the confirmation value separately.
     * 
     * @param expectedInput the expected value for comparison
     */
    public void setExpectedInput(String expectedInput) {
        this.expectedInput = expectedInput;
    }
}
