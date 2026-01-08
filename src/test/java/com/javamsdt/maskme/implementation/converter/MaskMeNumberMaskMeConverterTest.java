package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMeNumberMaskMeConverter Tests")
class MaskMeNumberMaskMeConverterTest {

    private final MaskMeNumberMaskMeConverter converter = new MaskMeNumberMaskMeConverter();

    @BeforeEach
    void setUp() {
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should return true for numeric types")
        void shouldReturnTrueForNumericTypes() {
            // Given & When & Then
            assertThat(converter.canConvert(Integer.class)).isTrue();
            assertThat(converter.canConvert(int.class)).isTrue();
            assertThat(converter.canConvert(Long.class)).isTrue();
            assertThat(converter.canConvert(BigDecimal.class)).isTrue();
            assertThat(converter.canConvert(Double.class)).isTrue();
        }

        @Test
        @DisplayName("should return false for non-numeric types")
        void shouldReturnFalseForNonNumericTypes() {
            // Given & When & Then
            assertThat(converter.canConvert(String.class)).isFalse();
            assertThat(converter.canConvert(Boolean.class)).isFalse();
        }
    }

    @Nested
    @DisplayName("convert method")
    class ConvertMethod {

        @Test
        @DisplayName("should convert string to Integer")
        void shouldConvertStringToInteger() {
            // Given
            String value = "123";

            // When
            Object result = converter.convert(value, Integer.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(123);
        }

        @Test
        @DisplayName("should convert string to BigDecimal")
        void shouldConvertStringToBigDecimal() {
            // Given
            String value = "123.45";

            // When
            Object result = converter.convert(value, BigDecimal.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(new BigDecimal("123.45"));
        }


        @Test
        @DisplayName("should return zero for primitive int with invalid value")
        void shouldReturnZeroForPrimitiveIntWithInvalidValue() {
            // Given
            String value = "invalid";

            // When
            Object result = converter.convert(value, int.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(0);
        }

        @Test
        @DisplayName("should return 0 for Integer wrapper with invalid value")
        void shouldReturnZeroForIntegerWrapperWithInvalidValue() {
            // Given
            String value = "invalid";

            // When
            Object result = converter.convert(value, Integer.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(0);
        }

        @Test
        @DisplayName("should convert string to BigInteger")
        void shouldConvertStringToBigInteger() {
            // Given
            String value = "12345678901234567890";

            // When
            Object result = converter.convert(value, BigInteger.class, null, new Object(), "field");

            // Then
            assertThat(result).isEqualTo(new BigInteger("12345678901234567890"));
        }

        @Test
        @DisplayName("should convert string to primitive types")
        void shouldConvertStringToPrimitiveTypes() {
            // Given & When & Then
            assertThat(converter.convert("1", byte.class, null, new Object(), "field")).isEqualTo((byte) 1);
            assertThat(converter.convert("123", short.class, null, new Object(), "field")).isEqualTo((short) 123);
            assertThat(converter.convert("123", long.class, null, new Object(), "field")).isEqualTo(123L);
            assertThat(converter.convert("123.45", float.class, null, new Object(), "field")).isEqualTo(123.45f);
            assertThat(converter.convert("123.45", double.class, null, new Object(), "field")).isEqualTo(123.45d);
        }

        @Test
        @DisplayName("should return zero for all numeric types with invalid values")
        void shouldReturnZeroForAllNumericTypesWithInvalidValues() {
            String invalidValue = "invalid";
            
            // Primitive types
            assertThat(converter.convert(invalidValue, byte.class, null, new Object(), "field")).isEqualTo((byte) 0);
            assertThat(converter.convert(invalidValue, short.class, null, new Object(), "field")).isEqualTo((short) 0);
            assertThat(converter.convert(invalidValue, long.class, null, new Object(), "field")).isEqualTo(0L);
            assertThat(converter.convert(invalidValue, float.class, null, new Object(), "field")).isEqualTo(0.0f);
            assertThat(converter.convert(invalidValue, double.class, null, new Object(), "field")).isEqualTo(0.0d);
            
            // Wrapper types
            assertThat(converter.convert(invalidValue, Byte.class, null, new Object(), "field")).isEqualTo((byte) 0);
            assertThat(converter.convert(invalidValue, Short.class, null, new Object(), "field")).isEqualTo((short) 0);
            assertThat(converter.convert(invalidValue, Long.class, null, new Object(), "field")).isEqualTo(0L);
            assertThat(converter.convert(invalidValue, Float.class, null, new Object(), "field")).isEqualTo(0.0f);
            assertThat(converter.convert(invalidValue, Double.class, null, new Object(), "field")).isEqualTo(0.0d);
            
            // Big number types
            assertThat(converter.convert(invalidValue, BigInteger.class, null, new Object(), "field")).isEqualTo(BigInteger.ZERO);
            assertThat(converter.convert(invalidValue, BigDecimal.class, null, new Object(), "field")).isEqualTo(BigDecimal.ZERO);
        }
    }
}