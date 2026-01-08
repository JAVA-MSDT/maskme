package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.logging.MaskMeLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MaskMePrimitiveMaskMeConverter Tests")
class MaskMePrimitiveMaskMeConverterTest {

    private final MaskMePrimitiveMaskMeConverter converter = new MaskMePrimitiveMaskMeConverter();

    @BeforeEach
    void setUp() {
        MaskMeLogger.enable(Level.FINE);
    }

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should return true for Character types")
        void shouldReturnTrueForCharacterTypes() {
            // Given & When & Then
            assertThat(converter.canConvert(Character.class)).isTrue();
            assertThat(converter.canConvert(char.class)).isTrue();
        }

        @Test
        @DisplayName("should return true for Boolean types")
        void shouldReturnTrueForBooleanTypes() {
            // Given & When & Then
            assertThat(converter.canConvert(Boolean.class)).isTrue();
            assertThat(converter.canConvert(boolean.class)).isTrue();
        }

        @Test
        @DisplayName("should return false for unsupported types")
        void shouldReturnFalseForUnsupportedTypes() {
            // Given & When & Then
            assertThat(converter.canConvert(Integer.class)).isFalse();
            assertThat(converter.canConvert(Object.class)).isFalse();
        }
    }

    @Nested
    @DisplayName("convert method")
    class ConvertMethod {

        @Nested
        @DisplayName("Character conversion")
        class CharacterConversion {

            @Test
            @DisplayName("should convert string to Character")
            void shouldConvertStringToCharacter() {
                // Given
                String value = "A";

                // When
                Object result = converter.convert(value, Character.class, null, new Object(), "field");

                // Then
                assertThat(result).isEqualTo('A');
            }

            @Test
            @DisplayName("should return star char for empty string and Character type")
            void shouldReturnStarCharForEmptyStringAndCharacterType() {
                // Given
                String value = "";

                // When
                Object result = converter.convert(value, Character.class, null, new Object(), "field");

                // Then
                assertThat(result).isEqualTo('*');
            }
        }

        @Nested
        @DisplayName("Boolean conversion")
        class BooleanConversion {

            @Test
            @DisplayName("should convert true string to Boolean")
            void shouldConvertTrueStringToBoolean() {
                // Given & When & Then
                assertThat(converter.convert("true", Boolean.class, null, new Object(), "field")).isEqualTo(true);
                assertThat(converter.convert("TRUE", Boolean.class, null, new Object(), "field")).isEqualTo(true);
                assertThat(converter.convert("1", Boolean.class, null, new Object(), "field")).isEqualTo(true);
            }

            @Test
            @DisplayName("should convert false string to Boolean")
            void shouldConvertFalseStringToBoolean() {
                // Given & When & Then
                assertThat(converter.convert("false", Boolean.class, null, new Object(), "field")).isEqualTo(false);
                assertThat(converter.convert("FALSE", Boolean.class, null, new Object(), "field")).isEqualTo(false);
                assertThat(converter.convert("0", Boolean.class, null, new Object(), "field")).isEqualTo(false);
            }

            @Test
            @DisplayName("should return false for primitive boolean with invalid value")
            void shouldReturnFalseForPrimitiveBooleanWithInvalidValue() {
                // Given
                String value = "invalid";

                // When
                Object result = converter.convert(value, boolean.class, null, new Object(), "field");

                // Then
                assertThat(result).isEqualTo(false);
            }

            @Test
            @DisplayName("should return null for Boolean wrapper with invalid value")
            void shouldReturnNullForBooleanWrapperWithInvalidValue() {
                // Given
                String value = "invalid";

                // When
                Object result = converter.convert(value, Boolean.class, null, new Object(), "field");

                // Then
                assertThat(result).isNull();
            }

            @Test
            @DisplayName("should return false for primitive boolean with null value")
            void shouldReturnFalseForPrimitiveBooleanWithNullValue() {
                // Given
                // When
                Object result = converter.convert(null, boolean.class, null, new Object(), "field");

                // Then
                assertThat(result).isEqualTo(false);
            }

            @Test
            @DisplayName("should return null for Boolean wrapper with null value")
            void shouldReturnNullForBooleanWrapperWithNullValue() {
                // Given
                // When
                Object result = converter.convert(null, Boolean.class, null, new Object(), "field");

                // Then
                assertThat(result).isNull();
            }
        }
    }
}