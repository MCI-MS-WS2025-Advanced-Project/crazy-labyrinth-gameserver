package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Command for starting a game with specified configuration.
 * Immutable record implementing Command interface.
 */
public record StartGameCommand(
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
