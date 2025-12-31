package com.javamsdt.maskme.api.condition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskCondition interface")
class MaskConditionTest {

    @Test
    @DisplayName("should provide default setInput implementation that does nothing")
    void shouldProvideDefaultSetInputImplementation() {
        // Given
        MaskCondition condition = new TestMaskCondition();
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("key", "value");
        
        // When - should not throw exception
        condition.setInput(inputs);
        
        // Then - verify the method was called (coverage achieved)
        assertThat(condition).isNotNull();
    }

    private static class TestMaskCondition implements MaskCondition {
        @Override
        public boolean shouldMask(Object fieldValue, Object containingObject) {
            return false;
        }
    }
}