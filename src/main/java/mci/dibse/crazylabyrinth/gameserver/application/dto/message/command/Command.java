package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

@Data
@EqualsAndHashCode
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
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private CommandType type;

    public Command() {}

    public Command(CommandType type) {
        this.type = type;
    }
}
