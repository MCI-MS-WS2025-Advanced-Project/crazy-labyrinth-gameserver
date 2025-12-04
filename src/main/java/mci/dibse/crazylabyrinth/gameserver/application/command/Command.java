package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Marker interface for all game commands.
 * <p>
 * Commands are immutable data structures representing player actions and intentions.
 * Uses Jackson polymorphic deserialization to automatically deserialize JSON messages
 * into the appropriate command subclass based on the "type" field.
 * </p>
 */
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
public interface Command {

    /**
     * Returns the command type enumeration.
     * @return the command type
     */
    CommandType getType();
}
