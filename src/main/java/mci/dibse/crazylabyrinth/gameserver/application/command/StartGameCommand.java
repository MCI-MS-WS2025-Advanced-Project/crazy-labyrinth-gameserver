package mci.dibse.crazylabyrinth.gameserver.application.command;

import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;

/**
 * Application command for starting a game with specified configuration.
 * This command includes the admin player ID, board size, treasure card count, total bonus count, and game duration.
 */
public record StartGameCommand(
    String adminPlayerId,
    BoardSize boardSize,
    Integer treasureCardCount,
    Integer totalBonusCount,
    Integer gameDurationInSeconds
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.START_GAME;
    }
}
