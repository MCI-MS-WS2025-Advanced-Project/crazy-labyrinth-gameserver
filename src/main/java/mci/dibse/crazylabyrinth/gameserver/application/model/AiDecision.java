package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Immutable value object representing an AI decision for a game turn.
 * <p>
 * This is an application-layer model because AI decision-making is an
 * application concern, not a core domain concept. The domain only cares
 * about valid game moves, not about who calculates them or how.
 * </p>
 * <p>
 * Contains the calculated push and move actions that the AI wants to execute.
 * This separates the AI decision calculation from the execution.
 * </p>
 */
public class AiDecision {

    private final PushDecision pushDecision;
    private final MoveDecision moveDecision;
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
    }

    /**
     * Creates a move-only decision.
     * @param moveDecision the pawn move decision
     */
    public AiDecision(MoveDecision moveDecision) {
        this.pushDecision = null;
        this.moveDecision = moveDecision;
        this.type = DecisionType.MOVE_ONLY;
    }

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
        MOVE_ONLY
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
}

