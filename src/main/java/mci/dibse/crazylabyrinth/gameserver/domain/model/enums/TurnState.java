package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Enumeration representing the different phases within a single player's turn.
 * <p>
 * A turn progresses through these states in order: WAITING_FOR_PUSH -> WAITING_FOR_MOVE.
 * Players must complete actions in this sequence before their turn ends.
 * </p>
 */
public enum TurnState {

    /**
     * The player is required to push a tile before they can move their pawn.
     */
    WAITING_FOR_PUSH,

    /**
     * The player is required to move their pawn after pushing a tile.
     */
    WAITING_FOR_MOVE
}
