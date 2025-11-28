package mci.dibse.crazylabyrinth.gameserver.validation;

import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of game rule validation.
 */
@Service
public class GameRuleValidationServiceImpl implements GameRuleValidationService {

    private static final Logger log = LoggerFactory.getLogger(GameRuleValidationServiceImpl.class);

    @Override
    public ValidationResult validatePlayerTurn(String playerId, TurnContext turnContext) {
        if (turnContext == null) {
            log.debug("Turn context is null - no active turn");
            return ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "No active turn");
        }

        if (!playerId.equals(turnContext.getPlayerId())) {
            log.debug("Player {} tried to act when it's player {}'s turn",
                playerId, turnContext.getPlayerId());
            return ValidationResult.failure(ErrorCode.NOT_YOUR_TURN, "Not your turn");
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePushAllowed(TurnContext turnContext) {
        if (turnContext == null) {
            return ValidationResult.failure(ErrorCode.INVALID_PUSH, "Turn context not initialized");
        }

        if (!turnContext.canPush()) {
            log.debug("Push not allowed in current turn state: {}", turnContext);
            return ValidationResult.failure(
                ErrorCode.INVALID_PUSH,
                "Cannot push tile in current turn state"
            );
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateMoveAllowed(TurnContext turnContext) {
        if (turnContext == null) {
            return ValidationResult.failure(ErrorCode.INVALID_MOVE, "Turn context not initialized");
        }

        if (!turnContext.canMove()) {
            log.debug("Move not allowed - must push first: {}", turnContext);
            return ValidationResult.failure(
                ErrorCode.INVALID_MOVE,
                "Cannot move pawn - must push tile first"
            );
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateBonusUsageAllowed(TurnContext turnContext) {
        if (turnContext == null) {
            return ValidationResult.failure(
                ErrorCode.BONUS_NOT_AVAILABLE,
                "Turn context not initialized"
            );
        }

        if (!turnContext.canUseBonus()) {
            log.debug("Bonus usage not allowed in current turn state: {}", turnContext);
            return ValidationResult.failure(
                ErrorCode.BONUS_NOT_AVAILABLE,
                "Cannot use bonus in current turn state"
            );
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateNotReversePush(
            PushActionInfo lastPush,
            int rowOrColIndex,
            Direction direction) {

        if (lastPush == null) {
            return ValidationResult.success();
        }

        if (lastPush.getRowOrColIndex() != rowOrColIndex) {
            return ValidationResult.success();
        }

        // Check if the direction is opposite
        boolean isReverse = (lastPush.getDirection() == Direction.UP && direction == Direction.DOWN) ||
                           (lastPush.getDirection() == Direction.DOWN && direction == Direction.UP) ||
                           (lastPush.getDirection() == Direction.LEFT && direction == Direction.RIGHT) ||
                           (lastPush.getDirection() == Direction.RIGHT && direction == Direction.LEFT);

        if (isReverse) {
            log.debug("Push would reverse last push at row/col {}", rowOrColIndex);
            return ValidationResult.failure(ErrorCode.INVALID_PUSH, "Cannot reverse the last push");
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validatePushTarget(
            GameBoard gameBoard,
            int rowOrColIndex,
            Direction direction,
            boolean allowFixed) {

        if (gameBoard == null) {
            return ValidationResult.failure(ErrorCode.GENERAL, "Game board not initialized");
        }

        switch (direction) {
            case UP:
            case DOWN:
                // Pushing vertically - rowOrColIndex is a column index
                if (rowOrColIndex < 0 || rowOrColIndex >= gameBoard.getCols()) {
                    log.debug("Invalid column index: {}", rowOrColIndex);
                    return ValidationResult.failure(
                        ErrorCode.INVALID_PUSH,
                        "Column index out of bounds"
                    );
                }
                if (!allowFixed && rowOrColIndex % 2 == 0) {
                    log.debug("Cannot push fixed column: {}", rowOrColIndex);
                    return ValidationResult.failure(
                        ErrorCode.INVALID_PUSH,
                        "Cannot push fixed tiles (even columns)"
                    );
                }
                break;

            case LEFT:
            case RIGHT:
                // Pushing horizontally - rowOrColIndex is a row index
                if (rowOrColIndex < 0 || rowOrColIndex >= gameBoard.getRows()) {
                    log.debug("Invalid row index: {}", rowOrColIndex);
                    return ValidationResult.failure(
                        ErrorCode.INVALID_PUSH,
                        "Row index out of bounds"
                    );
                }
                if (!allowFixed && rowOrColIndex % 2 == 0) {
                    log.debug("Cannot push fixed row: {}", rowOrColIndex);
                    return ValidationResult.failure(
                        ErrorCode.INVALID_PUSH,
                        "Cannot push fixed tiles (even rows)"
                    );
                }
                break;

            default:
                return ValidationResult.failure(ErrorCode.INVALID_PUSH, "Invalid direction");
        }

        return ValidationResult.success();
    }
}

