package mci.dibse.crazylabyrinth.gameserver.validation;

import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;

/**
 * Service for validating game rules (turn order, state transitions, board rules).
 */
public interface GameRuleValidationService {

    /**
     * Validate if a player can perform an action (it's their turn).
     */
    ValidationResult validatePlayerTurn(String playerId, TurnContext turnContext);

    /**
     * Validate if a push action is allowed in the current turn state.
     */
    ValidationResult validatePushAllowed(TurnContext turnContext);

    /**
     * Validate if a move action is allowed in the current turn state.
     */
    ValidationResult validateMoveAllowed(TurnContext turnContext);

    /**
     * Validate if a bonus can be used in the current turn state.
     */
    ValidationResult validateBonusUsageAllowed(TurnContext turnContext);

    /**
     * Validate if a push would reverse the last push.
     */
    ValidationResult validateNotReversePush(
        PushActionInfo lastPush,
        int rowOrColIndex,
        Direction direction
    );

    /**
     * Validate if a push target (row/col and direction) is valid.
     */
    ValidationResult validatePushTarget(
        GameBoard gameBoard,
        int rowOrColIndex,
        Direction direction,
        boolean allowFixed
    );
}

