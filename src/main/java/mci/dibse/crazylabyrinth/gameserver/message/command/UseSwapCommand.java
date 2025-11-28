package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class UseSwapCommand extends Command {
    private String targetPlayerId;

    public UseSwapCommand() {
        super(CommandType.USE_SWAP);
    }

    public UseSwapCommand(String targetPlayerId) {
        super(CommandType.USE_SWAP);
        this.targetPlayerId = targetPlayerId;
    }
}
