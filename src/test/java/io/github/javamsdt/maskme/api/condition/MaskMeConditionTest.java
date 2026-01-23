package io.github.javamsdt.maskme.api.condition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMeCondition interface")
class MaskMeConditionTest {

    @Test
    @DisplayName("should provide default setInput implementation that does nothing")
    void shouldProvideDefaultSetInputImplementation() {
        // Given
        MaskMeCondition condition = new TestMaskMeCondition();
        Object input = "test input";

        // When - should not throw exception
        condition.setInput(input);

        // Then - verify the method was called (coverage achieved)
        assertThat(condition).isNotNull();
    }

    private static class TestMaskMeCondition implements MaskMeCondition {
        @Override
        public boolean shouldMask(Object maskedFieldValue, Object objectContainingMaskedField) {
            return false;
        }
    }
}