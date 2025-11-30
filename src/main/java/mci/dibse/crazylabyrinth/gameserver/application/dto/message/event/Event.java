package mci.dibse.crazylabyrinth.gameserver.application.dto.message.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.EventType;

@Data
@EqualsAndHashCode
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = ServerInfoEvent.class, name = "SERVER_INFO"),
    @JsonSubTypes.Type(value = ConnectAckEvent.class, name = "CONNECT_ACK"),
    @JsonSubTypes.Type(value = LobbyStateEvent.class, name = "LOBBY_STATE"),
    @JsonSubTypes.Type(value = GameStartedEvent.class, name = "GAME_STARTED"),
    @JsonSubTypes.Type(value = GameStateUpdateEvent.class, name = "GAME_STATE_UPDATE"),
    @JsonSubTypes.Type(value = PlayerTurnEvent.class, name = "PLAYER_TURN"),
    @JsonSubTypes.Type(value = ActionErrorEvent.class, name = "ACTION_ERROR"),
    @JsonSubTypes.Type(value = PlayerDisconnectedEvent.class, name = "PLAYER_DISCONNECTED"),
    @JsonSubTypes.Type(value = AchievementUnlockedEvent.class, name = "ACHIEVEMENT_UNLOCKED"),
    @JsonSubTypes.Type(value = GameOverEvent.class, name = "GAME_OVER"),
    @JsonSubTypes.Type(value = NextTreasureCardEvent.class, name = "NEXT_TREASURE")
})
public abstract class Event {
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private EventType type;

    public Event() {}

    public Event(EventType type) {
        this.type = type;
    }
}
