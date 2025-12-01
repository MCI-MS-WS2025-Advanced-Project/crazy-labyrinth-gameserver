package mci.dibse.crazylabyrinth.gameserver.domain.exception;

import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.ErrorCode;

/**
 * Exception thrown when it's not the player's turn to act.
 * Part of domain exceptions with proper error code.
 */
public class NotYourTurnException extends GameException {

    public NotYourTurnException(String message) {
        super(ErrorCode.NOT_YOUR_TURN, message);
    }
}

