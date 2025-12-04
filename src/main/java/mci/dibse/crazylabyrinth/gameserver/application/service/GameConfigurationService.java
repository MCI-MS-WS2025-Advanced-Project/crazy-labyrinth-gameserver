package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Provides configuration management for the game, including default values and validation.
 */
@Service
public class GameConfigurationService {

    private final int defaultBoardSizeRows;
    private final int defaultBoardSizeCols;
    private final int defaultTreasureCount;
    private final int defaultBonusCount;
    private final int defaultGameDurationSeconds;

    public GameConfigurationService(
            @Value("${game.default.board-size.rows}") int defaultBoardSizeRows,
            @Value("${game.default.board-size.cols}") int defaultBoardSizeCols,
            @Value("${game.default.treasure-count}") int defaultTreasureCount,
            @Value("${game.default.bonus-count}") int defaultBonusCount,
            @Value("${game.default.game-duration.seconds}") int defaultGameDurationSeconds) {
        this.defaultBoardSizeRows = defaultBoardSizeRows;
        this.defaultBoardSizeCols = defaultBoardSizeCols;
        this.defaultTreasureCount = defaultTreasureCount;
        this.defaultBonusCount = defaultBonusCount;
        this.defaultGameDurationSeconds = defaultGameDurationSeconds;
    }

    /**
     * Builds a complete game configuration, applying default values where necessary.
     *
     * @param config the configuration command containing optional values
     * @return a fully resolved game configuration
     */
    public GameConfiguration buildGameConfiguration(StartGameCommand config) {
        int boardSizeRows = config.boardSize() != null ? config.boardSize().rows() : defaultBoardSizeRows;
        int boardSizeCols = config.boardSize() != null ? config.boardSize().cols() : defaultBoardSizeCols;
        int treasureCardCount = config.treasureCardCount() != null ? config.treasureCardCount() : defaultTreasureCount;
        int totalBonusCount = config.totalBonusCount() != null ? config.totalBonusCount() : defaultBonusCount;
        int gameDurationInSeconds = config.gameDurationInSeconds() != null ? config.gameDurationInSeconds() : defaultGameDurationSeconds;

        return new GameConfiguration(
                boardSizeRows,
                boardSizeCols,
                treasureCardCount,
                totalBonusCount,
                gameDurationInSeconds
        );
    }

    /**
     * Represents a fully resolved game configuration.
     *
     * @param boardSizeRows the number of rows in the game board
     * @param boardSizeCols the number of columns in the game board
     * @param treasureCardCount the number of treasure cards
     * @param totalBonusCount the total number of bonus items
     * @param gameDurationInSeconds the duration of the game in seconds
     */
    public record GameConfiguration(
            int boardSizeRows,
            int boardSizeCols,
            int treasureCardCount,
            int totalBonusCount,
            int gameDurationInSeconds
    ) {}
}
