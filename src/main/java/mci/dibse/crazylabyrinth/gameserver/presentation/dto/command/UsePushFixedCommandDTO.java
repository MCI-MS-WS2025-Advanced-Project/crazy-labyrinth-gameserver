package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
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
    Direction direction
) implements CommandDTO {

    @JsonCreator
    public UsePushFixedCommandDTO(
            @JsonProperty("rowOrColIndex") Integer rowOrColIndex,
            @JsonProperty("direction") String directionStr) {
        this(
            rowOrColIndex,
            parseDirection(directionStr, "direction")
        );
    }

    private static Direction parseDirection(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }

        String sanitized = value.trim().replaceAll("[^a-zA-Z]", "");

        try {
            return Direction.valueOf(sanitized.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid " + fieldName + ": '" + sanitized + "'. Must be one of: UP, DOWN, LEFT, RIGHT",
                e
            );
        }
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.USE_PUSH_FIXED;
    }
}

