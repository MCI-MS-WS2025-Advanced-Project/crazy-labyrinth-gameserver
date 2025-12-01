package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Represents the types of bonuses available in the game.
 * Part of the domain model - describes game mechanics.
 */
public enum BonusType {
    /** Allows player to teleport to any tile. */
    BEAM,
    /** Allows pushing a normally fixed row/column. */
    PUSH_FIXED,
    /** Allows swapping positions with another player. */
    SWAP,
    /** Allows pushing twice in one turn. */
    PUSH_TWICE
}

