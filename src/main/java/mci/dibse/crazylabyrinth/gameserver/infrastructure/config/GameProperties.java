package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * Centralized, type-safe configuration properties for the game server.
 * <p>
 * Uses Spring Boot's {@code @ConfigurationProperties} for type-safe configuration binding
 * with validation support. All default values are defined here instead of scattered
 * throughout the codebase.
 * </p>
 * <p>
 * Addresses Issue #3.3: Configuration Management Issues
 * </p>
 */
@Configuration
@ConfigurationProperties(prefix = "game")
@Validated
public class GameProperties {

    private final Server server = new Server();
    private final Lobby lobby = new Lobby();
    private final Timeout timeout = new Timeout();
    private final Defaults defaults = new Defaults();

    public Server getServer() {
        return server;
    }

    public Lobby getLobby() {
        return lobby;
    }

    public Timeout getTimeout() {
        return timeout;
    }

    public Defaults getDefaults() {
        return defaults;
    }

    /**
     * Server configuration properties.
     */
    public static class Server {
        @NotBlank(message = "Server version cannot be blank")
        private String version = "1.0.0";

        @NotBlank(message = "Protocol version cannot be blank")
        private String protocolVersion = "1.0.0";

        @NotBlank(message = "MOTD cannot be blank")
        private String motd = "Welcome to The Amazing Labyrinth!";

        private final WebSocket websocket = new WebSocket();

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getProtocolVersion() {
            return protocolVersion;
        }

        public void setProtocolVersion(String protocolVersion) {
            this.protocolVersion = protocolVersion;
        }

        public String getMotd() {
            return motd;
        }

        public void setMotd(String motd) {
            this.motd = motd;
        }

        public WebSocket getWebsocket() {
            return websocket;
        }

        /**
         * WebSocket-specific configuration.
         */
        public static class WebSocket {
            @NotBlank(message = "WebSocket endpoint cannot be blank")
            private String endpoint = "/game";

            @Min(value = 1024, message = "Port must be at least 1024")
            @Max(value = 65535, message = "Port cannot exceed 65535")
            private int port = 9000;

            @NotBlank(message = "Allowed origins cannot be blank")
            private String allowedOrigins = "*";

            public String getEndpoint() {
                return endpoint;
            }

            public void setEndpoint(String endpoint) {
                this.endpoint = endpoint;
            }

            public int getPort() {
                return port;
            }

            public void setPort(int port) {
                this.port = port;
            }

            public String getAllowedOrigins() {
                return allowedOrigins;
            }

            public void setAllowedOrigins(String allowedOrigins) {
                this.allowedOrigins = allowedOrigins;
            }
        }
    }

    /**
     * Lobby configuration properties.
     */
    public static class Lobby {
        @Min(value = 2, message = "Minimum players must be at least 2")
        @Max(value = 8, message = "Maximum players cannot exceed 8")
        private int maxPlayers = 4;

        @Min(value = 2, message = "Minimum players must be at least 2")
        private int minPlayers = 2;

        public int getMaxPlayers() {
            return maxPlayers;
        }

        public void setMaxPlayers(int maxPlayers) {
            this.maxPlayers = maxPlayers;
        }

        public int getMinPlayers() {
            return minPlayers;
        }

        public void setMinPlayers(int minPlayers) {
            this.minPlayers = minPlayers;
        }
    }

    /**
     * Timeout configuration properties.
     */
    public static class Timeout {
        @Positive(message = "Player timeout must be positive")
        @Max(value = 300, message = "Player timeout cannot exceed 5 minutes")
        private int playerTimeoutSeconds = 30;

        @Positive(message = "Connection timeout must be positive")
        private int connectionTimeoutSeconds = 60;

        public int getPlayerTimeoutSeconds() {
            return playerTimeoutSeconds;
        }

        public void setPlayerTimeoutSeconds(int playerTimeoutSeconds) {
            this.playerTimeoutSeconds = playerTimeoutSeconds;
        }

        public int getConnectionTimeoutSeconds() {
            return connectionTimeoutSeconds;
        }

        public void setConnectionTimeoutSeconds(int connectionTimeoutSeconds) {
            this.connectionTimeoutSeconds = connectionTimeoutSeconds;
        }
    }

    /**
     * Default game configuration properties.
     */
    public static class Defaults {
        private final BoardSize boardSize = new BoardSize();

        @Min(value = 1, message = "Treasure count must be at least 1")
        @Max(value = 50, message = "Treasure count cannot exceed 50")
        private int treasureCount = 8;

        @Min(value = 0, message = "Bonus count cannot be negative")
        @Max(value = 20, message = "Bonus count cannot exceed 20")
        private int bonusCount = 3;

        @Positive(message = "Game duration must be positive")
        @Max(value = 7200, message = "Game duration cannot exceed 2 hours")
        private int gameDurationSeconds = 1800;

        public BoardSize getBoardSize() {
            return boardSize;
        }

        public int getTreasureCount() {
            return treasureCount;
        }

        public void setTreasureCount(int treasureCount) {
            this.treasureCount = treasureCount;
        }

        public int getBonusCount() {
            return bonusCount;
        }

        public void setBonusCount(int bonusCount) {
            this.bonusCount = bonusCount;
        }

        public int getGameDurationSeconds() {
            return gameDurationSeconds;
        }

        public void setGameDurationSeconds(int gameDurationSeconds) {
            this.gameDurationSeconds = gameDurationSeconds;
        }

        /**
         * Board size configuration.
         */
        public static class BoardSize {
            @Min(value = 5, message = "Board rows must be at least 5")
            @Max(value = 15, message = "Board rows cannot exceed 15")
            private int rows = 7;

            @Min(value = 5, message = "Board columns must be at least 5")
            @Max(value = 15, message = "Board columns cannot exceed 15")
            private int cols = 7;

            public int getRows() {
                return rows;
            }

            public void setRows(int rows) {
                this.rows = rows;
            }

            public int getCols() {
                return cols;
            }

            public void setCols(int cols) {
                this.cols = cols;
            }
        }
    }
}

