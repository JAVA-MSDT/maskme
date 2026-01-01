package com.javamsdt.maskme;

import com.javamsdt.maskme.api.condition.MaskMeCondition;
import com.javamsdt.maskme.api.exception.MaskMeException;
import com.javamsdt.maskme.api.processor.MaskMeProcessor;

/**
 * Utility class for simplified masking operations with automatic processor management.
 * Uses ThreadLocal to ensure thread safety and automatic cleanup.
 */
public class MaskMeInitializer {
    
    private static final ThreadLocal<MaskMeProcessor> PROCESSOR = ThreadLocal.withInitial(MaskMeProcessor::new);
    
    /**
     * Masks an object with condition inputs specified as class-input pairs.
     * 
     * @param object the object to mask
     * @param conditionInputs pairs of [ConditionClass, input, ConditionClass, input, ...]
     * @return masked object
     * <p></p>
     * Usage:
     * UserDto masked = MaskMeInitializer.mask(userDto,
     *     MaskMeOnInput.class, "maskMe",
     *     MaskPhone.class, "YES");
     */
    @SuppressWarnings("unchecked")
    public static <T> T mask(T object, Object... conditionInputs) {
        if (conditionInputs.length % 2 != 0) {
            throw new MaskMeException("Condition inputs must be provided in pairs: [Class, input, Class, input, ...]");
        }
        
        MaskMeProcessor processor = PROCESSOR.get();
        
        try {
            // Set condition inputs in pairs
            for (int i = 0; i < conditionInputs.length; i += 2) {
                if (!(conditionInputs[i] instanceof Class<?>)) {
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
     * Masks an object without any condition inputs (only AlwaysMaskMeCondition will trigger).
     */
    public static <T> T mask(T object) {
        return PROCESSOR.get().process(object);
    }
    
    /**
     * Clears the ThreadLocal processor (optional cleanup happens automatically on the thread end).
     */
    public static void clearProcessor() {
        PROCESSOR.remove();
    }
}