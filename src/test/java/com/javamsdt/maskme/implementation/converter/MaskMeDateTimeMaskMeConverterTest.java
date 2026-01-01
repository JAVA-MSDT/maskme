package com.javamsdt.maskme.implementation.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("MaskMeDateTimeMaskMeConverter Tests")
class MaskMeDateTimeMaskMeConverterTest {

    private MaskMeDateTimeMaskMeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MaskMeDateTimeMaskMeConverter();
    }

    @Nested
    @DisplayName("canConvert method")
    class CanConvertMethod {

        @Test
        @DisplayName("should return true for all supported temporal types")
        void shouldReturnTrueForAllSupportedTemporalTypes() {
            assertThat(converter.canConvert(LocalDate.class)).isTrue();
            assertThat(converter.canConvert(LocalDateTime.class)).isTrue();
            assertThat(converter.canConvert(LocalTime.class)).isTrue();
            assertThat(converter.canConvert(Instant.class)).isTrue();
            assertThat(converter.canConvert(ZonedDateTime.class)).isTrue();
            assertThat(converter.canConvert(OffsetDateTime.class)).isTrue();
            assertThat(converter.canConvert(Year.class)).isTrue();
            assertThat(converter.canConvert(YearMonth.class)).isTrue();
            assertThat(converter.canConvert(MonthDay.class)).isTrue();
            assertThat(converter.canConvert(java.util.Date.class)).isTrue();
            assertThat(converter.canConvert(java.sql.Date.class)).isTrue();
            assertThat(converter.canConvert(java.sql.Timestamp.class)).isTrue();
            assertThat(converter.canConvert(java.sql.Time.class)).isTrue();
        }

        @Test
        @DisplayName("should return false for non-temporal types")
        void shouldReturnFalseForNonTemporalTypes() {
            assertThat(converter.canConvert(String.class)).isFalse();
            assertThat(converter.canConvert(Integer.class)).isFalse();
            assertThat(converter.canConvert(Object.class)).isFalse();
        }

        @Test
        @DisplayName("should throw NPE for null type")
        void shouldThrowNpeForNullType() {
            assertThatThrownBy(() -> converter.canConvert(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("LocalDate conversion")
    class LocalDateConversion {

        @Test
        @DisplayName("should convert ISO date format")
        void shouldConvertIsoDateFormat() {
            Object result = converter.convert("2023-12-25", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(2023, 12, 25));
        }

        @Test
        @DisplayName("should convert DD/MM/YYYY format")
        void shouldConvertDdMmYyyyFormat() {
            Object result = converter.convert("25/12/2023", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(2023, 12, 25));
        }

        @Test
        @DisplayName("should convert MM/DD/YYYY format")
        void shouldConvertMmDdYyyyFormat() {
            Object result = converter.convert("12/25/2023", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(2023, 12, 25));
        }

        @Test
        @DisplayName("should return default date for invalid format")
        void shouldReturnDefaultDateForInvalidFormat() {
            Object result = converter.convert("invalid-date", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(1900, 1, 1));
        }

        @Test
        @DisplayName("should return default date for empty value")
        void shouldReturnDefaultDateForEmptyValue() {
            Object result = converter.convert("", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(1900, 1, 1));
        }
    }

    @Nested
    @DisplayName("LocalDateTime conversion")
    class LocalDateTimeConversion {

        @Test
        @DisplayName("should convert ISO datetime format")
        void shouldConvertIsoDatetimeFormat() {
            Object result = converter.convert("2023-12-25T10:30:00", LocalDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDateTime.of(2023, 12, 25, 10, 30, 0));
        }

        @Test
        @DisplayName("should convert space-separated datetime format")
        void shouldConvertSpaceSeparatedDatetimeFormat() {
            Object result = converter.convert("2023-12-25 10:30:00", LocalDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDateTime.of(2023, 12, 25, 10, 30, 0));
        }

        @Test
        @DisplayName("should return default datetime for invalid format")
        void shouldReturnDefaultDatetimeForInvalidFormat() {
            Object result = converter.convert("invalid-datetime", LocalDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDateTime.of(1900, 1, 1, 0, 0, 0));
        }
    }

    @Nested
    @DisplayName("LocalTime conversion")
    class LocalTimeConversion {

        @Test
        @DisplayName("should convert ISO time format")
        void shouldConvertIsoTimeFormat() {
            Object result = converter.convert("10:30:00", LocalTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalTime.of(10, 30, 0));
        }

        @Test
        @DisplayName("should convert time with milliseconds")
        void shouldConvertTimeWithMilliseconds() {
            Object result = converter.convert("10:30:00.123", LocalTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalTime.of(10, 30, 0, 123000000));
        }

        @Test
        @DisplayName("should return minimum time for invalid format")
        void shouldReturnMinimumTimeForInvalidFormat() {
            Object result = converter.convert("invalid-time", LocalTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalTime.MIN);
        }
    }

    @Nested
    @DisplayName("Instant conversion")
    class InstantConversion {

        @Test
        @DisplayName("should convert ISO instant format")
        void shouldConvertIsoInstantFormat() {
            Object result = converter.convert("2023-12-25T10:30:00Z", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Instant.parse("2023-12-25T10:30:00Z"));
        }

        @Test
        @DisplayName("should convert epoch seconds")
        void shouldConvertEpochSeconds() {
            Object result = converter.convert("1703505000", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Instant.ofEpochSecond(1703505000L));
        }

        @Test
        @DisplayName("should convert epoch milliseconds")
        void shouldConvertEpochMilliseconds() {
            Object result = converter.convert("1703505000000", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Instant.ofEpochMilli(1703505000000L));
        }

        @Test
        @DisplayName("should return default instant for invalid format")
        void shouldReturnDefaultInstantForInvalidFormat() {
            Object result = converter.convert("invalid-instant", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT);
        }
    }

    @Nested
    @DisplayName("Year conversion")
    class YearConversion {

        @Test
        @DisplayName("should convert year string")
        void shouldConvertYearString() {
            Object result = converter.convert("2023", Year.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Year.of(2023));
        }

        @Test
        @DisplayName("should convert integer string to year")
        void shouldConvertIntegerStringToYear() {
            Object result = converter.convert("1995", Year.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Year.of(1995));
        }

        @Test
        @DisplayName("should return default year for invalid format")
        void shouldReturnDefaultYearForInvalidFormat() {
            Object result = converter.convert("invalid-year", Year.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Year.of(571));
        }
    }

    @Nested
    @DisplayName("YearMonth conversion")
    class YearMonthConversion {

        @Test
        @DisplayName("should convert year-month format")
        void shouldConvertYearMonthFormat() {
            Object result = converter.convert("2023-12", YearMonth.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(YearMonth.of(2023, 12));
        }

        @Test
        @DisplayName("should return default year-month for invalid format")
        void shouldReturnDefaultYearMonthForInvalidFormat() {
            Object result = converter.convert("invalid-year-month", YearMonth.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(YearMonth.of(571, 4));
        }
    }

    @Nested
    @DisplayName("MonthDay conversion")
    class MonthDayConversion {

        @Test
        @DisplayName("should convert month-day format")
        void shouldConvertMonthDayFormat() {
            Object result = converter.convert("12-25", MonthDay.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(MonthDay.of(12, 25));
        }

        @Test
        @DisplayName("should return default month-day for invalid format")
        void shouldReturnDefaultMonthDayForInvalidFormat() {
            Object result = converter.convert("invalid-month-day", MonthDay.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(MonthDay.of(1, 1));
        }
    }

    @Nested
    @DisplayName("ZonedDateTime conversion")
    class ZonedDateTimeConversion {

        @Test
        @DisplayName("should convert ISO zoned datetime format")
        void shouldConvertIsoZonedDatetimeFormat() {
            String value = "2023-12-25T10:30:00+01:00[Europe/Paris]";
            Object result = converter.convert(value, ZonedDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(ZonedDateTime.parse(value));
        }

        @Test
        @DisplayName("should return default zoned datetime for invalid format")
        void shouldReturnDefaultZonedDatetimeForInvalidFormat() {
            Object result = converter.convert("invalid-zoned", ZonedDateTime.class, null, new Object(), "field");
            
            ZonedDateTime expected = ZonedDateTime.ofInstant(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT, ZoneId.systemDefault());
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("OffsetDateTime conversion")
    class OffsetDateTimeConversion {

        @Test
        @DisplayName("should convert ISO offset datetime format")
        void shouldConvertIsoOffsetDatetimeFormat() {
            String value = "2023-12-25T10:30:00+01:00";
            Object result = converter.convert(value, OffsetDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(OffsetDateTime.parse(value));
        }

        @Test
        @DisplayName("should return default offset datetime for invalid format")
        void shouldReturnDefaultOffsetDatetimeForInvalidFormat() {
            Object result = converter.convert("invalid-offset", OffsetDateTime.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(OffsetDateTime.parse("1900-01-01T00:00:00+00:00"));
        }
    }

    @Nested
    @DisplayName("java.util.Date conversion")
    class UtilDateConversion {

        @Test
        @DisplayName("should convert ISO instant to util Date")
        void shouldConvertIsoInstantToUtilDate() {
            Object result = converter.convert("2023-12-25T10:30:00Z", java.util.Date.class, null, new Object(), "field");
            
            Date expected = Date.from(Instant.parse("2023-12-25T10:30:00Z"));
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should convert epoch milliseconds to util Date")
        void shouldConvertEpochMillisecondsToUtilDate() {
            Object result = converter.convert("1703505000000", java.util.Date.class, null, new Object(), "field");
            
            Date expected = new Date(1703505000000L);
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should return default util Date for invalid format")
        void shouldReturnDefaultUtilDateForInvalidFormat() {
            Object result = converter.convert("invalid-date", java.util.Date.class, null, new Object(), "field");
            
            Date expected = Date.from(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT);
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("java.sql.Date conversion")
    class SqlDateConversion {

        @Test
        @DisplayName("should convert ISO date to sql Date")
        void shouldConvertIsoDateToSqlDate() {
            Object result = converter.convert("2023-12-25", java.sql.Date.class, null, new Object(), "field");
            
            java.sql.Date expected = java.sql.Date.valueOf(LocalDate.of(2023, 12, 25));
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should return default sql Date for invalid format")
        void shouldReturnDefaultSqlDateForInvalidFormat() {
            Object result = converter.convert("invalid-date", java.sql.Date.class, null, new Object(), "field");
            
            java.sql.Date expected = java.sql.Date.valueOf(LocalDate.of(1900, 1, 1));
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("java.sql.Timestamp conversion")
    class SqlTimestampConversion {

        @Test
        @DisplayName("should convert ISO instant to sql Timestamp")
        void shouldConvertIsoInstantToSqlTimestamp() {
            Object result = converter.convert("2023-12-25T10:30:00Z", java.sql.Timestamp.class, null, new Object(), "field");
            
            Timestamp expected = Timestamp.from(Instant.parse("2023-12-25T10:30:00Z"));
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should convert epoch milliseconds to sql Timestamp")
        void shouldConvertEpochMillisecondsToSqlTimestamp() {
            Object result = converter.convert("1703505000000", java.sql.Timestamp.class, null, new Object(), "field");
            
            Timestamp expected = new Timestamp(1703505000000L);
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should return default sql Timestamp for invalid format")
        void shouldReturnDefaultSqlTimestampForInvalidFormat() {
            Object result = converter.convert("invalid-timestamp", java.sql.Timestamp.class, null, new Object(), "field");
            
            Timestamp expected = Timestamp.from(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT);
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("java.sql.Time conversion")
    class SqlTimeConversion {

        @Test
        @DisplayName("should convert ISO time to sql Time")
        void shouldConvertIsoTimeToSqlTime() {
            Object result = converter.convert("10:30:00", java.sql.Time.class, null, new Object(), "field");
            
            Time expected = Time.valueOf(LocalTime.of(10, 30, 0));
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("should return default sql Time for invalid format")
        void shouldReturnDefaultSqlTimeForInvalidFormat() {
            Object result = converter.convert("invalid-time", java.sql.Time.class, null, new Object(), "field");
            
            Time expected = Time.valueOf(LocalTime.MIN);
            assertThat(result).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("Edge cases and error handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should return null for unsupported type")
        void shouldReturnNullForUnsupportedType() {
            Object result = converter.convert("2023-12-25", String.class, null, new Object(), "field");
            
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should handle empty string values")
        void shouldHandleEmptyStringValues() {
            Object localDateResult = converter.convert("", LocalDate.class, null, new Object(), "field");
            Object instantResult = converter.convert("", Instant.class, null, new Object(), "field");
            Object yearResult = converter.convert("", Year.class, null, new Object(), "field");
            
            assertThat(localDateResult).isEqualTo(LocalDate.of(1900, 1, 1));
            assertThat(instantResult).isEqualTo(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT);
            assertThat(yearResult).isEqualTo(Year.of(571));
        }

        @Test
        @DisplayName("should handle whitespace values")
        void shouldHandleWhitespaceValues() {
            Object result = converter.convert("   ", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(1900, 1, 1));
        }

        @Test
        @DisplayName("should handle malformed epoch timestamps")
        void shouldHandleMalformedEpochTimestamps() {
            Object instantResult = converter.convert("not-a-number", Instant.class, null, new Object(), "field");
            Object utilDateResult = converter.convert("not-a-number", java.util.Date.class, null, new Object(), "field");
            
            assertThat(instantResult).isEqualTo(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT);
            assertThat(utilDateResult).isEqualTo(Date.from(MaskMeDateTimeMaskMeConverter.INSTANT_DEFAULT));
        }

        @Test
        @DisplayName("should handle very large epoch values")
        void shouldHandleVeryLargeEpochValues() {
            Object result = converter.convert("999999999999999", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Instant.ofEpochMilli(999999999999999L));
        }

        @Test
        @DisplayName("should handle negative epoch values")
        void shouldHandleNegativeEpochValues() {
            Object result = converter.convert("-1000", Instant.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(Instant.ofEpochSecond(-1000L));
        }

        @Test
        @DisplayName("should handle exception during conversion")
        void shouldHandleExceptionDuringConversion() {
            Object result = converter.convert("2023-13-45", LocalDate.class, null, new Object(), "field");
            
            assertThat(result).isEqualTo(LocalDate.of(1900, 1, 1));
        }

        @Test
        @DisplayName("should return null for null input values")
        void shouldReturnNullForNullInputValues() {
            // Test that null inputs return null due to exception handling
            assertThat(converter.convert(null, LocalDate.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, LocalDateTime.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, LocalTime.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, Instant.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, Year.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, YearMonth.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, MonthDay.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, ZonedDateTime.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, OffsetDateTime.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, java.util.Date.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, java.sql.Date.class, null, new Object(), "field")).isNull();
            assertThat(converter.convert(null, java.sql.Time.class, null, new Object(), "field")).isNull();
        }
    }

    @Nested
    @DisplayName("getPriority method")
    class GetPriorityMethod {

        @Test
        @DisplayName("should return default priority of 0")
        void shouldReturnDefaultPriorityOfZero() {
            int priority = converter.getPriority();
            
            assertThat(priority).isEqualTo(0);
        }
    }
}