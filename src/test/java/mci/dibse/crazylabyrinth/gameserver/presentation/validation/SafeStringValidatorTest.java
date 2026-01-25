package mci.dibse.crazylabyrinth.gameserver.presentation.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for SafeStringValidator.
 * Tests various injection attack vectors and edge cases.
 */
class SafeStringValidatorTest {

    private SafeStringValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new SafeStringValidator();
        // Use null context since the validator doesn't use it
        context = null;

        // Initialize with default settings (spaces allowed, no punctuation)
        SafeString annotation = mock(SafeString.class);
        org.mockito.Mockito.when(annotation.allowSpaces()).thenReturn(true);
        org.mockito.Mockito.when(annotation.allowPunctuation()).thenReturn(false);
        validator.initialize(annotation);
    }

    @Test
    void shouldAcceptValidUsername() {
        assertTrue(validator.isValid("Player123", context));
        assertTrue(validator.isValid("John Doe", context));
        assertTrue(validator.isValid("Alice", context));
    }

    @Test
    void shouldAcceptNull() {
        // @NotNull should handle null checks
        assertTrue(validator.isValid(null, context));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "<script>alert('xss')</script>",
        "Player<script>",
        "<b>Bold</b>",
        "Test & Test",
        "Quote\"Test",
        "Quote'Test",
        "Backtick`Test"
    })
    void shouldRejectXSSAttempts(String maliciousInput) {
        assertFalse(validator.isValid(maliciousInput, context),
            "Should reject XSS attempt: " + maliciousInput);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Player; DROP TABLE users;",
        "Player--comment",
        "Player/* comment */",
        "Test;Test"
    })
    void shouldRejectSQLInjectionAttempts(String maliciousInput) {
        assertFalse(validator.isValid(maliciousInput, context),
            "Should reject SQL injection attempt: " + maliciousInput);
    }

    @Test
    void shouldRejectControlCharacters() {
        assertFalse(validator.isValid("Player\u0000", context)); // NULL character
        assertFalse(validator.isValid("Player\n", context));     // Newline
        assertFalse(validator.isValid("Player\r", context));     // Carriage return
        assertFalse(validator.isValid("Player\t", context));     // Tab
        assertFalse(validator.isValid("Player\u007F", context)); // DEL character
    }

    @Test
    void shouldRejectUnicodeExploits() {
        assertFalse(validator.isValid("Player\u200B", context)); // Zero-width space
        assertFalse(validator.isValid("Player\u202E", context)); // Right-to-left override
        assertFalse(validator.isValid("Player\uFEFF", context)); // Zero-width no-break space
    }

    @Test
    void shouldAcceptSpacesWhenConfigured() {
        SafeString annotation = mock(SafeString.class);
        org.mockito.Mockito.when(annotation.allowSpaces()).thenReturn(true);
        org.mockito.Mockito.when(annotation.allowPunctuation()).thenReturn(false);

        validator = new SafeStringValidator();
        validator.initialize(annotation);

        assertTrue(validator.isValid("John Doe", context));
        assertTrue(validator.isValid("Player 123", context));
    }

    @Test
    void shouldRejectSpacesWhenNotConfigured() {
        SafeString annotation = mock(SafeString.class);
        org.mockito.Mockito.when(annotation.allowSpaces()).thenReturn(false);
        org.mockito.Mockito.when(annotation.allowPunctuation()).thenReturn(false);

        validator = new SafeStringValidator();
        validator.initialize(annotation);

        assertFalse(validator.isValid("John Doe", context));
        assertTrue(validator.isValid("JohnDoe", context));
    }

    @Test
    void shouldAcceptPunctuationWhenConfigured() {
        SafeString annotation = mock(SafeString.class);
        org.mockito.Mockito.when(annotation.allowSpaces()).thenReturn(true);
        org.mockito.Mockito.when(annotation.allowPunctuation()).thenReturn(true);

        validator = new SafeStringValidator();
        validator.initialize(annotation);

        assertTrue(validator.isValid("Hello, World!", context));
        assertTrue(validator.isValid("Player-123", context));
        assertTrue(validator.isValid("Name_Test", context));
    }
}

