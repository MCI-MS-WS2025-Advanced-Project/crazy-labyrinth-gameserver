package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;

@Data
public class ValidationResult {
    private final boolean valid;
    private final ErrorCode errorCode;
    private final String errorMessage;

    private ValidationResult(boolean valid, ErrorCode errorCode, String errorMessage) {
        this.valid = valid;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public static ValidationResult success() {
        return new ValidationResult(true, null, null);
    }

    public static ValidationResult failure(ErrorCode errorCode, String errorMessage) {
        return new ValidationResult(false, errorCode, errorMessage);
    }
}
