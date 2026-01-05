package mci.dibse.crazylabyrinth.gameserver.application.service;

import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Application service for sanitizing user input strings.
 * <p>
 * This service provides defense-in-depth by normalizing and cleaning strings
 * that pass through the application layer. While presentation layer validation
 * (@SafeString) prevents most issues, this service provides additional protection
 * for strings stored in domain objects or logs.
 * </p>
 * <p>
 * Following hexagonal architecture principles, this service is in the application
 * layer as it's a cross-cutting concern that doesn't belong in domain logic.
 * </p>
 */
@Service
public class StringSanitizerService {

    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");
    private static final int MAX_STRING_LENGTH = 100;

    /**
     * Sanitizes a player name for safe storage and display.
     * <p>
     * - Normalizes Unicode characters (NFD decomposition)
     * - Removes any remaining non-alphanumeric characters except spaces
     * - Trims and normalizes whitespace
     * - Enforces maximum length
     * </p>
     *
     * @param playerName the raw player name
     * @return sanitized player name, never null
     */
    public String sanitizePlayerName(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return "Player";
        }

        // First, convert all whitespace characters (tabs, newlines, etc.) to regular spaces
        String normalized = playerName.replaceAll("\\s", " ");

        // Normalize Unicode (e.g., decompose accented characters)
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFD);

        // Remove combining diacritical marks and non-ASCII
        normalized = normalized.replaceAll("\\p{M}", "");

        // Keep only alphanumeric and spaces
        normalized = normalized.replaceAll("[^a-zA-Z0-9 ]", "");

        // Normalize multiple spaces to single space
        normalized = MULTIPLE_SPACES.matcher(normalized).replaceAll(" ");

        // Trim
        normalized = normalized.trim();

        // Enforce max length
        if (normalized.length() > MAX_STRING_LENGTH) {
            normalized = normalized.substring(0, MAX_STRING_LENGTH);
        }

        // Fallback if result is empty
        return normalized.isEmpty() ? "Player" : normalized;
    }

    /**
     * Sanitizes a generic string for safe logging.
     * Removes control characters and limits length.
     *
     * @param value the raw string
     * @return sanitized string suitable for logging
     */
    public String sanitizeForLogging(String value) {
        if (value == null) {
            return "";
        }

        // Remove control characters
        String sanitized = value.replaceAll("[\\x00-\\x1F\\x7F]", "");

        // Limit length for logs
        if (sanitized.length() > MAX_STRING_LENGTH) {
            sanitized = sanitized.substring(0, MAX_STRING_LENGTH) + "...";
        }

        return sanitized;
    }
}

