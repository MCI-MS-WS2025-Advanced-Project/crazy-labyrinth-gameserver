package mci.dibse.crazylabyrinth.gameserver.application.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing player identifier tokens used for reconnection.
 * <p>
 * Tokens are generated on initial connection and can be used to reconnect
 * to an active game. Tokens are only valid for reconnecting to running games
 * and are invalidated when the game ends or the player is removed.
 * </p>
 */
@Service
public class PlayerIdentifierTokenService {

    /**
     * Maps identifier tokens to player IDs.
     */
    private final Map<String, String> tokenToPlayerIdMap = new ConcurrentHashMap<>();

    /**
     * Maps player IDs to their identifier tokens.
     */
    private final Map<String, String> playerIdToTokenMap = new ConcurrentHashMap<>();

    /**
     * Generates a new identifier token for a player.
     *
     * @param playerId the player ID
     * @return the generated identifier token
     */
    public String generateToken(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }

        String existingToken = playerIdToTokenMap.get(playerId);
        if (existingToken != null) {
            return existingToken;
        }

        String token = UUID.randomUUID().toString();
        tokenToPlayerIdMap.put(token, playerId);
        playerIdToTokenMap.put(playerId, token);

        return token;
    }

    /**
     * Validates a token and returns the associated player ID if valid.
     *
     * @param token the identifier token to validate
     * @return the player ID if the token is valid, null otherwise
     */
    public String getPlayerIdByToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return tokenToPlayerIdMap.get(token);
    }

    /**
     * Invalidates the token for a specific player.
     *
     * @param playerId the player ID whose token should be invalidated
     */
    public void invalidateTokenForPlayer(String playerId) {
        String token = playerIdToTokenMap.remove(playerId);
        if (token != null) {
            tokenToPlayerIdMap.remove(token);
        }
    }

    /**
     * Checks if a token is valid (i.e., exists in the system).
     *
     * @param token the token to check
     * @return true if the token is valid, false otherwise
     */
    public boolean isValidToken(String token) {
        return token != null && !token.isBlank() && tokenToPlayerIdMap.containsKey(token);
    }

    /**
     * Clears all tokens. Called when a game ends or lobby is reset.
     */
    public void clearAllTokens() {
        tokenToPlayerIdMap.clear();
        playerIdToTokenMap.clear();
    }
}

