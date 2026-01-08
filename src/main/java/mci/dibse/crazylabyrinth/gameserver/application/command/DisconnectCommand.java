package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Application command for a player disconnecting from the game.
 * This command includes the player ID of the disconnecting player and
 * whether the disconnect was intentional (client sent DISCONNECT command)
 * or unintentional (websocket connection lost).
 */
public record DisconnectCommand(
    String playerId,
    boolean intentional
) implements Command {

    /**
     * Creates a disconnect command with default unintentional flag.
     * @param playerId the player ID
     */
    public DisconnectCommand(String playerId) {
        this(playerId, false);
    }

    @Override
    public CommandType getType() {
        return CommandType.DISCONNECT;
    }
}
