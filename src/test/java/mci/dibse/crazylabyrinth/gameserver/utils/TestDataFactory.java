package mci.dibse.crazylabyrinth.gameserver.utils;

import java.util.ArrayList;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.*;
import mci.dibse.crazylabyrinth.gameserver.model.enums.*;

/**
 * Utility class providing helper methods and factory methods for test data creation.
 * Use these helpers to create consistent test objects across different test classes.
 */
public class TestDataFactory {

    // ==================== Player Data ====================

    public static PlayerInfo createPlayer(String playerId, String username) {
        PlayerInfo player = new PlayerInfo();
        player.setId(playerId);
        player.setName(username);
        player.setColor(PlayerColor.RED);
        player.setAdmin(false);
        player.setReady(false);
        return player;
    }

    public static PlayerInfo createPlayerWithColor(
            String playerId, String username, PlayerColor color) {
        PlayerInfo player = new PlayerInfo();
        player.setId(playerId);
        player.setName(username);
        player.setColor(color);
        player.setAdmin(false);
        player.setReady(false);
        return player;
    }

    public static List<PlayerInfo> createPlayerList(int count) {
        List<PlayerInfo> players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();
        for (int i = 0; i < count; i++) {
            PlayerColor color = colors[i % colors.length];
            players.add(createPlayerWithColor("player-" + i, "Player" + i, color));
        }
        return players;
    }

    // ==================== Coordinate Data ====================

    public static Coordinates createCoordinates(int x, int y) {
        return new Coordinates(x, y);
    }

    public static Coordinates createOrigin() {
        return new Coordinates(0, 0);
    }

    // ==================== Session/Player IDs ====================

    public static String createSessionId(int index) {
        return "test-session-" + index;
    }

    public static String createPlayerId(int index) {
        return "player-" + index;
    }

    // ==================== Constants ====================

    public static final String DEFAULT_USERNAME = "TestPlayer";
    public static final String DEFAULT_PLAYER_ID = "test-player-123";
    public static final String DEFAULT_SESSION_ID = "test-session-123";

    // ==================== Validation Helpers ====================

    /**
     * Check if a username is valid according to game rules.
     * TODO: Update this based on actual validation rules
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        if (username.length() > 20) {
            return false;
        }
        // Add more validation rules as needed
        return true;
    }

    // ==================== Test Scenario Builders ====================

    /**
     * Creates a typical lobby scenario with specified number of players.
     */
    public static class LobbyScenarioBuilder {
        private final List<PlayerInfo> players = new ArrayList<>();

        public LobbyScenarioBuilder withPlayers(int count) {
            for (int i = 0; i < count; i++) {
                players.add(createPlayer("player-" + i, "Player" + i));
            }
            return this;
        }

        public List<PlayerInfo> build() {
            return players;
        }
    }

    private TestDataFactory() {
        // Utility class, no instantiation
    }
}
