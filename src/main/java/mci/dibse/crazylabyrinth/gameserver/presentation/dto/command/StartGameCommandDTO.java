package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BoardSizeDTO;

/**
 * WebSocket DTO for starting a game with specified configuration.
 * This DTO includes the board size, treasure card count, total bonus count, and game duration.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record StartGameCommandDTO(
    @NotNull(message = "Board size is required")
    @Valid
    BoardSizeDTO boardSize,

    @Min(value = 2, message = "Must have at least 2 treasure cards")
    @Max(value = 24, message = "Cannot exceed 24 treasure cards")
    Integer treasureCardCount,

    @Min(value = 0, message = "Bonus count cannot be negative")
    Integer totalBonusCount,

    @Min(value = 0, message = "Game duration must be non-negative")
    Integer gameDurationInSeconds
) implements CommandDTO {

    @JsonCreator
    public StartGameCommandDTO(
            @JsonProperty("boardSize") BoardSizeDTO boardSize,
            @JsonProperty(value = "treasureCardCount", defaultValue = "24") Integer treasureCardCount,
            @JsonProperty(value = "totalBonusCount", defaultValue = "0") Integer totalBonusCount,
            @JsonProperty(value = "gameDurationInSeconds", defaultValue = "3600") Integer gameDurationInSeconds) {
        this.boardSize = boardSize;
        this.treasureCardCount = treasureCardCount != null ? treasureCardCount : 24;
        this.totalBonusCount = totalBonusCount != null ? totalBonusCount : 0;
        this.gameDurationInSeconds = gameDurationInSeconds != null ? gameDurationInSeconds : 3600;
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.START_GAME;
    }
}

