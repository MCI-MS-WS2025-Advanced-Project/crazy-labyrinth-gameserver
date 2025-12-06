package mci.dibse.crazylabyrinth.gameserver.unit.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerIdentifierTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PlayerIdentifierTokenService.
 */
class PlayerIdentifierTokenServiceTest {

    private PlayerIdentifierTokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new PlayerIdentifierTokenService();
    }

    @Test
    void generateToken_shouldCreateUniqueToken() {
        // Given
        String playerId = "player-123";

        // When
        String token = tokenService.generateToken(playerId);

        // Then
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generateToken_shouldReturnSameTokenForSamePlayer() {
        // Given
        String playerId = "player-123";

        // When
        String token1 = tokenService.generateToken(playerId);
        String token2 = tokenService.generateToken(playerId);

        // Then
        assertEquals(token1, token2);
    }

    @Test
    void generateToken_shouldThrowExceptionForNullPlayerId() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> tokenService.generateToken(null));
    }

    @Test
    void generateToken_shouldThrowExceptionForBlankPlayerId() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> tokenService.generateToken(""));
        assertThrows(IllegalArgumentException.class, () -> tokenService.generateToken("   "));
    }

    @Test
    void getPlayerIdByToken_shouldReturnCorrectPlayerId() {
        // Given
        String playerId = "player-123";
        String token = tokenService.generateToken(playerId);

        // When
        String retrievedPlayerId = tokenService.getPlayerIdByToken(token);

        // Then
        assertEquals(playerId, retrievedPlayerId);
    }

    @Test
    void getPlayerIdByToken_shouldReturnNullForInvalidToken() {
        // When
        String result = tokenService.getPlayerIdByToken("invalid-token");

        // Then
        assertNull(result);
    }

    @Test
    void getPlayerIdByToken_shouldReturnNullForNullToken() {
        // When
        String result = tokenService.getPlayerIdByToken(null);

        // Then
        assertNull(result);
    }

    @Test
    void getPlayerIdByToken_shouldReturnNullForBlankToken() {
        // When
        String result = tokenService.getPlayerIdByToken("");

        // Then
        assertNull(result);
    }

    @Test
    void isValidToken_shouldReturnTrueForValidToken() {
        // Given
        String playerId = "player-123";
        String token = tokenService.generateToken(playerId);

        // When
        boolean isValid = tokenService.isValidToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void isValidToken_shouldReturnFalseForInvalidToken() {
        // When
        boolean isValid = tokenService.isValidToken("invalid-token");

        // Then
        assertFalse(isValid);
    }

    @Test
    void isValidToken_shouldReturnFalseForNullToken() {
        // When
        boolean isValid = tokenService.isValidToken(null);

        // Then
        assertFalse(isValid);
    }

    @Test
    void invalidateTokenForPlayer_shouldRemoveToken() {
        // Given
        String playerId = "player-123";
        String token = tokenService.generateToken(playerId);

        // When
        tokenService.invalidateTokenForPlayer(playerId);

        // Then
        assertFalse(tokenService.isValidToken(token));
        assertNull(tokenService.getPlayerIdByToken(token));
    }

    @Test
    void invalidateTokenForPlayer_shouldAllowRegeneratingToken() {
        // Given
        String playerId = "player-123";
        String token1 = tokenService.generateToken(playerId);
        tokenService.invalidateTokenForPlayer(playerId);

        // When
        String token2 = tokenService.generateToken(playerId);

        // Then
        assertNotEquals(token1, token2);
        assertTrue(tokenService.isValidToken(token2));
        assertEquals(playerId, tokenService.getPlayerIdByToken(token2));
    }

    @Test
    void clearAllTokens_shouldRemoveAllTokens() {
        // Given
        String playerId1 = "player-1";
        String playerId2 = "player-2";
        String token1 = tokenService.generateToken(playerId1);
        String token2 = tokenService.generateToken(playerId2);

        // When
        tokenService.clearAllTokens();

        // Then
        assertFalse(tokenService.isValidToken(token1));
        assertFalse(tokenService.isValidToken(token2));
        assertNull(tokenService.getPlayerIdByToken(token1));
        assertNull(tokenService.getPlayerIdByToken(token2));
    }

    @Test
    void multiplePlayers_shouldHaveUniqueTokens() {
        // Given
        String playerId1 = "player-1";
        String playerId2 = "player-2";

        // When
        String token1 = tokenService.generateToken(playerId1);
        String token2 = tokenService.generateToken(playerId2);

        // Then
        assertNotEquals(token1, token2);
        assertEquals(playerId1, tokenService.getPlayerIdByToken(token1));
        assertEquals(playerId2, tokenService.getPlayerIdByToken(token2));
    }
}

