package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

//TODO: JAVA DOCS ergänzen und überarbeiten
/**
 * Represents an AI decision for a game turn.
 * Contains the calculated push and move actions that the AI wants to execute.
 */
public class AiDecision {

    private final PushDecision pushDecision;
    private final MoveDecision moveDecision;
    private final BonusDecision bonusDecision;
    private final PushDecision secondPushDecision;
    private final DecisionType type;

    /**
     * Creates a full turn decision with both push and move.
     * @param pushDecision the tile push decision
     * @param moveDecision the pawn move decision
     */
    public AiDecision(PushDecision pushDecision, MoveDecision moveDecision) {
        this.pushDecision = pushDecision;
        this.moveDecision = moveDecision;
        this.type = DecisionType.FULL_TURN;
        this.bonusDecision = null;
        this.secondPushDecision = null;
    }

    /**
     * Creates a move-only decision.
     * @param moveDecision the pawn move decision
     */
    public AiDecision(MoveDecision moveDecision) {
        this.pushDecision = null;
        this.moveDecision = moveDecision;
        this.type = DecisionType.MOVE_ONLY;
        this.bonusDecision = null;
        this.secondPushDecision = null;
    }


    public AiDecision(BonusDecision bonusDecision, MoveDecision moveDecision) {
        this.pushDecision = null;
        this.bonusDecision = bonusDecision;
        this.moveDecision = moveDecision;
        this.type = DecisionType.BONUS_TURN;
        this.secondPushDecision = null;
    }

    public AiDecision(PushDecision firstPush, BonusDecision bonusDecision, PushDecision secondPush, MoveDecision moveDecision) {
        this.pushDecision = firstPush;
        this.bonusDecision = bonusDecision;
        this.secondPushDecision = secondPush;
        this.moveDecision = moveDecision;
        this.type = DecisionType.PUSH_TWICE_TURN;
    }

    public PushDecision getSecondPushDecision() {
        return secondPushDecision;
    }

    public boolean isPushTwiceTurn() {
        return type == DecisionType.PUSH_TWICE_TURN;
    }


    public BonusDecision getBonusDecision() { return bonusDecision; }

    public boolean isBonusTurn() { return type == DecisionType.BONUS_TURN; }

    /**
     * Gets the push decision.
     * @return push decision, or null if move-only
     */
    public PushDecision getPushDecision() {
        return pushDecision;
    }

    /**
     * Gets the move decision.
     * @return move decision
     */
    public MoveDecision getMoveDecision() {
        return moveDecision;
    }

    /**
     * Gets the decision type.
     * @return decision type
     */
    public DecisionType getType() {
        return type;
    }

    /**
     * Checks if this is a full turn decision.
     * @return true if includes both push and move
     */
    public boolean isFullTurn() {
        return type == DecisionType.FULL_TURN;
    }

    /**
     * Checks if this is a move-only decision.
     * @return true if only includes move
     */
    public boolean isMoveOnly() {
        return type == DecisionType.MOVE_ONLY;
    }

    /**
     * Type of AI decision.
     */
    public enum DecisionType {
        /** Full turn with push and move */
        FULL_TURN,
        /** Move only (after disconnection or timeout) */
        MOVE_ONLY,
        /** Turn with a Bonus */
        BONUS_TURN,
        /** Turn with a push twice Bonus */
        PUSH_TWICE_TURN
    }

    /**
     * Immutable value object for push decision.
     */
    public static class PushDecision {
        private final int pushIndex;
        private final Direction pushDirection;
        private final int rotations;

        /**
         * Creates a push decision.
         * @param pushIndex the board index to push
         * @param pushDirection the direction to push
         * @param rotations number of 90-degree clockwise rotations for spare tile
         */
        public PushDecision(int pushIndex, Direction pushDirection, int rotations) {
            this.pushIndex = pushIndex;
            this.pushDirection = pushDirection;
            this.rotations = rotations;
        }

        public int getPushIndex() {
            return pushIndex;
        }

        public Direction getPushDirection() {
            return pushDirection;
        }

        public int getRotations() {
            return rotations;
        }
    }

    /**
     * Immutable value object for move decision.
     */
    public static class MoveDecision {
        private final Coordinates target;

        /**
         * Creates a move decision.
         * @param target the target coordinates to move to
         */
        public MoveDecision(Coordinates target) {
            this.target = target;
        }

        public Coordinates getTarget() {
            return target;
        }
    }


    public static class BonusDecision {
        private final BonusType bonusType;
        private final Coordinates beamTarget;

        private final Integer pushFixedIndex;
        private final Direction pushFixedDirection;
        private final Integer rotations;

        private final String swapTargetPlayerId;

        private BonusDecision(
                BonusType bonusType,
                Coordinates beamTarget,
                Integer pushFixedIndex,
                Direction pushFixedDirection,
                Integer rotations,
                String swapTargetPlayerId
        ) {
            this.bonusType = bonusType;
            this.beamTarget = beamTarget;
            this.pushFixedIndex = pushFixedIndex;
            this.pushFixedDirection = pushFixedDirection;
            this.rotations = rotations;
            this.swapTargetPlayerId = swapTargetPlayerId;
        }

        public BonusType getBonusType() {
            return bonusType;
        }

        public Coordinates getBeamTarget() {
            return beamTarget;
        }

        public Integer getPushFixedIndex() {
            return pushFixedIndex;
        }

        public Direction getPushFixedDirection() {
            return pushFixedDirection;
        }

        public Integer getRotations() {
            return rotations;
        }

        public String getSwapTargetPlayerId() {
            return swapTargetPlayerId;
        }

        public static BonusDecision beam(Coordinates target) {
            return new BonusDecision(BonusType.BEAM, target, null, null, null, null);
        }

        public static BonusDecision pushFixed(int index, Direction direction, int rotations) {
            return new BonusDecision(BonusType.PUSH_FIXED, null, index, direction, rotations, null);
        }

        public static BonusDecision swap(String targetPlayerId) {
            return new BonusDecision(BonusType.SWAP, null, null, null, null, targetPlayerId);
        }

        public static BonusDecision pushTwice() {
            return new BonusDecision(BonusType.PUSH_TWICE, null, null, null, null, null);
        }
    }

}
