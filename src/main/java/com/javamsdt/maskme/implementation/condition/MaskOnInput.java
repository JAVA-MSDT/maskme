/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.condition;

import com.javamsdt.maskme.api.condition.MaskCondition;

import java.util.Map;


public class MaskOnInput implements MaskCondition {

    public static final String MASK_ON_INPUT_ONE_KEY = "inputOne";
    public static final String MASK_ON_INPUT_ONE_CONFIRMATION_KEY = "inputOneConfirmation";
    private String input;
    private String expectedInput;

    @Override
    public boolean shouldMask(Object fieldValue, Object containingObject) {
        return input != null && input.equalsIgnoreCase(expectedInput);
    }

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
