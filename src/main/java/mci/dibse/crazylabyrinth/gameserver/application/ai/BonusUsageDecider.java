package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;
import java.util.List;


/**
 * Decides whether using a collected bonus enables an immediate, concrete advantage for the AI.
 * <p>
 * This class contains focused "try"-methods for specific bonus types. Each method returns an
 * {@link AiDecision} only if the bonus usage leads directly to the intended objective (e.g. reaching
 * the current treasure/home position after the bonus action), otherwise {@code null}.
 * </p>
 *
 * <p>
 * The methods are side-effect free: they evaluate the current {@link Game}/{@link Board} state and
 * use pathfinding and helper utilities to test reachability and legality.
 * </p>
 */
@Component
public class BonusUsageDecider {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final MoveTargetHelper moveTargetHelper;

    /**
     * Creates a {@code BonusUsageDecider} with required helper components.
     * <p>
     * Internally, a {@link PathFindingService} instance is created for path evaluation.
     * </p>
     *
     * @param boardSimulationHelper helper for board-related calculations (e.g., coordinate shifts, valid indices)
     * @param moveTargetHelper helper for occupancy checks and alternative target selection
     */
    public BonusUsageDecider( BoardSimulationHelper boardSimulationHelper, MoveTargetHelper moveTargetHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.moveTargetHelper = moveTargetHelper;
    }


    /**
     * Tries to use the BEAM bonus to move directly onto the current treasure position.
     * <p>
     * Returns {@code null} if:
     * <ul>
     *   <li>{@code treasurePos} is {@code null}</li>
     *   <li>the player does not have the {@link BonusType#BEAM} bonus available</li>
     *   <li>the target tile is occupied by another player</li>
     * </ul>
     * </p>
     *
     * @param game the current game state (used for occupancy check)
     * @param player the AI player
     * @param treasurePos the target treasure position (may be {@code null})
     * @return an {@link AiDecision} containing a BEAM bonus decision and move decision, or {@code null} if not applicable
     */
    public AiDecision tryUseBeamForDirectTreasure(Game game, Board board, Player player, Coordinates treasurePos) {
        if (treasurePos == null) return null;

        if (!player.getAvailableBonuses().contains(BonusType.BEAM)) {
            return null;
        }

        if (moveTargetHelper.isPositionOccupied(game, treasurePos, player.getId())) {
            return null;
        }

        return new AiDecision(
                AiDecision.BonusDecision.beam(treasurePos),
                new AiDecision.MoveDecision(treasurePos)
        );
    }


    /**
     * Tries to use the PUSH_FIXED bonus to make the goal position directly reachable after a single push.
     * <p>
     * The method iterates over all valid "fixed" push indices and directions, tries all 4 spare-tile rotations,
     * and uses virtual-push pathfinding to check whether the goal can be reached after the push.
     * It selects the best candidate by preferring shorter paths (deterministic: only replaces on strictly better score).
     * </p>
     *
     * <p>
     * If the goal tile would be occupied after the chosen push, an alternative unoccupied position is selected
     * along the computed path.
     * </p>
     *
     * @param game the current game state
     * @param player the AI player using the bonus
     * @param currentPos the player's current position (pre-push)
     * @param goalPos the desired goal position (pre-push; may be {@code null})
     * @return an {@link AiDecision} with {@code pushFixed(...)} and a move target, or {@code null} if no direct-goal option exists
     */
    public AiDecision tryUsePushFixedForDirectGoal(
            Game game,
            Player player,
            Coordinates currentPos,
            Coordinates goalPos
    ) {
        if (goalPos == null) return null;
        if (!player.getAvailableBonuses().contains(BonusType.PUSH_FIXED)) return null;

        Board board = game.getBoard();

        List<Integer> indices = boardSimulationHelper.getValidPushFixedIndices(board);
        Direction[] dirs = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        int bestScore = Integer.MIN_VALUE;
        int bestIdx = -1;
        Direction bestDir = null;
        int bestRot = 0;

        Coordinates bestAiAfter = currentPos;
        Coordinates bestGoalAfter = goalPos;
        List<Coordinates> bestPath = null;

        for (int idx : indices) {
            for (Direction dir : dirs) {
                if (!board.canShift(idx, dir)) continue;


                if (boardSimulationHelper.isReversePush(board, idx, dir)) continue;

                for (int rot = 0; rot < 4; rot++) {
                    List<Direction> rotatedEntrances =
                            boardSimulationHelper.calculateRotatedEntrances(board.getSpareTile().getEntrances(), rot);

                    Coordinates aiAfter = boardSimulationHelper.calculatePositionAfterPush(
                            currentPos, idx, dir, board.getRows(), board.getCols()
                    );

                    Coordinates goalAfter = boardSimulationHelper.calculatePositionAfterPush(
                            goalPos, idx, dir, board.getRows(), board.getCols()
                    );

                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board, idx, dir, rotatedEntrances, aiAfter, goalAfter
                    );

                    boolean reachable = path != null && !path.isEmpty() && path.contains(goalAfter);
                    if (!reachable) continue;

                    int pathLen = path.size() - 1;
                    int score = 1_000_000 - pathLen * 100;

                    if (score > bestScore) {
                        bestScore = score;
                        bestIdx = idx;
                        bestDir = dir;
                        bestRot = rot;
                        bestAiAfter = aiAfter;
                        bestGoalAfter = goalAfter;
                        bestPath = path;
                    }
                }
            }
        }

        if (bestIdx == -1) return null;

        Coordinates moveTarget;
        if (!moveTargetHelper.isPositionOccupiedAfterPush(game, bestGoalAfter, player.getId(), bestIdx, bestDir)) {
            moveTarget = bestGoalAfter;
        } else {
            moveTarget = moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                    game, bestPath, bestGoalAfter, player.getId(), bestIdx, bestDir, bestAiAfter
            );
        }

        return new AiDecision(
                AiDecision.BonusDecision.pushFixed(bestIdx, bestDir, bestRot),
                new AiDecision.MoveDecision(moveTarget)
        );
    }


    /**
     * Tries to use the SWAP bonus to enable occupying the goal position by swapping with another player.
     * <p>
     * The method identifies a suitable swap target player:
     * <ul>
     *   <li>If an opponent already stands on {@code goalPos}, that opponent is chosen immediately.</li>
     *   <li>Otherwise, it considers opponents that have a direct path to {@code goalPos} and selects the one with
     *       the shortest path length (deterministic tie-breaker by player id).</li>
     * </ul>
     * </p>
     *
     * @param game the current game state
     * @param currentPlayer the AI player using the bonus
     * @param goalPos the desired goal position (may be {@code null})
     * @return an {@link AiDecision} with {@code swap(targetPlayerId)} and move to {@code goalPos}, or {@code null} if not applicable
     */
    public AiDecision tryUseSwapIfItEnablesGoal(Game game, Player currentPlayer, Coordinates goalPos) {
        if (goalPos == null) return null;
        if (!currentPlayer.getAvailableBonuses().contains(BonusType.SWAP)) return null;

        Board board = game.getBoard();
        List<Player> players = game.getPlayers();

        Player playerOnGoal = null;
        for (Player p : players) {
            if (goalPos.equals(p.getCurrentPosition())) {
                playerOnGoal = p;
                break;
            }
        }

        String bestTargetPlayerId = null;
        int bestPathLen = Integer.MAX_VALUE;

        for (Player other : players) {
            if (other.getId().equals(currentPlayer.getId())) continue;

            Coordinates otherPos = other.getCurrentPosition();

            // Case 1: Opponent is on target
            if (goalPos.equals(otherPos)) {
                bestTargetPlayerId = other.getId();
                bestPathLen = 0;
                break;
            }

            // Case 2: Different opponent is on target
            if (playerOnGoal != null && !playerOnGoal.getId().equals(other.getId())) {
                continue;
            }

            // Case 3: Direct path from opponent position to target
            List<Coordinates> path = pathFindingService.findPath(board, otherPos, goalPos);
            if (path == null || path.isEmpty()) continue;
            if (!path.get(0).equals(otherPos)) continue;
            if (!path.get(path.size() - 1).equals(goalPos)) continue;

            int len = path.size() - 1;

            if (len < bestPathLen ||
                    (len == bestPathLen && bestTargetPlayerId != null &&
                            other.getId().compareTo(bestTargetPlayerId) < 0)) {

                bestPathLen = len;
                bestTargetPlayerId = other.getId();
            }
        }

        if (bestTargetPlayerId == null) return null;

        return new AiDecision(
                AiDecision.BonusDecision.swap(bestTargetPlayerId),
                new AiDecision.MoveDecision(goalPos)
        );
    }


    /**
     * Tries to use the PUSH_TWICE bonus to reach the goal by performing a second push after an already planned first push.
     * <p>
     * This method is only considered if the goal is <b>not</b> reachable after the planned first push.
     * It searches all legal second pushes (standard valid indices and directions), avoids the trivial undo
     * of the first push, tries all 4 rotations for the second push, and checks reachability using
     * {@link PathFindingService}.
     * </p>
     *
     * <p>
     * A conservative occupancy rule is applied: the AI avoids choosing a goal position that would be occupied
     * by another player after applying both pushes.
     * </p>
     *
     * @param game the current game state
     * @param player the AI player using the bonus
     * @param originalPlayerPos the player's position before push #1
     * @param originalGoalPos the goal position before push #1 (may be {@code null})
     * @param push1Index the already planned first push index
     * @param push1Direction the already planned first push direction
     * @param push1Rotations the number of clockwise rotations applied to the spare tile for push #1
     * @param goalReachableAfterPlannedPush1 whether the goal is already reachable after push #1 (if true, method returns {@code null})
     * @return an {@link AiDecision} containing push #1, {@code pushTwice()} bonus, push #2 and a move to the goal, or {@code null} if not possible
     */
    public AiDecision tryUsePushTwiceForDirectGoalAfterPlannedPush(
            Game game,
            Player player,
            Coordinates originalPlayerPos,
            Coordinates originalGoalPos,
            int push1Index,
            Direction push1Direction,
            int push1Rotations,
            boolean goalReachableAfterPlannedPush1
    ) {
        if (originalGoalPos == null) return null;
        if (!player.getAvailableBonuses().contains(BonusType.PUSH_TWICE)) return null;

        // If goal already reachable after push #1, no need to spend PUSH_TWICE.
        if (goalReachableAfterPlannedPush1) return null;

        Board board = game.getBoard();
        int rows = board.getRows();
        int cols = board.getCols();

        // Positions after push #1 (player + goal)
        Coordinates aiAfter1 = boardSimulationHelper.calculatePositionAfterPush(
                originalPlayerPos, push1Index, push1Direction, rows, cols
        );
        Coordinates goalAfter1 = boardSimulationHelper.calculatePositionAfterPush(
                originalGoalPos, push1Index, push1Direction, rows, cols
        );

        int bestScore = Integer.MIN_VALUE;
        int bestPush2Index = -1;
        Direction bestPush2Direction = null;
        int bestPush2Rotations = 0;
        Coordinates bestGoalAfter2 = null;
        List<Coordinates> bestPath = null;

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        for (int push2Index : validIndices) {
            for (Direction push2Direction : directions) {

                // Must be a legal shift on the *current* board
                if (!board.canShift(push2Index, push2Direction)) continue;

                // Avoid "undo" of push #1 (internal constraint)
                if (isUndoSecondPush(push1Index, push1Direction, push2Index, push2Direction)) continue;

                // Optional: you can also reuse the existing helper against last real push,
                // but note: after push1 is planned, the board's last push is still the real one.
                // So this is NOT the right check for undo; keep it only if you want to ban
                // pushing the reverse of the *last real push* again:
                // if (boardSimulationHelper.isReversePush(board, push2Index, push2Direction)) continue;

                for (int rot2 = 0; rot2 < 4; rot2++) {

                    // Positions after push #2 (apply to already shifted positions from push1)
                    Coordinates aiAfter2 = boardSimulationHelper.calculatePositionAfterPush(
                            aiAfter1, push2Index, push2Direction, rows, cols
                    );
                    Coordinates goalAfter2 = boardSimulationHelper.calculatePositionAfterPush(
                            goalAfter1, push2Index, push2Direction, rows, cols
                    );

                    // Path after two pushes (uses your PathFindingService's built-in virtual 2-push logic)
                    List<Coordinates> path = pathFindingService.findPathAfterTwoPushes(
                            board,
                            push1Index, push1Direction, push1Rotations,
                            push2Index, push2Direction, rot2,
                            aiAfter2, goalAfter2
                    );

                    boolean reachable = path != null && !path.isEmpty() && path.contains(goalAfter2);
                    if (!reachable) continue;

                    // Conservative: don't attempt landing on a spot that will be occupied
                    if (isOccupiedAfterTwoPushes(
                            game, goalAfter2, player.getId(),
                            push1Index, push1Direction,
                            push2Index, push2Direction
                    )) {
                        continue;
                    }

                    int len = path.size() - 1;
                    int score = 1_000_000 - len * 100;

                    // Tie-breaker: deterministic order (keep first found unless strictly better)
                    if (score > bestScore) {
                        bestScore = score;
                        bestPush2Index = push2Index;
                        bestPush2Direction = push2Direction;
                        bestPush2Rotations = rot2;
                        bestGoalAfter2 = goalAfter2;
                        bestPath = path;
                    }
                }
            }
        }

        if (bestPush2Index == -1) return null;

        // Conservative V1 move: go directly to goalAfter2 (it's reachable).
        // If you later want collision-avoiding "best unoccupied on path", do it here.
        AiDecision.PushDecision push1 = new AiDecision.PushDecision(push1Index, push1Direction, push1Rotations);
        AiDecision.PushDecision push2 = new AiDecision.PushDecision(bestPush2Index, bestPush2Direction, bestPush2Rotations);

        return new AiDecision(
                push1,
                AiDecision.BonusDecision.pushTwice(),
                push2,
                new AiDecision.MoveDecision(bestGoalAfter2)
        );
    }

    /**
     * Returns the opposite direction (UP ↔ DOWN, LEFT ↔ RIGHT).
     *
     * @param d the direction
     * @return the opposite direction
     */
    private Direction opposite(Direction d) {
        return switch (d) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    /**
     * Checks whether the second push would trivially undo the first push.
     * <p>
     * This compares push #2 against the planned push #1 (same index + opposite direction).
     * It is intentionally different from {@code BoardSimulationHelper.isReversePush(...)} which compares
     * against the board's last <em>real</em> push.
     * </p>
     *
     * @param push1Index index of push #1
     * @param push1Dir direction of push #1
     * @param push2Index index of push #2
     * @param push2Dir direction of push #2
     * @return {@code true} if push #2 undoes push #1, otherwise {@code false}
     */
    private boolean isUndoSecondPush(int push1Index, Direction push1Dir, int push2Index, Direction push2Dir) {
        return push1Index == push2Index && push2Dir == opposite(push1Dir);
    }

    /**
     * Checks whether a given position would be occupied by any other player after applying two pushes.
     * <p>
     * For each other player, the method applies the coordinate shift of push #1 and push #2 (with wrap-around)
     * and compares the resulting coordinate against {@code position}.
     * </p>
     *
     * @param game the current game state
     * @param position the position to test (after both pushes)
     * @param excludePlayerId player id to exclude from the check (typically the AI itself)
     * @param push1Index index of push #1
     * @param push1Direction direction of push #1
     * @param push2Index index of push #2
     * @param push2Direction direction of push #2
     * @return {@code true} if any other player would occupy {@code position} after both pushes, otherwise {@code false}
     */
    private boolean isOccupiedAfterTwoPushes(
            Game game,
            Coordinates position,
            String excludePlayerId,
            int push1Index, Direction push1Direction,
            int push2Index, Direction push2Direction
    ) {
        Board board = game.getBoard();
        int rows = board.getRows();
        int cols = board.getCols();

        for (Player p : game.getPlayers()) {
            if (p.getId().equals(excludePlayerId)) continue;

            Coordinates after1 = boardSimulationHelper.calculatePositionAfterPush(
                    p.getCurrentPosition(), push1Index, push1Direction, rows, cols
            );
            Coordinates after2 = boardSimulationHelper.calculatePositionAfterPush(
                    after1, push2Index, push2Direction, rows, cols
            );

            if (position.equals(after2)) return true;
        }
        return false;
    }
}


