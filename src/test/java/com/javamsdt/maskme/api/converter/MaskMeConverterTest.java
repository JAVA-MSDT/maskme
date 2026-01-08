package com.javamsdt.maskme.api.converter;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MaskMeConverterTest {

    @Test
    void testDefaultPriority() {
        MaskMeConverter converter = new MaskMeConverter() {
            @Override
            public boolean canConvert(Class<?> type) {
                return false;
            }

            @Override
            public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {
                return null;
            }
        };
        
        assertThat(converter.priority()).isEqualTo(0);
    }
}