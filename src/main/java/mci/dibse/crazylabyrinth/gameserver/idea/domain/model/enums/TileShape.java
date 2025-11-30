package mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Enum representing the possible shapes of tiles in the Crazy Labyrinth game.
 * <p>
 * Each shape defines its valid entrance permutations for orientation validation.
 * Provides logic to check if a given set of directions matches a valid orientation for the shape.
 * </p>
 */
@Getter
public enum TileShape {
    /** L-shaped tile with four valid orientations. */
    L_SHAPE(List.of(
            Set.of(Direction.UP, Direction.RIGHT),
            Set.of(Direction.RIGHT, Direction.DOWN),
            Set.of(Direction.DOWN, Direction.LEFT),
            Set.of(Direction.LEFT, Direction.UP)
    )),

    /** T-shaped tile with four valid orientations. */
    T_SHAPE(List.of(
            Set.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT), // Point Down
            Set.of(Direction.UP, Direction.LEFT, Direction.DOWN),    // Point Left
            Set.of(Direction.UP, Direction.LEFT, Direction.RIGHT),   // Point Up
            Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN)    // Point Right
    )),

    /** I-shaped tile with two valid orientations. */
    I_SHAPE(List.of(
            Set.of(Direction.UP, Direction.DOWN),
            Set.of(Direction.LEFT, Direction.RIGHT)
    ));

    /** List of valid entrance permutations for the shape. */
    private final List<Set<Direction>> validPermutations;

    /**
     * Constructs a TileShape with its valid entrance permutations.
     * @param validPermutations list of valid entrance sets for the shape
     */
    TileShape(List<Set<Direction>> validPermutations) {
        this.validPermutations = validPermutations;
    }

    /**
     * Checks if the provided directions match a valid orientation for this shape.
     * @param inputs list of directions to validate
     * @return true if the input matches a valid permutation, false otherwise
     */
    public boolean isValidOrientation(List<Direction> inputs) {
        Set<Direction> inputSet = new HashSet<>(inputs);
        return validPermutations.contains(inputSet);
    }
}