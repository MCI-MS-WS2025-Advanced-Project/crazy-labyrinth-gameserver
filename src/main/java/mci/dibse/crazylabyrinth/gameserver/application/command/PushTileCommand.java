package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Represents a command for pushing a tile into the board.
 * This command includes the row or column index, the direction of the push, and the tile entrances.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PushTileCommand(
    @NotNull(message = "Row/column index is required")
    Integer rowOrColIndex,

    @NotNull(message = "Direction cannot be null")
    Direction direction,

    @NotNull(message = "Tile entrances cannot be null")
    @NotEmpty(message = "Tile must have at least one entrance")
    @Size(min = 1, message = "Tile must have at least one entrance")
    List<@NotNull Direction> tileEntrances
) implements Command {

    /**
     * Constructs a PushTileCommand with the specified parameters.
     *
     * @param rowOrColIndex the row or column index for the push
     * @param direction the direction of the push
     * @param tileEntrances the entrances of the tile being pushed
     */
    @JsonCreator
    public PushTileCommand(
            @JsonProperty("rowOrColIndex") Integer rowOrColIndex,
            @JsonProperty("direction") String directionStr,
            @JsonProperty("tileEntrances") List<String> tileEntranceStrs) {
        this(
            rowOrColIndex,
            parseDirection(directionStr, "direction"),
            tileEntranceStrs == null ? null :
                tileEntranceStrs.stream()
                    .map(s -> parseDirection(s, "tileEntrances"))
                    .toList()
        );
    }

    /**
     * Parses a direction string to a Direction enum.
     *
     * @param value the string value to parse
     * @param fieldName the field name for error messages
     * @return the parsed Direction
     * @throws IllegalArgumentException if the value is invalid
     */
    private static Direction parseDirection(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        try {
            return Direction.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid " + fieldName + ": '" + value + "'. Must be one of: UP, DOWN, LEFT, RIGHT",
                e
            );
        }
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.PUSH_TILE
     */
    @Override
    public CommandType getType() {
        return CommandType.PUSH_TILE;
    }
}
