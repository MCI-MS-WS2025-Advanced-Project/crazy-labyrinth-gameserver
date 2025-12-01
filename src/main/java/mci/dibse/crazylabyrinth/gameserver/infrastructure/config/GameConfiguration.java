package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration properties for game defaults.
 * <p>
 * Centralizes all game-related configuration values to avoid scattering @Value annotations
 * across multiple services. Follows Spring Boot configuration properties pattern.
 * </p>
 * <p>
 * Addresses Issue #24: Configuration Values Injected Directly into Services
 * </p>
 */
@Configuration
@ConfigurationProperties(prefix = "game.default")
public class GameConfiguration {

    /** Default board size configuration. */
    private BoardSizeConfig boardSize = new BoardSizeConfig();

    /** Default number of treasure cards per player. */
    private int treasureCount = 3;

    /** Default total number of bonuses in the game. */
    private int bonusCount = 2;

    /** Default game duration configuration. */
    private DurationConfig gameDuration = new DurationConfig();

    /** Default turn time limit configuration. */
    private DurationConfig turnTimeLimit = new DurationConfig();

    /**
     * Gets the default board size as a domain BoardSize object.
     * @return BoardSize instance with configured rows and columns
     */
    public BoardSize getBoardSize() {
        return new BoardSize(boardSize.rows, boardSize.cols);
    }

    /**
     * Gets the default treasure count.
     * @return number of treasure cards per player
     */
    public int getTreasureCount() {
        return treasureCount;
    }

    /**
     * Sets the default treasure count.
     * @param treasureCount number of treasure cards per player
     */
    public void setTreasureCount(int treasureCount) {
        this.treasureCount = treasureCount;
    }

    /**
     * Gets the default bonus count.
     * @return total number of bonuses in the game
     */
    public int getBonusCount() {
        return bonusCount;
    }

    /**
     * Sets the default bonus count.
     * @param bonusCount total number of bonuses in the game
     */
    public void setBonusCount(int bonusCount) {
        this.bonusCount = bonusCount;
    }

    /**
     * Gets the default game duration.
     * @return game duration as Duration object
     */
    public Duration getGameDuration() {
        return Duration.ofSeconds(gameDuration.seconds);
    }

    /**
     * Gets the default game duration in seconds.
     * @return game duration in seconds
     */
    public int getGameDurationInSeconds() {
        return gameDuration.seconds;
    }

    /**
     * Gets the default turn time limit.
     * @return turn time limit as Duration object
     */
    public Duration getTurnTimeLimit() {
        return Duration.ofSeconds(turnTimeLimit.seconds);
    }

    /**
     * Gets the default turn time limit in seconds (nullable).
     * @return turn time limit in seconds, or null if not configured
     */
    public Integer getTurnTimeLimitInSeconds() {
        return turnTimeLimit.seconds > 0 ? turnTimeLimit.seconds : null;
    }

    /**
     * Gets the board size configuration object for Spring binding.
     * @return board size configuration
     */
    public BoardSizeConfig getBoardSizeConfig() {
        return boardSize;
    }

    /**
     * Sets the board size configuration.
     * @param boardSize board size configuration
     */
    public void setBoardSizeConfig(BoardSizeConfig boardSize) {
        this.boardSize = boardSize;
    }

    /**
     * Gets the game duration configuration object for Spring binding.
     * @return game duration configuration
     */
    public DurationConfig getGameDurationConfig() {
        return gameDuration;
    }

    /**
     * Sets the game duration configuration.
     * @param gameDuration game duration configuration
     */
    public void setGameDurationConfig(DurationConfig gameDuration) {
        this.gameDuration = gameDuration;
    }

    /**
     * Gets the turn time limit configuration object for Spring binding.
     * @return turn time limit configuration
     */
    public DurationConfig getTurnTimeLimitConfig() {
        return turnTimeLimit;
    }

    /**
     * Sets the turn time limit configuration.
     * @param turnTimeLimit turn time limit configuration
     */
    public void setTurnTimeLimitConfig(DurationConfig turnTimeLimit) {
        this.turnTimeLimit = turnTimeLimit;
    }

    /**
     * Nested configuration class for board size.
     */
    public static class BoardSizeConfig {
        private int rows = 7;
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

    /**
     * Nested configuration class for duration values.
     */
    public static class DurationConfig {
        private int seconds = 0;

        public int getSeconds() {
            return seconds;
        }

        public void setSeconds(int seconds) {
            this.seconds = seconds;
        }
    }
}

