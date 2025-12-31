/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package com.javamsdt.maskme.implementation.converter;

import com.javamsdt.maskme.api.converter.Converter;
import com.javamsdt.maskme.api.utils.FieldAccessUtil;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 * Converter for all temporal types including modern java. Time and legacy java.util.Date.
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
 * @author Ahmed Samy
 * @since 1.0.0
 */
public class MaskMeDateTimeConverter implements Converter {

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
        value = FieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(value, containingObject);
        System.out.println("Processed value:: " + value);
        if (value == null) {
            return null;
        }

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

    private MonthDay handleMonthDay(String value) {
        try {
            return MonthDay.parse(value, DateTimeFormatter.ofPattern("MM-dd"));
        } catch (DateTimeParseException e) {
            return MonthDay.of(1, 1);
        }
    }

    private YearMonth handleYearMonth(String value) {
        try {
            return YearMonth.parse(value, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (DateTimeParseException e) {
            return YearMonth.of(571, 4);
        }
    }

    private OffsetDateTime handleOffsetDateTime(String value) {
        try {
            return OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (DateTimeParseException e) {
            return OffsetDateTime.parse("1900-01-01T00:00:00+00:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
    }

    private ZonedDateTime handleZonedDateTime(String value) {
        try {
            return ZonedDateTime.parse(value, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        } catch (DateTimeParseException e) {
            return ZonedDateTime.ofInstant(INSTANT_DEFAULT, ZoneId.systemDefault());
        }
    }

    private LocalTime handleLocalTime(String value) {
        try {
            return LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
        } catch (DateTimeParseException e) {
            return LocalTime.MIN;
        }
    }

    private java.sql.Date handleSqlDate(String value) {
        LocalDate localDate = handleLocalDate(value);
        return java.sql.Date.valueOf(Objects
                .requireNonNullElseGet(localDate,
                        () -> LocalDate.parse("1900-01-01", DateTimeFormatter.ISO_LOCAL_DATE)));
    }

    private java.sql.Time handleSqlTime(String value) {
        try {
            LocalTime localTime = LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
            return java.sql.Time.valueOf(localTime);
        } catch (DateTimeParseException e) {
            return java.sql.Time.valueOf(LocalTime.MIN);
        }
    }


    private LocalDate handleLocalDate(String value) {
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (DateTimeParseException e) {
                return LocalDate.of(1900, 1, 1);
            }
        }
        return null;
    }

    private LocalDateTime handleLocalDateTime(String value) {
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException e) {
                return LocalDateTime.parse("1900-01-01T00:00:00", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
        }
        return null;
    }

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