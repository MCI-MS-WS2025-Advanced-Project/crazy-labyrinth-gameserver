package mci.dibse.crazylabyrinth.gameserver.message.event;

import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.EventType;
import java.util.Objects;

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

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ActionErrorEvent that = (ActionErrorEvent) o;
        return errorCode == that.errorCode &&
               Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), errorCode, message);
    }

    @Override
    public String toString() {
        return "ActionErrorEvent{" +
               "errorCode=" + errorCode +
               ", message='" + message + '\'' +
               ", type=" + getType() +
               '}';
    }
}

