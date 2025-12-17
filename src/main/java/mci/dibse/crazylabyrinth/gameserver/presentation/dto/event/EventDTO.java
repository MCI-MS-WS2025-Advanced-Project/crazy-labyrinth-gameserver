package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Abstract base class for all presentation layer events sent to WebSocket clients.
 * <p>
 * Uses Jackson polymorphic deserialization to automatically deserialize JSON messages
 * into the appropriate event subclass based on the "type" field.
 * </p>
 * <p>
 * All events are sent over WebSocket and include a type field for client-side routing.
 * Uses Lombok for automatic generation of getters, setters, equals, and hashCode.
 * </p>
 */
@Data
@EqualsAndHashCode
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ServerInfoEventDTO.class, name = "SERVER_INFO"),
    @JsonSubTypes.Type(value = ConnectAckEventDTO.class, name = "CONNECT_ACK"),
    @JsonSubTypes.Type(value = LobbyStateEventDTO.class, name = "LOBBY_STATE"),
    @JsonSubTypes.Type(value = GameStartedEventDTO.class, name = "GAME_STARTED"),
    @JsonSubTypes.Type(value = GameStateUpdateEventDTO.class, name = "GAME_STATE_UPDATE"),
    @JsonSubTypes.Type(value = PlayerTurnEventDTO.class, name = "PLAYER_TURN"),
    @JsonSubTypes.Type(value = ActionErrorEventDTO.class, name = "ACTION_ERROR"),
    @JsonSubTypes.Type(value = PlayerDisconnectedEventDTO.class, name = "PLAYER_DISCONNECTED"),
    @JsonSubTypes.Type(value = AchievementUnlockedEventDTO.class, name = "ACHIEVEMENT_UNLOCKED"),
    @JsonSubTypes.Type(value = GameOverEventDTO.class, name = "GAME_OVER"),
    @JsonSubTypes.Type(value = NextTreasureCardEventDTO.class, name = "NEXT_TREASURE")
})
public abstract class EventDTO {
    /**
     * The event type, used for polymorphic deserialization in JSON.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private EventTypeDTO type;

    /**
     * Default constructor for deserialization.
     */
    public EventDTO() {}

    /**
     * Constructs an Event with the specified type.
     * @param type the event type
     */
    public EventDTO(EventTypeDTO type) {
        this.type = type;
    }
}
