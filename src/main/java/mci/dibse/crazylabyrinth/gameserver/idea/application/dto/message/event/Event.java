package mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.EventType;

@Data
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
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
}
