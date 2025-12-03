package mci.dibse.crazylabyrinth.gameserver.presentation.dto.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ActionErrorEvent extends Event {
    private ErrorCode errorCode;
    private String message;

    public ActionErrorEvent() {super(EventType.ACTION_ERROR);}

    public ActionErrorEvent(ErrorCode errorCode, String message) {
        super(EventType.ACTION_ERROR);
        this.errorCode = errorCode;
        this.message = message;
    }
}
