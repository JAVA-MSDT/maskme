/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.implementation.converter;

import io.github.javamsdt.maskme.api.converter.MaskMeConverter;
import io.github.javamsdt.maskme.api.utils.MaskMeFieldAccessUtil;
import io.github.javamsdt.maskme.logging.MaskMeLogger;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 * MaskMeConverter for all temporal types, including modern java. Time and legacy java.util.Date.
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
public class MaskMeDateTimeConverter implements MaskMeConverter {

    private static final MaskMeLogger logger = MaskMeLogger.getLogger(MaskMeDateTimeConverter.class);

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
    public Object convert(String maskingValue, Class<?> targetFieldType, Object originalFieldValue, Object objectContainingMaskedField, String maskedFieldName) {

        maskingValue = MaskMeFieldAccessUtil.getMaskedValueFromAnotherFieldOrMaskedValue(maskingValue, objectContainingMaskedField);

        try {
            return switch (targetFieldType.getName()) {
                case "java.time.LocalDate" -> handleLocalDate(maskingValue);
                case "java.time.LocalDateTime" -> handleLocalDateTime(maskingValue);
                case "java.time.LocalTime" -> handleLocalTime(maskingValue);
                case "java.time.Instant" -> handleInstant(maskingValue);
                case "java.time.ZonedDateTime" -> handleZonedDateTime(maskingValue);
                case "java.time.OffsetDateTime" -> handleOffsetDateTime(maskingValue);
                case "java.time.Year" -> handleYear(maskingValue);
                case "java.time.YearMonth" -> handleYearMonth(maskingValue);
                case "java.time.MonthDay" -> handleMonthDay(maskingValue);
                case "java.util.Date" -> handleUtilDate(maskingValue);
                case "java.sql.Date" -> handleSqlDate(maskingValue);
                case "java.sql.Timestamp" -> handleSqlTimestamp(maskingValue);
                case "java.sql.Time" -> handleSqlTime(maskingValue);
                default -> null;
            };
        } catch (Exception e) {
            String finalValue = maskingValue;
            logger.debug(() -> "Date/time conversion failed for '" + finalValue + "': " + e.getMessage());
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
        logger.debug(() -> "Parsing MonthDay value: " + value);
        try {
            MonthDay result = MonthDay.parse(value, DateTimeFormatter.ofPattern("MM-dd"));
            logger.debug(() -> "MonthDay conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid MonthDay value '" + value + "', using 01-01: " + e.getMessage());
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
        logger.debug(() -> "Parsing YearMonth value: " + value);
        try {
            YearMonth result = YearMonth.parse(value, DateTimeFormatter.ofPattern("yyyy-MM"));
            logger.debug(() -> "YearMonth conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid YearMonth value '" + value + "', using 571-04: " + e.getMessage());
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
        logger.debug(() -> "Parsing OffsetDateTime value: " + value);
        try {
            OffsetDateTime result = OffsetDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            logger.debug(() -> "OffsetDateTime conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid OffsetDateTime value '" + value + "', using default: " + e.getMessage());
            return OffsetDateTime.parse("1900-01-01T00:00:00+00:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
    }

    /**
     * Converts string to ZonedDateTime with fallback to 1900-01-01 in the system timezone.
     *
     * @param value string in ISO zoned date-time format
     * @return parsed ZonedDateTime or default if parsing fails
     */
    private ZonedDateTime handleZonedDateTime(String value) {
        logger.debug(() -> "Parsing ZonedDateTime value: " + value);
        try {
            ZonedDateTime result = ZonedDateTime.parse(value, DateTimeFormatter.ISO_ZONED_DATE_TIME);
            logger.debug(() -> "ZonedDateTime conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid ZonedDateTime value '" + value + "', using default: " + e.getMessage());
            return ZonedDateTime.ofInstant(INSTANT_DEFAULT, ZoneId.systemDefault());
        }
    }

    /**
     * Converts string to LocalTime with fallback to LocalTime.MIN.
     *
     * @param value string in ISO local time format
     * @return parsed LocalTime or LocalTime. MIN if parsing fails
     */
    private LocalTime handleLocalTime(String value) {
        logger.debug(() -> "Parsing LocalTime value: " + value);
        try {
            LocalTime result = LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
            logger.debug(() -> "LocalTime conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid LocalTime value '" + value + "', using MIN: " + e.getMessage());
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
        logger.debug(() -> "Parsing SQL Date value: " + value);
        LocalDate localDate = handleLocalDate(value);
        java.sql.Date result = java.sql.Date.valueOf(Objects
                .requireNonNullElseGet(localDate,
                        () -> LocalDate.parse("1900-01-01", DateTimeFormatter.ISO_LOCAL_DATE)));
        logger.debug(() -> "SQL Date conversion result: " + result);
        return result;
    }

    /**
     * Converts string to SQL Time with fallback to LocalTime.MIN.
     *
     * @param value string in ISO local time format
     * @return SQL Time or default if parsing fails
     */
    private java.sql.Time handleSqlTime(String value) {
        logger.debug(() -> "Parsing SQL Time value: " + value);
        try {
            LocalTime localTime = LocalTime.parse(value, DateTimeFormatter.ISO_LOCAL_TIME);
            java.sql.Time result = java.sql.Time.valueOf(localTime);
            logger.debug(() -> "SQL Time conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Invalid SQL Time value '" + value + "', using MIN: " + e.getMessage());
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
        logger.debug(() -> "Parsing LocalDate value: " + value);
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                LocalDate result = LocalDate.parse(value, formatter);
                logger.debug(() -> "LocalDate conversion successful with formatter " + formatter + ": " + result);
                return result;
            } catch (DateTimeParseException ignored) {
                logger.debug(() -> "LocalDate parsing failed with formatter: " + formatter);
            }
        }
        logger.debug(() -> "All LocalDate formatters failed for '" + value + "', using default 1900-01-01");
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
        logger.debug(() -> "Parsing LocalDateTime value: " + value);
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                LocalDateTime result = LocalDateTime.parse(value, formatter);
                logger.debug(() -> "LocalDateTime conversion successful with formatter " + formatter + ": " + result);
                return result;
            } catch (DateTimeParseException ignored) {
                logger.debug(() -> "LocalDateTime parsing failed with formatter: " + formatter);
            }
        }
        logger.debug(() -> "All LocalDateTime formatters failed for '" + value + "', using default 1900-01-01T00:00:00");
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
        logger.debug(() -> "Parsing Instant value: " + value);
        try {
            Instant result = Instant.parse(value);
            logger.debug(() -> "Instant ISO parsing successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Instant ISO parsing failed, trying epoch: " + e.getMessage());
            try {
                long epoch = Long.parseLong(value);
                Instant result = value.length() <= 10 ?
                        Instant.ofEpochSecond(epoch) :
                        Instant.ofEpochMilli(epoch);
                logger.debug(() -> "Instant epoch conversion successful: " + result);
                return result;
            } catch (NumberFormatException ex) {
                logger.debug(() -> "Instant epoch parsing failed for '" + value + "', using default: " + ex.getMessage());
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
        logger.debug(() -> "Parsing Year value: " + value);
        try {
            Year result = Year.parse(value);
            logger.debug(() -> "Year direct parsing successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "Year direct parsing failed, trying integer: " + e.getMessage());
            try {
                Year result = Year.of(Integer.parseInt(value));
                logger.debug(() -> "Year integer conversion successful: " + result);
                return result;
            } catch (NumberFormatException ex) {
                logger.debug(() -> "Year integer parsing failed for '" + value + "', using 571: " + ex.getMessage());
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
        logger.debug(() -> "Parsing util.Date value: " + value);
        try {
            Instant instant = Instant.parse(value);
            java.util.Date result = java.util.Date.from(instant);
            logger.debug(() -> "util.Date ISO conversion successful: " + result);
            return result;
        } catch (DateTimeParseException e) {
            logger.debug(() -> "util.Date ISO parsing failed, trying epoch: " + e.getMessage());
            try {
                long epoch = Long.parseLong(value);
                java.util.Date result = new java.util.Date(epoch);
                logger.debug(() -> "util.Date epoch conversion successful: " + result);
                return result;
            } catch (NumberFormatException ex) {
                logger.debug(() -> "util.Date epoch parsing failed for '" + value + "', using default: " + ex.getMessage());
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
        logger.debug(() -> "Parsing SQL Timestamp value: " + value);
        try {
            Instant instant = Instant.parse(value);
            java.sql.Timestamp result = java.sql.Timestamp.from(instant);
            logger.debug(() -> "SQL Timestamp ISO conversion successful: " + result);
            return result;
        } catch (Exception e) {
            logger.debug(() -> "SQL Timestamp ISO parsing failed, trying epoch: " + e.getMessage());
            try {
                long epoch = Long.parseLong(value);
                java.sql.Timestamp result = new java.sql.Timestamp(epoch);
                logger.debug(() -> "SQL Timestamp epoch conversion successful: " + result);
                return result;
            } catch (NumberFormatException ex) {
                logger.debug(() -> "SQL Timestamp epoch parsing failed for '" + value + "', using default: " + ex.getMessage());
                return Timestamp.from(INSTANT_DEFAULT);
            }
        }
    }
}