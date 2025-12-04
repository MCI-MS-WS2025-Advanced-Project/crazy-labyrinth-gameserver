package mci.dibse.crazylabyrinth.gameserver.application.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;

/**
 * Represents a command for moving a player's pawn to a target position.
 * This command includes the target coordinates for the move.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MovePawnCommand(
    @NotNull(message = "Target coordinates cannot be null")
    @Valid
    Coordinates targetCoordinates
) implements Command {

    /**
     * Constructs a MovePawnCommand with the specified target coordinates.
     *
     * @param targetCoordinates the target coordinates for the move
     */
    @JsonCreator
    public MovePawnCommand(@JsonProperty("targetCoordinates") Coordinates targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    /**
     * Retrieves the type of this command.
     *
     * @return the command type, which is CommandType.MOVE_PAWN
     */
    @Override
    public CommandType getType() {
        return CommandType.MOVE_PAWN;
    }
}
