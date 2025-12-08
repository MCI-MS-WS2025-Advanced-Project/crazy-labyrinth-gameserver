package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import org.springframework.stereotype.Service;

/**
 * Provides configuration management for the game.
 */
@Service
public class GameConfigurationService {

    /**
     * Builds a game configuration from the provided command.
     * Default values are already set by the DTO layer (StartGameCommandDTO).
     *
     * @param config the configuration command containing values
     * @return a game configuration
     */
    public GameConfiguration buildGameConfiguration(StartGameCommand config) {
        return new GameConfiguration(
                config.boardSize().rows(),
                config.boardSize().cols(),
                config.treasureCardCount(),
                config.totalBonusCount(),
                config.gameDurationInSeconds()
        );
    }

    /**
     * Represents a game configuration.
     *
     * @param boardSizeRows the number of rows in the game board
     * @param boardSizeCols the number of columns in the game board
     * @param treasureCardCount the number of treasure cards
     * @param totalBonusCount the total number of bonus items
     * @param gameDurationInSeconds the duration of the game in seconds (can be null if no timer should be started)
     */
    public record GameConfiguration(
            int boardSizeRows,
            int boardSizeCols,
            int treasureCardCount,
            int totalBonusCount,
            Integer gameDurationInSeconds
    ) {}
}
