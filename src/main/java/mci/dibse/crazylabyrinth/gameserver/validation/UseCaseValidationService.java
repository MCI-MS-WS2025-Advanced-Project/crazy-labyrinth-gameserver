package mci.dibse.crazylabyrinth.gameserver.validation;

import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import java.util.List;

/**
 * Service for use-case specific validations that combine multiple validation rules.
 * This layer sits between GameService and the low-level validation services.
 */
public interface UseCaseValidationService {

    /**
     * Validate all requirements for pushing a tile.
     */
    ValidationResult validatePushTile(
        String playerId,
        TurnContext turnContext,
        PushActionInfo lastPush,
        GameBoard gameBoard,
        int rowOrColIndex,
        Direction direction,
        List<Direction> tileEntrances
    );

    /**
     * Validate all requirements for moving a pawn.
     */
    ValidationResult validateMovePawn(
        String playerId,
        TurnContext turnContext,
        PlayerState playerState,
        Coordinates targetCoordinates,
        GameBoard gameBoard,
        PathValidator pathValidator
    );

    /**
     * Validate all requirements for using the BEAM bonus.
     */
    ValidationResult validateUseBeam(
        String playerId,
        TurnContext turnContext,
        PlayerState playerState,
        Coordinates targetCoordinates,
        GameBoard gameBoard
    );

    /**
     * Validate all requirements for using the SWAP bonus.
     */
    ValidationResult validateUseSwap(
        String playerId,
        TurnContext turnContext,
        PlayerState playerState,
        PlayerState targetPlayer
    );

    /**
     * Validate all requirements for using the PUSH_FIXED bonus.
     */
    ValidationResult validateUsePushFixed(
        String playerId,
        TurnContext turnContext,
        PlayerState playerState,
        GameBoard gameBoard,
        int rowOrColIndex,
        Direction direction,
        List<Direction> tileEntrances
    );

    /**
     * Validate all requirements for using the PUSH_TWICE bonus.
     */
    ValidationResult validateUsePushTwice(
        String playerId,
        TurnContext turnContext,
        PlayerState playerState
    );

    /**
     * Functional interface for path validation logic.
     */
    @FunctionalInterface
    interface PathValidator {
        boolean isPathValid(GameBoard gameBoard, Coordinates from, Coordinates to);
    }
}

