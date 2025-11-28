package mci.dibse.crazylabyrinth.gameserver.validation;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

/**
 * Service for validating specific action preconditions.
 */
public interface ActionValidationService {

    /**
     * Validate if tile entrances are valid.
     */
    ValidationResult validateTileEntrances(List<Direction> entrances);

    /**
     * Validate if a player has a specific bonus.
     */
    ValidationResult validatePlayerHasBonus(PlayerState playerState, BonusType bonusType);

    /**
     * Validate if coordinates are within board bounds.
     */
    ValidationResult validateCoordinatesInBounds(GameBoard gameBoard, Coordinates coordinates);

    /**
     * Validate if a player exists.
     */
    ValidationResult validatePlayerExists(PlayerState playerState, String playerId);

    /**
     * Validate if a player has a valid current position.
     */
    ValidationResult validatePlayerHasPosition(PlayerState playerState);

    /**
     * Validate if a path between two coordinates is valid.
     */
    ValidationResult validatePathExists(
        GameBoard gameBoard,
        Coordinates from,
        Coordinates to,
        PathValidator pathValidator
    );

    /**
     * Functional interface for path validation logic.
     */
    @FunctionalInterface
    interface PathValidator {
        boolean isPathValid(GameBoard gameBoard, Coordinates from, Coordinates to);
    }
}

