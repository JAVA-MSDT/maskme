/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.examples;


import com.javamsdt.maskme.api.converter.Converter;

public class CustomStringConverter implements Converter {
    @Override
    public boolean canConvert(Class<?> type) {
        return type == String.class;
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {
        System.out.println("CustomStringConverter:: " + value + ", Field name: " + fieldName);
        return null;
    }

    @Override
    public int getPriority() {
        return 10;
    }
}
