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
 * processor.setConditionInput(MaskOnInput.class, Map.of(
 *     MaskOnInput.MASK_ON_INPUT_ONE_KEY, "ADMIN",
 *     MaskOnInput.MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "ADMIN"
 * ));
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
     * Accepts a runtime input map containing the values to compare for masking decisions.
     * Extracts the input and expectedInput values from the provided map using
     * predefined keys for consistent parameter passing.
     * 
     * <p>Expected map structure:
     * <pre>{@code
     * Map.of(
     *     MASK_ON_INPUT_ONE_KEY, "actualValue",
     *     MASK_ON_INPUT_ONE_CONFIRMATION_KEY, "expectedValue"
     * )
     * }</pre>
     * 
     * <p>The method safely handles:
     * - Empty or null input maps
     * - Missing keys in the input map
     * - Non-string values (cast to String)
     * 
     * @param input map containing the runtime input values for comparison
     */
    @Override
    public void setInput(Map<String, Object> input) {
        if (!input.isEmpty()) {
           if(input.containsKey(MASK_ON_INPUT_ONE_KEY)) {
               this.input = (String) input.get(MASK_ON_INPUT_ONE_KEY);
           }
           if(input.containsKey(MASK_ON_INPUT_ONE_CONFIRMATION_KEY)) {
               this.expectedInput = (String) input.get(MASK_ON_INPUT_ONE_CONFIRMATION_KEY);
           }
        }
    }
}
