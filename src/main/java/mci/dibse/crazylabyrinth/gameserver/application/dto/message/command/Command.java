package mci.dibse.crazylabyrinth.gameserver.application.dto.message.command;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;

/**
 * Base interface for all game commands.
 * <p>
 * Commands are immutable data structures representing player intentions.
 * All implementations use Java Records for guaranteed immutability.
 * </p>
 * <p>
 * Addresses Issue #14: Command DTOs Have Behavior - Now using Records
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
     * Gets the command type.
     * @return the command type
     */
    CommandType getType();
}
