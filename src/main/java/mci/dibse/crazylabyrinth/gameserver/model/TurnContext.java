package mci.dibse.crazylabyrinth.gameserver.model;

import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;

/**
 * Tracks the state of the current turn for a player.
 */
public class TurnContext {
    private String playerId;
    private TurnState turnState;
    private boolean hasPushed;
    private boolean hasMoved;
    private boolean hasUsedBonus;
    private boolean canPushTwice; // Active when PUSH_TWICE bonus is used
    private int pushCount; // Tracks number of pushes this turn

    public TurnContext() {
    }

    public TurnContext(String playerId) {
        this.playerId = playerId;
        this.turnState = TurnState.WAITING_FOR_PUSH;
        this.hasPushed = false;
        this.hasMoved = false;
        this.hasUsedBonus = false;
        this.canPushTwice = false;
        this.pushCount = 0;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public TurnState getTurnState() {
        return turnState;
    }

    public void setTurnState(TurnState turnState) {
        this.turnState = turnState;
    }

    public boolean hasPushed() {
        return hasPushed;
    }

    public void setHasPushed(boolean hasPushed) {
        this.hasPushed = hasPushed;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public boolean hasUsedBonus() {
        return hasUsedBonus;
    }

    public void setHasUsedBonus(boolean hasUsedBonus) {
        this.hasUsedBonus = hasUsedBonus;
    }

    public boolean canPushTwice() {
        return canPushTwice;
    }

    public void setCanPushTwice(boolean canPushTwice) {
        this.canPushTwice = canPushTwice;
    }

    public int getPushCount() {
        return pushCount;
    }

    public void setPushCount(int pushCount) {
        this.pushCount = pushCount;
    }

    public void incrementPushCount() {
        this.pushCount++;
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

    @Override
    public String toString() {
        return "TurnContext{" +
               "playerId='" + playerId + '\'' +
               ", turnState=" + turnState +
               ", hasPushed=" + hasPushed +
               ", hasMoved=" + hasMoved +
               ", hasUsedBonus=" + hasUsedBonus +
               ", canPushTwice=" + canPushTwice +
               ", pushCount=" + pushCount +
               '}';
    }
}

