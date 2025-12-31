/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;


import com.javamsdt.maskme.api.annotation.MaskMe;
import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

public class MaskMeStringConverter implements Converter {

    @Override
    public boolean canConvert(Class<?> type) {
        return type == String.class;
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {

         value = FieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);

        if (targetType == String.class) {
           return value.isBlank() ? MaskMe.DEFAULT_MASK_VALUE : value;
        }
        return null;
    }

}
