package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import java.util.*;

/**
 * Result of opponent threat analysis.
 * Contains information about which AI pushes are dangerous and how.
 */
public class ThreatAnalysis {

    /**
     * Represents a specific push (index + direction).
     */
    public static class PushInfo {
        public final int index;
        public final Direction direction;

        public PushInfo(int index, Direction direction) {
            this.index = index;
            this.direction = direction;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PushInfo)) return false;
            PushInfo pushInfo = (PushInfo) o;
            return index == pushInfo.index && direction == pushInfo.direction;
        }

        @Override
        public int hashCode() {
            return Objects.hash(index, direction);
        }

        @Override
        public String toString() {
            return index + " " + direction;
        }
    }

    /**
     * Information about how dangerous a push is.
     * Tracks which opponents can win directly vs. with one more push.
     */
    public static class PushDanger {
        public final Set<String> opponentsWhoCanWinDirectly;      // Can win without another push
        public final Set<String> opponentsWhoCanWinWithOnePush;   // Need one more push to win

        public PushDanger() {
            this.opponentsWhoCanWinDirectly = new HashSet<>();
            this.opponentsWhoCanWinWithOnePush = new HashSet<>();
        }

        /**
         * Calculates the danger level score for this push.
         * @return negative score if dangerous, positive if safe
         */
        public int getDangerLevel() {
            int score = 0;

            // Very dangerous: opponent can win directly!
            if (!opponentsWhoCanWinDirectly.isEmpty()) {
                score -= 50000 * opponentsWhoCanWinDirectly.size();
            }

            // Dangerous: opponent needs one more push
            if (!opponentsWhoCanWinWithOnePush.isEmpty()) {
                score -= 20000 * opponentsWhoCanWinWithOnePush.size();
            }

            // Safe: no threats
            if (opponentsWhoCanWinDirectly.isEmpty() && opponentsWhoCanWinWithOnePush.isEmpty()) {
                score += 10000;
            }

            return score;
        }

        /**
         * @return true if no opponents can win after this push
         */
        public boolean isSafe() {
            return opponentsWhoCanWinDirectly.isEmpty() &&
                    opponentsWhoCanWinWithOnePush.isEmpty();
        }
    }

    // Main threat analysis data
    private final Map<PushInfo, PushDanger> pushDangers;
    private final boolean anyThreatExists;

    /**
     * Creates a new threat analysis.
     * @param pushDangers map of push info to danger information
     * @param anyThreatExists true if any threat was detected
     */
    public ThreatAnalysis(Map<PushInfo, PushDanger> pushDangers, boolean anyThreatExists) {
        this.pushDangers = pushDangers;
        this.anyThreatExists = anyThreatExists;
    }

    /**
     * @return true if any threats exist for any push
     */
    public boolean anyThreatExists() {
        return anyThreatExists;
    }

    /**
     * Gets the danger information for a specific push.
     * @param pushIndex the push index
     * @param pushDirection the push direction
     * @return PushDanger object (empty if push is safe)
     */
    public PushDanger getPushDanger(int pushIndex, Direction pushDirection) {
        PushInfo pushInfo = new PushInfo(pushIndex, pushDirection);
        return pushDangers.getOrDefault(pushInfo, new PushDanger());
    }

    /**
     * Gets all push dangers.
     * @return map of all analyzed pushes and their danger levels
     */
    public Map<PushInfo, PushDanger> getAllPushDangers() {
        return pushDangers;
    }
}

