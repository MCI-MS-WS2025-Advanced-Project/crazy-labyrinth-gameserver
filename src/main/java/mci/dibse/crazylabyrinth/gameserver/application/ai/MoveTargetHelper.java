package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Helper component for selecting safe move targets for the AI.
 * <p>
 * This class focuses on collision avoidance with other players when choosing a movement destination.
 * It supports both:
 * <ul>
 *   <li>normal occupancy checks in the current board state</li>
 *   <li>occupancy checks after a <em>virtual</em> push (i.e., predicted positions after shifting)</li>
 * </ul>
 * </p>
 *
 * <p>
 * All methods are side-effect free and operate purely on the provided game state and inputs.
 * </p>
 */
@Component
public class MoveTargetHelper {

    private final BoardSimulationHelper boardSimulationHelper;


    /**
     * Creates a {@code MoveTargetHelper} using the given board simulation utilities.
     *
     * @param boardSimulationHelper helper used to compute coordinate shifts for virtual push evaluation
     */
    public MoveTargetHelper(BoardSimulationHelper boardSimulationHelper) {
        this.boardSimulationHelper = boardSimulationHelper;
    }


    /**
     * Checks whether a position would be occupied by any other player after a virtual push.
     * <p>
     * For each other player, their current position is transformed using
     * {@link BoardSimulationHelper#calculatePositionAfterPush(Coordinates, int, Direction, int, int)}
     * and compared against {@code position}.
     * </p>
     *
     * @param game the current game state
     * @param position the position to check (post-push coordinate)
     * @param excludePlayerId the player id to exclude from the check (typically the AI itself)
     * @param pushIndex the pushed row/column index
     * @param pushDirection the push direction
     * @return {@code true} if any other player would occupy {@code position} after the push, otherwise {@code false}
     */
    public boolean isPositionOccupiedAfterPush(
            Game game,
            Coordinates position,
            String excludePlayerId,
            int pushIndex,
            Direction pushDirection
    ) {
        int rows = game.getBoard().getRows();
        int cols = game.getBoard().getCols();

        for (Player p : game.getPlayers()) {
            if (p.getId().equals(excludePlayerId)) continue;

            Coordinates otherAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                    p.getCurrentPosition(), pushIndex, pushDirection, rows, cols
            );

            if (position.equals(otherAfterPush)) return true;
        }
        return false;
    }


    /**
     * Chooses the best unoccupied move target on a given path after a virtual push.
     * <p>
     * The method prefers moving as far as possible towards the end of {@code path} while ensuring that
     * the selected coordinate will not be occupied by another player after the specified virtual push.
     * </p>
     *
     * <p>
     * The path is scanned backwards (from the end to the start) and the first candidate that is not
     * occupied-after-push is returned. If all candidates would be occupied (or the path is empty),
     * the method falls back to {@code aiPosAfterPush}.
     * </p>
     *
     * @param game the current game state
     * @param path a reachable path starting at {@code aiPosAfterPush}
     * @param targetAfterPush the intended target position after push (informational; path typically ends here)
     * @param currentPlayerId the id of the current player (excluded from occupancy checks)
     * @param pushIndex the pushed row/column index
     * @param pushDirection the push direction
     * @param aiPosAfterPush the AI position after the push (fallback if no safe target exists)
     * @return the farthest reachable coordinate on {@code path} that is unoccupied after push, or {@code aiPosAfterPush}
     */
    public Coordinates findBestUnoccupiedPositionAfterPush(
            Game game,
            List<Coordinates> path,
            Coordinates targetAfterPush,
            String currentPlayerId,
            int pushIndex,
            Direction pushDirection,
            Coordinates aiPosAfterPush
    ) {
        if (path == null || path.isEmpty()) return aiPosAfterPush;

        // Prefer to move as far as possible along the path toward the target
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates candidate = path.get(i);

            // skip positions occupied after push
            if (!isPositionOccupiedAfterPush(game, candidate, currentPlayerId, pushIndex, pushDirection)) {
                return candidate;
            }
        }

        // Fallback: stay at current position after push
        return aiPosAfterPush;
    }


    /**
     * Checks whether a position is currently occupied by any other player.
     *
     * @param game the current game state
     * @param position the position to check
     * @param excludePlayerId the player id to exclude from the check (typically the AI itself)
     * @return {@code true} if another player currently occupies {@code position}, otherwise {@code false}
     */
    public boolean isPositionOccupied(Game game, Coordinates position, String excludePlayerId) {
        for (Player player : game.getPlayers()) {
            if (player.getId().equals(excludePlayerId)) {
                continue;
            }
            if (player.getCurrentPosition().equals(position)) {
                return true;
            }
        }
        return false;
    }

}
