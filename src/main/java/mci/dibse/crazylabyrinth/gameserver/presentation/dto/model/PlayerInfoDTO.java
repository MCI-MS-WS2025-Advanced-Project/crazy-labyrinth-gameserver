package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor;

/**
 * Player information DTO for presentation layer.
 * Matches API spec PlayerInfo schema.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerInfoDTO {
    private String id;
    private String name;
    private PlayerColor color;

    @JsonProperty("isAdmin")
    private boolean admin;

    @JsonProperty("isReady")
    private boolean ready;
}
