package mci.dibse.crazylabyrinth.gameserver.message.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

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
    private EventType type;

    public Event(EventType type) {
        this.type = type;
    }

    public EventType getType() {
        return type;
    }

    public void setType(EventType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return type == event.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type);
    }
}

