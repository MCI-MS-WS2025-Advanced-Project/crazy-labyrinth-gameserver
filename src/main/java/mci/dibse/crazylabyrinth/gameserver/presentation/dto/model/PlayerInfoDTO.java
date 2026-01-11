package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

/**
 * Data transfer object for player information in the presentation layer.
 * <p>
 * Represents player identity and session state (admin status, ready status) for client communication.
 * Matches the API specification PlayerInfo schema for JSON serialization.
 * </p>
 * <p>
 * Uses Lombok annotations for automatic generation of getters, setters, constructors, and equals/hashCode methods.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerInfoDTO {
    /**
     * The unique identifier of the player.
     */
    private String id;

    /**
     * The display name of the player.
     */
    private String name;

    /**
     * The color assigned to this player on the board.
     */
    private PlayerColor color;

    /**
     * Whether this player is the game administrator who can start the game.
     */
    @JsonProperty("isAdmin")
    @Getter(onMethod_ = @JsonIgnore)
    private boolean isAdmin;

    /**
     * Whether this player is controlled by AI.
     */
    @JsonProperty("isAiControlled")
    @Getter(onMethod_ = @JsonIgnore)
    private boolean isAiControlled;

    /**
     * Whether this player is connected to the game session.
     */
    @JsonProperty("isConnected")
    @Getter(onMethod_ = @JsonIgnore)
    private boolean isConnected;
}
