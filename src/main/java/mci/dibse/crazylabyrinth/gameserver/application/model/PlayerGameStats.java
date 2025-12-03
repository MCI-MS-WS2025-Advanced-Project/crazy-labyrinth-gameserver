package mci.dibse.crazylabyrinth.gameserver.application.model;

import lombok.Data;

/**
 * Represents the game statistics for a player.
 * Tracks the number of steps taken, tiles pushed, and treasures collected.
 */
@Data
public class PlayerGameStats {
    private int stepsTaken;
    private int tilesPushed;
    private int treasuresCollected;
}
