package mci.dibse.crazylabyrinth.gameserver.message.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;

@Data
@EqualsAndHashCode(callSuper = true)
public class ActionErrorEvent extends Event {
    private ErrorCode errorCode;
    private String message;

    public ActionErrorEvent() {
        super(null);
    }

    public ActionErrorEvent(ErrorCode errorCode, String message) {
        super(EventType.ACTION_ERROR);
        this.errorCode = errorCode;
        this.message = message;
    }
}
