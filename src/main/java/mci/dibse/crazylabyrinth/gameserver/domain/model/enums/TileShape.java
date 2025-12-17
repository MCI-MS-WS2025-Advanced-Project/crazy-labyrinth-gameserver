package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

import lombok.Getter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Enumeration representing the three possible tile shapes in the Crazy Labyrinth game.
 * <p>
 * Each tile shape defines the valid entrance permutations (rotations) for that tile type.
 * Tiles can be rotated to different orientations, but only certain entrance combinations
 * are valid for each shape.
 * </p>
 */
@Getter
public enum TileShape {

    /**
     * L-shaped tile with two perpendicular paths.
     * Supports four possible orientations (rotations by 90-degree increments).
     */
    L_SHAPE(List.of(
            Set.of(Direction.UP, Direction.RIGHT),
            Set.of(Direction.RIGHT, Direction.DOWN),
            Set.of(Direction.DOWN, Direction.LEFT),
            Set.of(Direction.LEFT, Direction.UP)
    )),

    /**
     * T-shaped tile with three paths meeting at a junction.
     * Supports four possible orientations (rotations by 90-degree increments).
     */
    T_SHAPE(List.of(
            Set.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT),
            Set.of(Direction.UP, Direction.LEFT, Direction.DOWN),
            Set.of(Direction.UP, Direction.LEFT, Direction.RIGHT),
            Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN)
    )),

    /**
     * I-shaped tile with two opposite paths forming a straight line.
     * Supports two possible orientations (horizontal and vertical).
     */
    I_SHAPE(List.of(
            Set.of(Direction.UP, Direction.DOWN),
            Set.of(Direction.LEFT, Direction.RIGHT)
    ));

    /**
     * List of valid entrance permutations for this tile shape.
     */
    private final List<Set<Direction>> validPermutations;

    /**
     * Constructs a TileShape with its valid entrance permutations.
     * @param validPermutations a list of valid entrance sets representing each possible orientation for this shape
     */
    TileShape(List<Set<Direction>> validPermutations) {
        this.validPermutations = validPermutations;
    }

    /**
     * Validates whether the provided entrance directions form a valid orientation for this tile shape.
     * <p>
     * Checks if the input directions match one of this shape's valid permutations.
     * </p>
     * @param inputs a list of directions to validate as a potential tile orientation
     * @return true if the input matches a valid permutation for this shape, false otherwise
     */
    public boolean isValidOrientation(List<Direction> inputs) {
        Set<Direction> inputSet = new HashSet<>(inputs);
        return validPermutations.contains(inputSet);
    }
}