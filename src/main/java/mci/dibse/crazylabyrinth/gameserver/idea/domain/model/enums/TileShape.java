package mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums;

import lombok.Getter;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public enum TileShape {
    L_SHAPE(List.of(
            Set.of(Direction.UP, Direction.RIGHT),
            Set.of(Direction.RIGHT, Direction.DOWN),
            Set.of(Direction.DOWN, Direction.LEFT),
            Set.of(Direction.LEFT, Direction.UP)
    )),

    T_SHAPE(List.of(
            Set.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT), // Point Down
            Set.of(Direction.UP, Direction.LEFT, Direction.DOWN),    // Point Left
            Set.of(Direction.UP, Direction.LEFT, Direction.RIGHT),   // Point Up
            Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN)    // Point Right
    )),

    I_SHAPE(List.of(
            Set.of(Direction.UP, Direction.DOWN),
            Set.of(Direction.LEFT, Direction.RIGHT)
    ));

    private final List<Set<Direction>> validPermutations;

    TileShape(List<Set<Direction>> validPermutations) {
        this.validPermutations = validPermutations;
    }

    public boolean isValidOrientation(List<Direction> inputs) {
        Set<Direction> inputSet = new HashSet<>(inputs);
        return validPermutations.contains(inputSet);
    }
}