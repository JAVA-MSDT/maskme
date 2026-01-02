/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.MaskMeConverter;
import com.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 * MaskMeConverter for all temporal types including modern java. Time and legacy java.util.Date.
 * Supports multiple date/time formats with flexible parsing strategies
 * for common date representations.
 *
 * <p>Supported types:
 * - Modern java.time: LocalDate, LocalDateTime, LocalTime, Instant, etc.
 * - Legacy types: java.util.Date, java.sql.Date, java.sql.Timestamp
 * - Partial dates: Year, YearMonth, MonthDay
 *
 * <p>Supported formats:
 * - ISO formats: "2023-12-25", "2023-12-25T10:30:00"
 * - Common formats: "25/12/2023", "12/25/2023"
 * - Epoch timestamps: "1703505000" (seconds), "1703505000000" (millis)
 *
 * <p>Use cases:
 * - Convert "1900-01-01" to LocalDate for birthdate masking
 * - Parse various date formats from maskme values
 * - Handle legacy database date types
 * - Support international date format variations
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
public class MaskMeDateTimeMaskMeConverter implements MaskMeConverter {

    public static final Instant INSTANT_DEFAULT = Instant.parse("1900-01-01T00:00:00.00Z");

    private static final Set<Class<?>> SUPPORTED_TYPES = Set.of(
            LocalDate.class, LocalDateTime.class, LocalTime.class,
            Instant.class, ZonedDateTime.class, OffsetDateTime.class,
            Year.class, YearMonth.class, MonthDay.class,
            java.util.Date.class, java.sql.Date.class,
            java.sql.Timestamp.class, java.sql.Time.class
    );

    public static final DateTimeFormatter[] DATE_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy")
    };

    public static final DateTimeFormatter[] DATE_TIME_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ISO_INSTANT,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    };

    @Override
    public boolean canConvert(Class<?> type) {
        return SUPPORTED_TYPES.contains(type);
    }

    @Override
    public Object convert(String value, Class<?> targetType, Object originalValue, Object containingObject, String fieldName) {

        value = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);

        try {
            return switch (targetType.getName()) {
                case "java.time.LocalDate" -> handleLocalDate(value);
                case "java.time.LocalDateTime" -> handleLocalDateTime(value);
                case "java.time.LocalTime" -> handleLocalTime(value);
                case "java.time.Instant" -> handleInstant(value);
                case "java.time.ZonedDateTime" -> handleZonedDateTime(value);
                case "java.time.OffsetDateTime" -> handleOffsetDateTime(value);
                case "java.time.Year" -> handleYear(value);
                case "java.time.YearMonth" -> handleYearMonth(value);
                case "java.time.MonthDay" -> handleMonthDay(value);
                case "java.util.Date" -> handleUtilDate(value);
                case "java.sql.Date" -> handleSqlDate(value);
                case "java.sql.Timestamp" -> handleSqlTimestamp(value);
                case "java.sql.Time" -> handleSqlTime(value);
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Converts string to MonthDay with fallback to January 1st.
     *
     * @param value string in MM-dd format
     * @return parsed MonthDay or MonthDay.of(1, 1) if parsing fails
     */
    private MonthDay handleMonthDay(String value) {
        try {
            return MonthDay.parse(value, DateTimeFormatter.ofPattern("MM-dd"));
        } catch (DateTimeParseException e) {
            return MonthDay.of(1, 1);
        }
    }

    /**
     * Converts string to YearMonth with fallback to April 571.
     *
     * @param value string in yyyy-MM format
     * @return parsed YearMonth or YearMonth.of(571, 4) if parsing fails
     */
    private YearMonth handleYearMonth(String value) {
        try {
            return YearMonth.parse(value, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (DateTimeParseException e) {
            return YearMonth.of(571, 4);
        }
    }

    /**
     * Converts string to OffsetDateTime with fallback to 1900-01-01T00:00:00+00:00.
     *
     * @param value string in ISO offset date-time format
     * @return parsed OffsetDateTime or default if parsing fails
     */
    private OffsetDateTime handleOffsetDateTime(String value) {
        try {
            return OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (DateTimeParseException e) {
            return OffsetDateTime.parse("1900-01-01T00:00:00+00:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
    }

    /**
     * Converts string to ZonedDateTime with fallback to 1900-01-01 in system timezone.
     *
     * @param value string in ISO zoned date-time format
     * @return parsed ZonedDateTime or default if parsing fails
     */
    private ZonedDateTime handleZonedDateTime(String value) {
        try {
            return ZonedDateTime.parse(value, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        } catch (DateTimeParseException e) {
            return ZonedDateTime.ofInstant(INSTANT_DEFAULT, ZoneId.systemDefault());
        }
    }

    /**
     * Converts string to LocalTime with fallback to LocalTime.MIN.
     *
     * @param value string in ISO local time format
     * @return parsed LocalTime or LocalTime.MIN if parsing fails
     */
    private LocalTime handleLocalTime(String value) {
        try {
            return LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
        } catch (DateTimeParseException e) {
            return LocalTime.MIN;
        }
    }

    /**
     * Converts string to SQL Date with fallback to 1900-01-01.
     *
     * @param value string date representation
     * @return SQL Date or default if parsing fails
     */
    private java.sql.Date handleSqlDate(String value) {
        LocalDate localDate = handleLocalDate(value);
        return java.sql.Date.valueOf(Objects
                .requireNonNullElseGet(localDate,
                        () -> LocalDate.parse("1900-01-01", DateTimeFormatter.ISO_LOCAL_DATE)));
    }

    /**
     * Converts string to SQL Time with fallback to LocalTime.MIN.
     *
     * @param value string in ISO local time format
     * @return SQL Time or default if parsing fails
     */
    private java.sql.Time handleSqlTime(String value) {
        try {
            LocalTime localTime = LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
            return java.sql.Time.valueOf(localTime);
        } catch (DateTimeParseException e) {
            return java.sql.Time.valueOf(LocalTime.MIN);
        }
    }

    /**
     * Converts string to LocalDate using multiple format attempts.
     * Tries various date formats before falling back to 1900-01-01.
     *
     * @param value string date representation
     * @return parsed LocalDate or LocalDate.of(1900, 1, 1) if all formats fail
     */
    private LocalDate handleLocalDate(String value) {
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        return LocalDate.of(1900, 1, 1);
    }

    /**
     * Converts string to LocalDateTime using multiple format attempts.
     * Tries various datetime formats before falling back to 1900-01-01T00:00:00.
     *
     * @param value string datetime representation
     * @return parsed LocalDateTime or default if all formats fail
     */
    private LocalDateTime handleLocalDateTime(String value) {
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        return LocalDateTime.parse("1900-01-01T00:00:00", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /**
     * Converts string to Instant with support for ISO format and epoch timestamps.
     * Handles both epoch seconds and milliseconds based on string length.
     *
     * @param value string instant representation or epoch timestamp
     * @return parsed Instant or INSTANT_DEFAULT if parsing fails
     */
    private Instant handleInstant(String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            try {
                long epoch = Long.parseLong(value);
                return value.length() <= 10 ?
                        Instant.ofEpochSecond(epoch) :
                        Instant.ofEpochMilli(epoch);
            } catch (NumberFormatException ex) {
                return INSTANT_DEFAULT;
            }
        }
    }

    /**
     * Converts string to Year with fallback to year 571.
     *
     * @param value string year representation
     * @return parsed Year or Year.of(571) if parsing fails
     */
    private Year handleYear(String value) {
        try {
            return Year.parse(value);
        } catch (DateTimeParseException e) {
            try {
                return Year.of(Integer.parseInt(value));
            } catch (NumberFormatException ex) {
                return Year.of(Integer.parseInt("571"));
            }
        }
    }

    /**
     * Converts string to java.util.Date with support for ISO format and epoch timestamps.
     *
     * @param value string date representation or epoch timestamp
     * @return parsed Date or default if parsing fails
     */
    private java.util.Date handleUtilDate(String value) {
        try {
            Instant instant = Instant.parse(value);
            return java.util.Date.from(instant);
        } catch (DateTimeParseException e) {
            try {
                long epoch = Long.parseLong(value);
                return new java.util.Date(epoch);
            } catch (NumberFormatException ex) {
                return Date.from(INSTANT_DEFAULT);
            }
        }
    }

    /**
     * Converts string to SQL Timestamp with support for ISO format and epoch timestamps.
     *
     * @param value string timestamp representation or epoch timestamp
     * @return parsed Timestamp or default if parsing fails
     */
    private java.sql.Timestamp handleSqlTimestamp(String value) {
        try {
            Instant instant = Instant.parse(value);
            return java.sql.Timestamp.from(instant);
        } catch (Exception e) {
            try {
                long epoch = Long.parseLong(value);
                return new java.sql.Timestamp(epoch);
            } catch (NumberFormatException ex) {
                return Timestamp.from(INSTANT_DEFAULT);
            }
        }
    }
}