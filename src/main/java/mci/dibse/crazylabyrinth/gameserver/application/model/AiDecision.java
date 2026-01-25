package mci.dibse.crazylabyrinth.gameserver.application.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

/**
 * Immutable container representing the AI's decision for the current turn.
 * <p>
 * Depending on {@link DecisionType}, an {@code AiDecision} can represent:
 * <ul>
 *   <li>a full turn with push + move ({@link DecisionType#FULL_TURN})</li>
 *   <li>a move-only decision ({@link DecisionType#MOVE_ONLY})</li>
 *   <li>a bonus action combined with a move ({@link DecisionType#BONUS_TURN})</li>
 *   <li>a push-twice bonus turn with two pushes + move ({@link DecisionType#PUSH_TWICE_TURN})</li>
 * </ul>
 * </p>
 *
 * <p>
 * The object is purely descriptive and contains no execution logic. Consumers are expected to interpret
 * the fields according to {@link #getType()} and execute the corresponding actions in the correct order.
 * </p>
 */
public class AiDecision {

    private final PushDecision pushDecision;
    private final MoveDecision moveDecision;
    private final BonusDecision bonusDecision;
    private final PushDecision secondPushDecision;
    private final DecisionType type;


    /**
     * Creates a full-turn decision consisting of one push and one move.
     *
     * @param pushDecision the push configuration (index, direction, rotations)
     * @param moveDecision the pawn move target
     */
    public AiDecision(PushDecision pushDecision, MoveDecision moveDecision) {
        this.pushDecision = pushDecision;
        this.moveDecision = moveDecision;
        this.type = DecisionType.FULL_TURN;
        this.bonusDecision = null;
        this.secondPushDecision = null;
    }


    /**
     * Creates a move-only decision (no push, no bonus).
     *
     * @param moveDecision the pawn move target
     */
    public AiDecision(MoveDecision moveDecision) {
        this.pushDecision = null;
        this.moveDecision = moveDecision;
        this.type = DecisionType.MOVE_ONLY;
        this.bonusDecision = null;
        this.secondPushDecision = null;
    }


    /**
     * Creates a bonus turn decision consisting of a bonus action and a move.
     * <p>
     * This is used for bonus types that do not require two pushes (e.g., BEAM, SWAP, PUSH_FIXED).
     * </p>
     *
     * @param bonusDecision the bonus usage description
     * @param moveDecision the pawn move target (may be the same as the bonus target, depending on bonus semantics)
     */
    public AiDecision(BonusDecision bonusDecision, MoveDecision moveDecision) {
        this.pushDecision = null;
        this.bonusDecision = bonusDecision;
        this.moveDecision = moveDecision;
        this.type = DecisionType.BONUS_TURN;
        this.secondPushDecision = null;
    }


    /**
     * Creates a push-twice bonus turn consisting of two pushes and a move.
     *
     * @param firstPush the first push configuration
     * @param bonusDecision the bonus decision (expected to be {@link BonusType#PUSH_TWICE})
     * @param secondPush the second push configuration
     * @param moveDecision the pawn move target after both pushes
     */
    public AiDecision(PushDecision firstPush, BonusDecision bonusDecision, PushDecision secondPush, MoveDecision moveDecision) {
        this.pushDecision = firstPush;
        this.bonusDecision = bonusDecision;
        this.secondPushDecision = secondPush;
        this.moveDecision = moveDecision;
        this.type = DecisionType.PUSH_TWICE_TURN;
    }


    /**
     * Returns the second push decision (only meaningful for {@link DecisionType#PUSH_TWICE_TURN}).
     *
     * @return the second push decision, or {@code null} if not a push-twice turn
     */
    public PushDecision getSecondPushDecision() {
        return secondPushDecision;
    }


    /**
     * Checks whether this decision represents a push-twice bonus turn.
     *
     * @return {@code true} if {@link #getType()} is {@link DecisionType#PUSH_TWICE_TURN}, otherwise {@code false}
     */
    public boolean isPushTwiceTurn() {
        return type == DecisionType.PUSH_TWICE_TURN;
    }


    /**
     * Returns the bonus decision if this turn includes a bonus action.
     *
     * @return the bonus decision, or {@code null} if no bonus is used
     */
    public BonusDecision getBonusDecision() { return bonusDecision; }


    /**
     * Checks whether this decision represents a bonus turn (single bonus action + move).
     *
     * @return {@code true} if {@link #getType()} is {@link DecisionType#BONUS_TURN}, otherwise {@code false}
     */
    public boolean isBonusTurn() { return type == DecisionType.BONUS_TURN; }


    /**
     * Returns the primary push decision.
     *
     * @return the push decision, or {@code null} if this is a move-only or bonus-only turn
     */
    public PushDecision getPushDecision() {
        return pushDecision;
    }


    /**
     * Returns the move decision.
     *
     * @return the move decision (never {@code null} for valid instances)
     */
    public MoveDecision getMoveDecision() {
        return moveDecision;
    }


    /**
     * Returns the type of this AI decision.
     *
     * @return the decision type determining which fields are relevant
     */
    public DecisionType getType() {
        return type;
    }


    /**
     * Checks whether this decision includes a push and a move.
     *
     * @return {@code true} if {@link #getType()} is {@link DecisionType#FULL_TURN}, otherwise {@code false}
     */
    public boolean isFullTurn() {
        return type == DecisionType.FULL_TURN;
    }


    /**
     * Checks whether this decision contains only a move.
     *
     * @return {@code true} if {@link #getType()} is {@link DecisionType#MOVE_ONLY}, otherwise {@code false}
     */
    public boolean isMoveOnly() {
        return type == DecisionType.MOVE_ONLY;
    }


    /**
     * Enumerates the supported shapes of an {@link AiDecision}.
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
     * Immutable value object describing a single push operation.
     * <p>
     * A push is defined by the insertion index, the push direction, and the number of clockwise 90° rotations
     * applied to the spare tile before insertion.
     * </p>
     */
    public static class PushDecision {
        private final int pushIndex;
        private final Direction pushDirection;
        private final int rotations;


        /**
         * Creates a push decision.
         *
         * @param pushIndex the row/column index to push at
         * @param pushDirection the direction of the push
         * @param rotations number of 90° clockwise rotations applied to the spare tile
         */
        public PushDecision(int pushIndex, Direction pushDirection, int rotations) {
            this.pushIndex = pushIndex;
            this.pushDirection = pushDirection;
            this.rotations = rotations;
        }


        /**
         * @return the push index
         */
        public int getPushIndex() {
            return pushIndex;
        }


        /**
         * @return the push direction
         */
        public Direction getPushDirection() {
            return pushDirection;
        }


        /**
         * @return the push direction
         */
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
         *
         * @param target the target coordinate to move to
         */
        public MoveDecision(Coordinates target) {
            this.target = target;
        }


        /**
         * @return the movement target coordinate
         */
        public Coordinates getTarget() {
            return target;
        }
    }


    /**
     * Immutable value object describing how a bonus is used.
     * <p>
     * Depending on {@link #getBonusType()}, only a subset of fields is relevant:
     * <ul>
     *   <li>{@link BonusType#BEAM}: {@code beamTarget}</li>
     *   <li>{@link BonusType#PUSH_FIXED}: {@code pushFixedIndex}, {@code pushFixedDirection}, {@code rotations}</li>
     *   <li>{@link BonusType#SWAP}: {@code swapTargetPlayerId}</li>
     *   <li>{@link BonusType#PUSH_TWICE}: no additional parameters (acts as a marker)</li>
     * </ul>
     * </p>
     */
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


        /**
         * @return the bonus type used in this decision
         */
        public BonusType getBonusType() {
            return bonusType;
        }


        /**
         * @return the beam target coordinate (only for {@link BonusType#BEAM}), otherwise {@code null}
         */
        public Coordinates getBeamTarget() {
            return beamTarget;
        }


        /**
         * @return the push-fixed index (only for {@link BonusType#PUSH_FIXED}), otherwise {@code null}
         */
        public Integer getPushFixedIndex() {
            return pushFixedIndex;
        }


        /**
         * @return the push-fixed direction (only for {@link BonusType#PUSH_FIXED}), otherwise {@code null}
         */
        public Direction getPushFixedDirection() {
            return pushFixedDirection;
        }


        /**
         * @return the rotations value (used for {@link BonusType#PUSH_FIXED}), otherwise {@code null}
         */
        public Integer getRotations() {
            return rotations;
        }


        /**
         * @return the target player id to swap with (only for {@link BonusType#SWAP}), otherwise {@code null}
         */
        public String getSwapTargetPlayerId() {
            return swapTargetPlayerId;
        }


        /**
         * Creates a BEAM bonus decision.
         *
         * @param target the beam destination
         * @return a bonus decision of type {@link BonusType#BEAM}
         */
        public static BonusDecision beam(Coordinates target) {
            return new BonusDecision(BonusType.BEAM, target, null, null, null, null);
        }


        /**
         * Creates a PUSH_FIXED bonus decision.
         *
         * @param index the normally forbidden push index to use
         * @param direction the push direction
         * @param rotations number of 90° clockwise rotations applied to the spare tile
         * @return a bonus decision of type {@link BonusType#PUSH_FIXED}
         */
        public static BonusDecision pushFixed(int index, Direction direction, int rotations) {
            return new BonusDecision(BonusType.PUSH_FIXED, null, index, direction, rotations, null);
        }


        /**
         * Creates a SWAP bonus decision.
         *
         * @param targetPlayerId the id of the player to swap with
         * @return a bonus decision of type {@link BonusType#SWAP}
         */
        public static BonusDecision swap(String targetPlayerId) {
            return new BonusDecision(BonusType.SWAP, null, null, null, null, targetPlayerId);
        }


        /**
         * Creates a PUSH_TWICE bonus decision (marker without additional parameters).
         *
         * @return a bonus decision of type {@link BonusType#PUSH_TWICE}
         */
        public static BonusDecision pushTwice() {
            return new BonusDecision(BonusType.PUSH_TWICE, null, null, null, null, null);
        }
    }

}
