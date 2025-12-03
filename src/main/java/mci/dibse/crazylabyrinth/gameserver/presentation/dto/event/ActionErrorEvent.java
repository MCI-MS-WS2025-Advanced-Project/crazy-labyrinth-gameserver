package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

/**
 * Presentation event sent to a client when an action fails.
 * <p>
 * Contains an error code and message explaining why the requested action could not be executed.
 * Sent only to the client that initiated the failed action.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActionErrorEvent extends Event {
    /**
     * The error code indicating the type of failure.
     */
    private ErrorCode errorCode;

    /**
     * The error message describing the failure in detail.
     */
    private String message;

    /**
     * Constructs an ActionErrorEvent for deserialization.
     */
    public ActionErrorEvent() {
        super(EventType.ACTION_ERROR);
    }

    /**
     * Constructs an ActionErrorEvent with error information.
     * @param errorCode the error code indicating the type of failure
     * @param message the error message describing the failure
     */
    public ActionErrorEvent(ErrorCode errorCode, String message) {
        super(EventType.ACTION_ERROR);
        this.errorCode = errorCode;
        this.message = message;
    }
}
