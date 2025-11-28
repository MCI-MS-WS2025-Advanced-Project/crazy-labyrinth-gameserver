package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class DisconnectCommand extends Command {
    private String username;

    public DisconnectCommand() {
        super(CommandType.DISCONNECT);
    }

    public DisconnectCommand(String username) {
        super(CommandType.DISCONNECT);
        this.username = username;
    }
}
