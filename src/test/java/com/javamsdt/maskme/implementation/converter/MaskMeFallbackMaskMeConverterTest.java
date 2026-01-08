package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMeFallbackMaskMeConverter Tests")
class MaskMeFallbackMaskMeConverterTest {

    private final MaskMeFallbackMaskMeConverter converter = new MaskMeFallbackMaskMeConverter();

    @BeforeEach
    void setUp() {
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should always return true as fallback")
        void shouldAlwaysReturnTrueAsFallback() {
            // Given & When & Then
            assertThat(converter.canConvert(String.class)).isTrue();
            assertThat(converter.canConvert(Integer.class)).isTrue();
            assertThat(converter.canConvert(CustomType.class)).isTrue();
            assertThat(converter.canConvert(Object.class)).isTrue();
        }
    }

    @Nested
    @DisplayName("convert method")
    class ConvertMethod {

        @Test
        @DisplayName("should convert using string constructor")
        void shouldConvertUsingStringConstructor() {
            // Given
            String value = "123";

            // When
            Object result = converter.convert(value, StringBuilder.class, null, new Object(), "field");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isInstanceOf(StringBuilder.class);
            assertThat(result.toString()).isEqualTo("123");
        }

        @Test
        @DisplayName("should convert using default constructor when string constructor fails")
        void shouldConvertUsingDefaultConstructorWhenStringConstructorFails() {
            // Given
            String value = "test";

            // When
            Object result = converter.convert(value, CustomTypeWithDefaultConstructor.class, null, new Object(), "field");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isInstanceOf(CustomTypeWithDefaultConstructor.class);
        }

        @Test
        @DisplayName("should return null when both constructors fail")
        void shouldReturnNullWhenBothConstructorsFail() {
            // Given
            String value = "test";

            // When
            Object result = converter.convert(value, CustomTypeWithoutConstructors.class, null, new Object(), "field");

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should use setValue method when available")
        void shouldUseSetValueMethodWhenAvailable() {
            // Given
            String value = "test";

            // When
            Object result = converter.convert(value, CustomTypeWithSetValue.class, null, new Object(), "field");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isInstanceOf(CustomTypeWithSetValue.class);
            assertThat(((CustomTypeWithSetValue) result).getValue()).isEqualTo("test");
        }

        @Test
        @DisplayName("should return empty instance when setValue method not available")
        void shouldReturnEmptyInstanceWhenSetValueMethodNotAvailable() {
            // Given
            String value = "test";

            // When
            Object result = converter.convert(value, CustomTypeWithDefaultConstructor.class, null, new Object(), "field");

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isInstanceOf(CustomTypeWithDefaultConstructor.class);
        }
    }

    // Test helper classes
    private static class CustomType {
        // Custom type for testing
    }

    private static class CustomTypeWithDefaultConstructor {
        public CustomTypeWithDefaultConstructor() {
            // Default constructor
        }
    }

    private static class CustomTypeWithoutConstructors {
        private CustomTypeWithoutConstructors() {
            // Private constructor to prevent instantiation
        }
    }

    private static class CustomTypeWithSetValue {
        private String value;

        public CustomTypeWithSetValue() {
            // Default constructor
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}