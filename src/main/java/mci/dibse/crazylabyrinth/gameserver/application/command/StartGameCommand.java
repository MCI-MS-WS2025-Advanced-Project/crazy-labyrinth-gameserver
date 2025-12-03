package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;

/**
 * Command for starting a game with specified configuration.
 * Matches API spec StartGameCommandPayload.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
public record StartGameCommand(
    @NotNull(message = "Board size is required")
    @Valid
    BoardSize boardSize,

    @NotNull(message = "Treasure card count is required")
    @Min(value = 2, message = "Must have at least 2 treasure cards")
    @Max(value = 24, message = "Cannot exceed 24 treasure cards")
    Integer treasureCardCount,

    @Min(value = 0, message = "Bonus count cannot be negative")
    Integer totalBonusCount,

    Integer gameDurationInSeconds
) implements Command {

    @JsonCreator
    public StartGameCommand(
            @JsonProperty("boardSize") BoardSize boardSize,
            @JsonProperty(value = "treasureCardCount", defaultValue = "24") Integer treasureCardCount,
            @JsonProperty(value = "totalBonusCount", defaultValue = "0") Integer totalBonusCount,
            @JsonProperty("gameDurationInSeconds") Integer gameDurationInSeconds) {
        this.boardSize = boardSize;
        this.treasureCardCount = treasureCardCount != null ? treasureCardCount : 24;
        this.totalBonusCount = totalBonusCount != null ? totalBonusCount : 0;
        this.gameDurationInSeconds = gameDurationInSeconds;
    }

    @Override
    public CommandType getType() {
        return CommandType.START_GAME;
    }
}
