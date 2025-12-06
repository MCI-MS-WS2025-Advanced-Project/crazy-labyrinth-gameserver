package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCodeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventTypeDTO;

/**
 * Presentation event sent to a client when an action fails.
 * <p>
 * Contains an error code and message explaining why the requested action could not be executed.
 * Sent only to the client that initiated the failed action.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActionErrorEventDTO extends EventDTO {
    /**
     * The error code indicating the type of failure.
     */
    private ErrorCodeDTO errorCodeDTO;

    /**
     * The error message describing the failure in detail.
     */
    private String message;

    /**
     * Constructs an ActionErrorEvent for deserialization.
     */
    public ActionErrorEventDTO() {
        super(EventTypeDTO.ACTION_ERROR);
    }

    /**
     * Constructs an ActionErrorEvent with error information.
     * @param errorCodeDTO the error code indicating the type of failure
     * @param message the error message describing the failure
     */
    public ActionErrorEventDTO(ErrorCodeDTO errorCodeDTO, String message) {
        super(EventTypeDTO.ACTION_ERROR);
        this.errorCodeDTO = errorCodeDTO;
        this.message = message;
    }
}
