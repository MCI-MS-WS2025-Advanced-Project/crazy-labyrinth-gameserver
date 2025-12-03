package mci.dibse.crazylabyrinth.gameserver.domain.model.enums;

/**
 * Enumeration representing the different types of bonuses available in the Crazy Labyrinth game.
 * <p>
 * Bonuses are special items that provide players with advantages during gameplay.
 * </p>
 */
public enum BonusType {

    /**
     * Allows a player to teleport to any tile on the board without walking the path.
     */
    BEAM,

    /**
     * Allows a player to push a normally fixed (immovable) row or column.
     */
    PUSH_FIXED,

    /**
     * Allows a player to swap their position with another player on the board.
     */
    SWAP,

    /**
     * Allows a player to perform an additional push action during their turn.
     */
    PUSH_TWICE
}
