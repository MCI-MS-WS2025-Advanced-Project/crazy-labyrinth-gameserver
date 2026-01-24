package mci.dibse.crazylabyrinth.gameserver.presentation.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Custom validation annotation to ensure strings are safe from injection attacks.
 * <p>
 * This annotation validates that strings:
 * - Contain only safe characters (alphanumeric, spaces, common punctuation)
 * - Do not contain control characters
 * - Do not contain HTML/JavaScript special characters
 * - Are within reasonable length limits
 * </p>
 * <p>
 * This is part of the presentation layer's defense against XSS and injection attacks.
 * </p>
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SafeStringValidator.class)
@Documented
public @interface SafeString {

    String message() default "String contains unsafe characters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Whether to allow spaces in the string.
     */
    boolean allowSpaces() default true;

    /**
     * Whether to allow hyphens and underscores (commonly used in usernames).
     */
    boolean allowHyphenUnderscore() default false;

    /**
     * Whether to allow basic punctuation (.,!?-_).
     */
    boolean allowPunctuation() default false;
}

