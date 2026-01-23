/**
 * Copyright (c) 2025: Ahmed Samy, All rights reserved.
 * LinkedIn: https://www.linkedin.com/in/java-msdt/
 * GitHub: https://github.com/JAVA-MSDT
 * Email: serenitydiver@hotmail.com
 */
package io.github.javamsdt.maskme.api.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to exclude special fields from masking.
 * Applied to fields or record components.
 *
 * <p>Use cases:
 * - Exclude custom fields such as objects coming from the outside of the java lang
 * - If used along with @MaskMe annotation that will override it.
 *
 * <p>Example usage:
 * <pre>{@code
 * @MaskMe(conditions = {AdminOnlyCondition.class}, maskValue = "***")
 * private String sensitiveData;
 *
 * @MaskMe(conditions = {RoleBasedCondition.class}, maskValue = "{name}")
 * private String email;
 * private String name;
 *
 * @ExcludeMaskMe // that will always applied first, override @MaskMe
 * @MaskMe(conditions = {AlwaysMaskMeCondition.class}, maskValue = "1900-01-01T00:00:00")
 * private LocalDateTime localDateTime;
 *
 * @MaskMe(conditions = {AlwaysMaskMeCondition.class})
 * private BigInteger bigInteger;
 *
 * @ExcludeMaskMe
 * private Object customObject; // this oibject is outside of the java lang
 * }</pre>
 *
 * @author Ahmed Samy Bakry Mahmoud
 * @since 1.0.0
 */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcludeMaskMe {

}
