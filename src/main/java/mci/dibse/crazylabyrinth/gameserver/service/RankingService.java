package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.RankingEntry;

/**
 * Service for calculating player rankings and scores.
 */
public interface RankingService {

    /**
     * Calculate player rankings based on game performance.
     *
     * @param playerStates all player states
     * @param winnerId the ID of the winning player
     * @return list of ranking entries sorted by rank
     */
    List<RankingEntry> calculateRankings(List<PlayerState> playerStates, String winnerId);
}

