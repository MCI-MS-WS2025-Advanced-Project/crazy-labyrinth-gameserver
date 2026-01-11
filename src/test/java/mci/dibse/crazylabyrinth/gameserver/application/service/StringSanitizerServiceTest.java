package mci.dibse.crazylabyrinth.gameserver.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StringSanitizerService.
 * Tests sanitization logic for various edge cases and attack vectors.
 */
class StringSanitizerServiceTest {

    private StringSanitizerService service;

    @BeforeEach
    void setUp() {
        service = new StringSanitizerService();
    }

    @Test
    void shouldSanitizeValidPlayerName() {
        assertEquals("Player123", service.sanitizePlayerName("Player123"));
        assertEquals("John Doe", service.sanitizePlayerName("John Doe"));
        assertEquals("Alice", service.sanitizePlayerName("Alice"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldReturnFallbackForInvalidInput(String input) {
        assertEquals("Player", service.sanitizePlayerName(input));
    }

    @Test
    void shouldRemoveSpecialCharacters() {
        assertEquals("PlayerTest", service.sanitizePlayerName("Player<Test>"));
        assertEquals("PlayerTest", service.sanitizePlayerName("Player&Test"));
        assertEquals("PlayerTest", service.sanitizePlayerName("Player\"Test"));
        assertEquals("PlayerTest", service.sanitizePlayerName("Player'Test"));
    }

    @Test
    void shouldNormalizeUnicode() {
        // Accented characters should be normalized to ASCII
        assertEquals("Cafe", service.sanitizePlayerName("Café"));
        assertEquals("Naeve", service.sanitizePlayerName("Naëve"));
        assertEquals("Jose", service.sanitizePlayerName("José"));
    }

    @Test
    void shouldNormalizeWhitespace() {
        assertEquals("John Doe", service.sanitizePlayerName("John   Doe"));
        assertEquals("Player Name", service.sanitizePlayerName("Player\t\nName"));
        assertEquals("Test", service.sanitizePlayerName("  Test  "));
    }

    @Test
    void shouldEnforceMaxLength() {
        String longName = "A".repeat(150);
        String sanitized = service.sanitizePlayerName(longName);

        assertTrue(sanitized.length() <= 100);
        assertEquals(100, sanitized.length());
    }

    @Test
    void shouldRemoveControlCharacters() {
        assertEquals("Player", service.sanitizePlayerName("Player\u0000"));
        assertEquals("Player", service.sanitizePlayerName("Player\n"));
        assertEquals("Player", service.sanitizePlayerName("Player\r"));
        assertEquals("Player", service.sanitizePlayerName("Player\t"));
    }

    @Test
    void shouldSanitizeForLogging() {
        assertEquals("Test", service.sanitizeForLogging("Test"));
        assertEquals("Test", service.sanitizeForLogging("Test\n"));
        assertEquals("", service.sanitizeForLogging(null));
    }

    @Test
    void shouldTruncateLongStringsForLogging() {
        String longString = "A".repeat(150);
        String sanitized = service.sanitizeForLogging(longString);

        assertTrue(sanitized.length() <= 103); // 100 + "..."
        assertTrue(sanitized.endsWith("..."));
    }

    @Test
    void shouldHandleComplexAttackVectors() {
        // XSS attempt
        assertEquals("scriptalertxssscript",
            service.sanitizePlayerName("<script>alert('xss')</script>"));

        // SQL injection attempt
        assertEquals("Player DROP TABLE users",
            service.sanitizePlayerName("Player'; DROP TABLE users;--"));

        // Path traversal attempt
        assertEquals("Player",
            service.sanitizePlayerName("../../../Player"));

        // Command injection attempt
        assertEquals("Player cat etcpasswd",
            service.sanitizePlayerName("Player && cat /etc/passwd"));
    }
}

