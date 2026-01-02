package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;

/**
 * WebSocket DTO for using the Push Fixed bonus to push a normally fixed row or column.
 * This DTO includes the row or column index, the direction of the push, and the tile entrances.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsePushFixedCommandDTO(
    @NotNull(message = "Row/column index is required")
    Integer rowOrColIndex,

    @NotNull(message = "Direction cannot be null")
    Direction direction,

    @NotNull(message = "Tile entrances cannot be null")
    @NotEmpty(message = "Tile must have at least one entrance")
    List<@NotNull Direction> tileEntrances
) implements CommandDTO {

    @JsonCreator
    public UsePushFixedCommandDTO(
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
    public CommandTypeDTO getType() {
        return CommandTypeDTO.USE_PUSH_FIXED;
    }
}

