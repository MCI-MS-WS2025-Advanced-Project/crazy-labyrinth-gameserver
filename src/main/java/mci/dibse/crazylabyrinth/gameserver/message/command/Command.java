package mci.dibse.crazylabyrinth.gameserver.message.command;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ConnectCommand.class, name = "CONNECT"),
        @JsonSubTypes.Type(value = DisconnectCommand.class, name = "DISCONNECT"),
        @JsonSubTypes.Type(value = StartGameCommand.class, name = "START_GAME"),
        @JsonSubTypes.Type(value = PushTileCommand.class, name = "PUSH_TILE"),
        @JsonSubTypes.Type(value = MovePawnCommand.class, name = "MOVE_PAWN"),
        @JsonSubTypes.Type(value = ToggleAICommand.class, name = "TOGGLE_AI"),
        @JsonSubTypes.Type(value = UseBeamCommand.class, name = "USE_BEAM"),
        @JsonSubTypes.Type(value = UseSwapCommand.class, name = "USE_SWAP"),
        @JsonSubTypes.Type(value = UsePushFixedCommand.class, name = "USE_PUSH_FIXED"),
        @JsonSubTypes.Type(value = UsePushTwiceCommand.class, name = "USE_PUSH_TWICE")
})
public abstract class Command {
    private CommandType type;

    public Command(CommandType type) {
        this.type = type;
    }

    public CommandType getType() {
        return type;
    }

    public void setType(CommandType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Command command = (Command) o;
        return type == command.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type);
    }
}
