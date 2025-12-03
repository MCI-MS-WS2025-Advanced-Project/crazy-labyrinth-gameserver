package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Command for pushing a tile into the board.
 * Matches API spec PushTileCommandPayload.
 * <p>
 * Addresses Issue #3.1: Missing Validation Layer
 * </p>
 */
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
     * Constructor for Jackson deserialization.
     * Accepts String values from JSON and converts them to Direction enums.
     * This keeps the application layer free from infrastructure dependencies.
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
     * Parses a direction string to Direction enum with clear error messages.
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

    @Override
    public CommandType getType() {
        return CommandType.PUSH_TILE;
    }
}
