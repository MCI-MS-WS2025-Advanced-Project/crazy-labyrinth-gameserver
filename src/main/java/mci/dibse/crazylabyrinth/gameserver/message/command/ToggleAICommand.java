package mci.dibse.crazylabyrinth.gameserver.message.command;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ToggleAICommand extends Command {
    private boolean enabled;

    public ToggleAICommand() {
        super(CommandType.TOGGLE_AI);
    }

    public ToggleAICommand(boolean enabled) {
        super(CommandType.TOGGLE_AI);
        this.enabled = enabled;
    }
}
