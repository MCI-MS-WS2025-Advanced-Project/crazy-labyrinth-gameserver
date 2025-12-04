package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;

/**
 * Represents a command for starting a game with specified configuration.
 * This command includes the board size, treasure card count, total bonus count, and game duration.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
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

    /**
     * Constructs a StartGameCommand with the specified parameters.
     *
     * @param boardSize the size of the game board
     * @param treasureCardCount the number of treasure cards
     * @param totalBonusCount the total number of bonuses
     * @param gameDurationInSeconds the duration of the game in seconds
     */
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

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.START_GAME
     */
    @Override
    public CommandType getType() {
        return CommandType.START_GAME;
    }
}
