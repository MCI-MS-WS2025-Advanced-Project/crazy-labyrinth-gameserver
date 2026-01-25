package mci.dibse.crazylabyrinth.gameserver.presentation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validator implementation for {@link SafeString} annotation.
 * <p>
 * This validator ensures that strings are safe from various injection attacks by:
 * - Rejecting control characters (ASCII 0-31 and 127)
 * - Rejecting HTML/JavaScript special characters (&lt;, &gt;, &amp;, &quot;, &#39;, &#96;)
 * - Rejecting potential SQL injection characters (;, --, /*, *)
 * - Allowing only whitelisted characters based on configuration
 * </p>
 * <p>
 * This is a presentation-layer concern and does not belong in the domain.
 * It provides defense-in-depth alongside Jakarta Validation constraints.
 * </p>
 */
public class SafeStringValidator implements ConstraintValidator<SafeString, String> {

    private static final Pattern CONTROL_CHARACTERS = Pattern.compile("[\\x00-\\x1F\\x7F]");
    private static final Pattern HTML_SPECIAL_CHARS = Pattern.compile("[<>&\"'`]");
    private static final Pattern SQL_INJECTION_CHARS = Pattern.compile("[;]|--|/\\*|\\*/");

    private boolean allowSpaces;
    private boolean allowHyphenUnderscore;
    private boolean allowPunctuation;

    @Override
    public void initialize(SafeString constraintAnnotation) {
        this.allowSpaces = constraintAnnotation.allowSpaces();
        this.allowHyphenUnderscore = constraintAnnotation.allowHyphenUnderscore();
        this.allowPunctuation = constraintAnnotation.allowPunctuation();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // @NotNull should handle null checks
        }

        // Check for control characters
        if (CONTROL_CHARACTERS.matcher(value).find()) {
            return false;
        }

        // Check for HTML/JavaScript special characters
        if (HTML_SPECIAL_CHARS.matcher(value).find()) {
            return false;
        }

        // Check for SQL injection patterns
        if (SQL_INJECTION_CHARS.matcher(value).find()) {
            return false;
        }

        // Build allowed characters pattern
        StringBuilder patternBuilder = new StringBuilder("^[a-zA-Z0-9");
        if (allowSpaces) {
            patternBuilder.append(" ");
        }
        if (allowHyphenUnderscore) {
            patternBuilder.append("\\-_");
        }
        if (allowPunctuation) {
            patternBuilder.append(".,!?\\-_");
        }
        patternBuilder.append("]+$");

        Pattern allowedCharsPattern = Pattern.compile(patternBuilder.toString());

        return allowedCharsPattern.matcher(value).matches();
    }
}

