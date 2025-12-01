package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Represents the turn state within a game turn.
 * Part of the domain model - describes game flow state.
 */
public enum TurnState {
    /** Player needs to push a tile before moving. */
    WAITING_FOR_PUSH,
    /** Player needs to move their pawn after pushing. */
    WAITING_FOR_MOVE
}

