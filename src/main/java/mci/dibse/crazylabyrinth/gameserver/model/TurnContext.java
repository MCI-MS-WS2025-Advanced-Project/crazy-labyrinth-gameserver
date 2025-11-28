package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;

@Data
public class TurnContext {
    private String playerId;
    private TurnState turnState;
    private boolean hasPushed;
    private boolean hasMoved;
    private boolean hasUsedBonus;
    private boolean canPushTwice; // Active when PUSH_TWICE bonus is used
    private int pushCount; // Tracks number of pushes this turn

    public TurnContext(String playerId) {
        this.playerId = playerId;
        reset();
    }

    /**
     * Reset the turn context for a new turn.
     */
    public void reset() {
        this.turnState = TurnState.WAITING_FOR_PUSH;
        this.hasPushed = false;
        this.hasMoved = false;
        this.hasUsedBonus = false;
        this.canPushTwice = false;
        this.pushCount = 0;
    }

    /**
     * Check if the player can push a tile in the current state.
     */
    public boolean canPush() {
        if (canPushTwice) {
            return pushCount < 2 && !hasMoved;
        }
        return !hasPushed && !hasMoved;
    }

    /**
     * Check if the player can move their pawn in the current state.
     */
    public boolean canMove() {
        return hasPushed && !hasMoved;
    }

    /**
     * Check if the player can use a bonus in the current state.
     * Bonuses can be used before pushing (except PUSH_TWICE which affects pushing).
     */
    public boolean canUseBonus() {
        return !hasUsedBonus && !hasMoved;
    }


    public void incrementPushCount() {
        this.pushCount++;
    }
}
