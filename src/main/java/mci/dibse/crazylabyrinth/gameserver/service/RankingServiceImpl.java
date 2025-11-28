package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.RankingEntry;

/**
 * Implementation of RankingService for calculating player rankings and scores.
 */
@Service
public class RankingServiceImpl implements RankingService {

    private static final Logger log = LoggerFactory.getLogger(RankingServiceImpl.class);

    private static final int TREASURE_POINTS = 100;
    private static final int WINNING_BONUS = 1000;

    @Override
    public List<RankingEntry> calculateRankings(List<PlayerState> playerStates, String winnerId) {
        log.debug("Calculating rankings for {} players, winner: {}", playerStates.size(), winnerId);

        List<RankingEntry> rankings = new ArrayList<>();

        for (PlayerState player : playerStates) {
            // Calculate score based on treasures collected
            int treasuresCollected = player.getTreasuresFound().size();
            int score = treasuresCollected * TREASURE_POINTS;

            // Winner gets bonus points (if there is a winner)
            if (winnerId != null && player.getId().equals(winnerId)) {
                score += WINNING_BONUS;
            }

            // Create player game stats (we don't track all these currently, so using basic values)
            PlayerGameStats stats = new PlayerGameStats(0, 0, treasuresCollected);

            // Rank will be assigned after sorting
            RankingEntry entry = new RankingEntry(player.getId(), 0, score, stats);
            rankings.add(entry);
        }

        // Sort rankings by score descending (winner should be first)
        rankings.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        // Assign ranks after sorting
        for (int i = 0; i < rankings.size(); i++) {
            rankings.get(i).setRank(i + 1);
        }

        log.info("Rankings calculated: {} entries", rankings.size());
        return rankings;
    }
}

