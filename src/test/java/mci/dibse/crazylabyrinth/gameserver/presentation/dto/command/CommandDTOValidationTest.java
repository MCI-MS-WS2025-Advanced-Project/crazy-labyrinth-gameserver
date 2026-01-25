package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for DTO validation with @SafeString annotation.
 * Verifies that all Command DTOs properly reject unsafe input.
 */
class CommandDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void shouldAcceptValidConnectCommand() {
        ConnectCommandDTO dto = new ConnectCommandDTO("Player123", null);
        Set<ConstraintViolation<ConnectCommandDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptUsernameWithUnderscoreAndHyphen() {
        ConnectCommandDTO dto1 = new ConnectCommandDTO("carol_reconnect", null);
        Set<ConstraintViolation<ConnectCommandDTO>> violations1 = validator.validate(dto1);
        assertTrue(violations1.isEmpty(), "Should accept username with underscore");

        ConnectCommandDTO dto2 = new ConnectCommandDTO("player-name", null);
        Set<ConstraintViolation<ConnectCommandDTO>> violations2 = validator.validate(dto2);
        assertTrue(violations2.isEmpty(), "Should accept username with hyphen");

        ConnectCommandDTO dto3 = new ConnectCommandDTO("user_name-123", null);
        Set<ConstraintViolation<ConnectCommandDTO>> violations3 = validator.validate(dto3);
        assertTrue(violations3.isEmpty(), "Should accept username with both underscore and hyphen");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "<script>alert('xss')</script>",
        "Player<test>",
        "Player; DROP TABLE",
        "Player\u0000",
        "Player\n"
    })
    void shouldRejectUnsafeUsername(String unsafeName) {
        ConnectCommandDTO dto = new ConnectCommandDTO(unsafeName, null);
        Set<ConstraintViolation<ConnectCommandDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty(), "Should reject unsafe username: " + unsafeName);
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().contains("unsafe characters")));
    }

    @Test
    void shouldAcceptValidIdentifierToken() {
        // Tokens might contain punctuation (hyphens, underscores)
        ConnectCommandDTO dto = new ConnectCommandDTO("Player", "token-123_abc");
        Set<ConstraintViolation<ConnectCommandDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "<script>",
        "token; DROP",
        "token\u0000"
    })
    void shouldRejectUnsafeIdentifierToken(String unsafeToken) {
        ConnectCommandDTO dto = new ConnectCommandDTO("Player", unsafeToken);
        Set<ConstraintViolation<ConnectCommandDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty(), "Should reject unsafe token: " + unsafeToken);
    }

    @Test
    void shouldAcceptValidUseSwapCommand() {
        UseSwapCommandDTO dto = new UseSwapCommandDTO("player-123");
        Set<ConstraintViolation<UseSwapCommandDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "<script>",
        "player'; DROP",
        "player\n"
    })
    void shouldRejectUnsafeTargetPlayerId(String unsafeId) {
        UseSwapCommandDTO dto = new UseSwapCommandDTO(unsafeId);
        Set<ConstraintViolation<UseSwapCommandDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty(), "Should reject unsafe player ID: " + unsafeId);
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().contains("unsafe characters")));
    }

    @Test
    void shouldRejectNullTargetPlayerId() {
        UseSwapCommandDTO dto = new UseSwapCommandDTO(null);
        Set<ConstraintViolation<UseSwapCommandDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getMessage().contains("required")));
    }

    @Test
    void shouldRejectInvalidDirectionInPushTile() {
        // Completely invalid direction after sanitization should throw
        assertThrows(IllegalArgumentException.class, () -> {
            new PushTileCommandDTO(0, "INVALID_DIRECTION");
        });

        // Empty or special chars only should throw
        assertThrows(IllegalArgumentException.class, () -> {
            new PushTileCommandDTO(0, ";;;");
        });
    }
}

