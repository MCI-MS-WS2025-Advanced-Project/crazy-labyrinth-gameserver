package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConnectCommand extends Command {
    private String username;
    private String playerId;

    public ConnectCommand() {
        super(CommandType.CONNECT);
    }

    public ConnectCommand(String username, String playerId) {
        super(CommandType.CONNECT);
        this.username = username;
        this.playerId = playerId;
    }
}
