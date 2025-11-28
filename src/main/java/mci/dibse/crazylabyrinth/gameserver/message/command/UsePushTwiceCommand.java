package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class UsePushTwiceCommand extends Command {

    public UsePushTwiceCommand() {
        super(CommandType.USE_PUSH_TWICE);
    }
}
