package mci.dibse.crazylabyrinth.gameserver.validation;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of action validation.
 */
@Service
public class ActionValidationServiceImpl implements ActionValidationService {

    private static final Logger log = LoggerFactory.getLogger(ActionValidationServiceImpl.class);

    @Override
    public ValidationResult validateTileEntrances(List<Direction> entrances) {
        if (entrances == null || entrances.isEmpty()) {
            log.debug("Tile entrances are null or empty");
            return ValidationResult.failure(ErrorCode.GENERAL, "Tile entrances cannot be empty");
        }
        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePlayerHasBonus(PlayerState playerState, BonusType bonusType) {
        if (playerState == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Player state is null");
        }

        if (!playerState.getAvailableBonuses().contains(bonusType)) {
            log.debug("Player {} does not have {} bonus", playerState.getId(), bonusType);
            return ValidationResult.failure(
                    ErrorCode.BONUS_NOT_AVAILABLE, "Player does not have " + bonusType + " bonus");
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateCoordinatesInBounds(
            GameBoard gameBoard, Coordinates coordinates) {
        if (gameBoard == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Game board is null");
        }

        if (coordinates == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Coordinates are null");
        }

        if (coordinates.getX() < 0
                || coordinates.getX() >= gameBoard.getCols()
                || coordinates.getY() < 0
                || coordinates.getY() >= gameBoard.getRows()) {
            log.debug(
                    "Coordinates {} are out of bounds for board {}x{}",
                    coordinates,
                    gameBoard.getRows(),
                    gameBoard.getCols());
            return ValidationResult.failure(ErrorCode.GENERAL, "Coordinates out of bounds");
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePlayerExists(PlayerState playerState, String playerId) {
        if (playerState == null) {
            log.warn("Player {} not found", playerId);
            return ValidationResult.failure(ErrorCode.GENERAL, "Player not found");
        }
        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePlayerHasPosition(PlayerState playerState) {
        if (playerState == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Player state is null");
        }

        if (playerState.getCurrentPosition() == null) {
            log.error("Player {} has null position", playerState.getId());
            return ValidationResult.failure(ErrorCode.GENERAL, "Player position is null");
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePathExists(
            GameBoard gameBoard, Coordinates from, Coordinates to, PathValidator pathValidator) {

        if (pathValidator == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Path validator is null");
        }

        if (!pathValidator.isPathValid(gameBoard, from, to)) {
            log.debug("No valid path from {} to {}", from, to);
            return ValidationResult.failure(
                    ErrorCode.INVALID_MOVE, "No valid path to target position");
        }

        return ValidationResult.success();
    }
}
