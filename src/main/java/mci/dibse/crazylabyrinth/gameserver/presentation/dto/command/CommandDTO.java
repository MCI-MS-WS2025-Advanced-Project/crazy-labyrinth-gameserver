package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;

/**
 * Marker interface for all WebSocket command DTOs.
 * <p>
 * Command DTOs are immutable data structures for JSON deserialization from WebSocket clients.
 * Uses Jackson polymorphic deserialization to automatically deserialize JSON messages
 * into the appropriate command DTO subclass based on the "type" field.
 * </p>
 * <p>
 * This is part of the presentation layer and handles all serialization concerns,
 * keeping the application layer clean from infrastructure dependencies.
 * </p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ConnectCommandDTO.class, name = "CONNECT"),
    @JsonSubTypes.Type(value = DisconnectCommandDTO.class, name = "DISCONNECT"),
    @JsonSubTypes.Type(value = StartGameCommandDTO.class, name = "START_GAME"),
    @JsonSubTypes.Type(value = PushTileCommandDTO.class, name = "PUSH_TILE"),
    @JsonSubTypes.Type(value = MovePawnCommandDTO.class, name = "MOVE_PAWN"),
    @JsonSubTypes.Type(value = ToggleAICommandDTO.class, name = "TOGGLE_AI"),
    @JsonSubTypes.Type(value = UseBeamCommandDTO.class, name = "USE_BEAM"),
    @JsonSubTypes.Type(value = UseSwapCommandDTO.class, name = "USE_SWAP"),
    @JsonSubTypes.Type(value = UsePushFixedCommandDTO.class, name = "USE_PUSH_FIXED"),
    @JsonSubTypes.Type(value = UsePushTwiceCommandDTO.class, name = "USE_PUSH_TWICE"),
    @JsonSubTypes.Type(value = RotateTileCommandDTO.class, name = "ROTATE_TILE")
})
public interface CommandDTO {

    /**
     * Returns the command type enumeration.
     * @return the command type
     */
    CommandTypeDTO getType();
}
