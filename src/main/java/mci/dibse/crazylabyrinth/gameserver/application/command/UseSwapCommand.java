package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command to use the Swap bonus, allowing a player to swap positions with another player.
 * This command includes the acting player ID and the target player's ID.
 */
public record UseSwapCommand(
    String playerId,
    String targetPlayerId
) implements Command {

    @Override
    public CommandType getType() {
        return CommandType.USE_SWAP;
    }
}
