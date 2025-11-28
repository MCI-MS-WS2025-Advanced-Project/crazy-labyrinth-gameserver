package mci.dibse.crazylabyrinth.gameserver.validation;

import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementation of use-case specific validations.
 */
@Service
public class UseCaseValidationServiceImpl implements UseCaseValidationService {

    private final GameRuleValidationService gameRuleValidationService;
    private final ActionValidationService actionValidationService;

    public UseCaseValidationServiceImpl(
            GameRuleValidationService gameRuleValidationService,
            ActionValidationService actionValidationService) {
        this.gameRuleValidationService = gameRuleValidationService;
        this.actionValidationService = actionValidationService;
    }

    @Override
    public ValidationResult validatePushTile(
            String playerId,
            TurnContext turnContext,
            PushActionInfo lastPush,
            GameBoard gameBoard,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validatePushAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateNotReversePush(lastPush, rowOrColIndex, direction);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validatePushTarget(gameBoard, rowOrColIndex, direction, false);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validateTileEntrances(tileEntrances);
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateMovePawn(
            String playerId,
            TurnContext turnContext,
            PlayerState playerState,
            Coordinates targetCoordinates,
            GameBoard gameBoard,
            PathValidator pathValidator) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateMoveAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(playerState, playerId);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerHasPosition(playerState);
        if (!result.isValid()) {
            return result;
        }

        Coordinates currentPosition = playerState.getCurrentPosition();
        result = actionValidationService.validatePathExists(
            gameBoard, currentPosition, targetCoordinates, pathValidator::isPathValid);
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateUseBeam(
            String playerId,
            TurnContext turnContext,
            PlayerState playerState,
            Coordinates targetCoordinates,
            GameBoard gameBoard) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateBonusUsageAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(playerState, playerId);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerHasBonus(playerState, BonusType.BEAM);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validateCoordinatesInBounds(gameBoard, targetCoordinates);
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateUseSwap(
            String playerId,
            TurnContext turnContext,
            PlayerState playerState,
            PlayerState targetPlayer) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateBonusUsageAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(playerState, playerId);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerHasBonus(playerState, BonusType.SWAP);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(targetPlayer, "target player");
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateUsePushFixed(
            String playerId,
            TurnContext turnContext,
            PlayerState playerState,
            GameBoard gameBoard,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateBonusUsageAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(playerState, playerId);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerHasBonus(playerState, BonusType.PUSH_FIXED);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validatePushTarget(gameBoard, rowOrColIndex, direction, true);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validateTileEntrances(tileEntrances);
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }

    @Override
    public ValidationResult validateUsePushTwice(
            String playerId,
            TurnContext turnContext,
            PlayerState playerState) {

        ValidationResult result = gameRuleValidationService.validatePlayerTurn(playerId, turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = gameRuleValidationService.validateBonusUsageAllowed(turnContext);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerExists(playerState, playerId);
        if (!result.isValid()) {
            return result;
        }

        result = actionValidationService.validatePlayerHasBonus(playerState, BonusType.PUSH_TWICE);
        if (!result.isValid()) {
            return result;
        }

        return ValidationResult.success();
    }
}

