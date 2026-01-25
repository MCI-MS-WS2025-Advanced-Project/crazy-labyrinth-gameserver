package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Detects whether any opponent poses an immediate winning threat.
 * <p>
 * The detector analyzes opponents in two situations:
 * <ul>
 *   <li><b>Opponent has no current target</b> (all treasures collected): can they reach home now or after a push?</li>
 *   <li><b>Opponent still has a target</b>: can they collect their treasure and then reach home within their next turn?</li>
 * </ul>
 * </p>
 *
 * <p>
 * The evaluation is performed via pathfinding and virtual push simulation (coordinate shifting plus
 * {@code findPathAfterTwoPushes}). The methods are read-only and do not modify {@link Game} or {@link Board}.
 * </p>
 */
@Component
public class OpponentThreatDetector {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;

    private static final Logger log = LoggerFactory.getLogger(OpponentThreatDetector.class);

    /**
     * Creates an {@code OpponentThreatDetector}.
     *
     * @param boardSimulationHelper helper for coordinate shift, rotation calculation and rule checks
     */
    public OpponentThreatDetector(BoardSimulationHelper boardSimulationHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
    }


    /**
     * Checks whether any opponent can win in their next turn.
     * <p>
     * For each opponent (excluding the current player), the method evaluates:
     * <ul>
     *   <li>If the opponent has no current target: whether they can reach home immediately without any push,
     *       or whether there exists a push sequence (AI push + opponent push) that enables the opponent to reach home.</li>
     *   <li>If the opponent still has a target: whether there exists a push sequence (AI push + opponent push) such that
     *       the opponent lands on their current treasure and can then reach home.</li>
     * </ul>
     * </p>
     *
     * @param game the current game state
     * @param board the current board state
     * @return {@code true} if at least one opponent has a winning next-turn scenario, otherwise {@code false}
     */
    public boolean canOpponentWinNextTurn(Game game, Board board) {
        Player aiPlayer = game.getCurrentPlayer();

        for (Player opponent : game.getPlayers()) {
            if (opponent.getId().equals(aiPlayer.getId())) {
                continue;
            }

            Coordinates opponentPos = opponent.getCurrentPosition();
            Coordinates opponentHome = opponent.getHomePosition();

            // CASE 1: Opponent has collected all treasures
            if (opponent.getCurrentTarget() == null) {

                // Can opponent reach home NOW? (without any push)
                List<Coordinates> pathNow = pathFindingService.findPath(
                        board, opponentPos, opponentHome
                );

                if (pathNow != null && !pathNow.isEmpty() && pathNow.contains(opponentHome)) {
                    log.info("DANGER detected: Opponent can win now (without push)!");
                    return true;
                }

                // Check if opponent can win AFTER any AI push!
                log.info("Checking: Can opponent win after ANY possible AI push?");

                List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
                Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

                int totalChecked = 0;
                int dangerousAiPushes = 0;

                // Test possible AI pushes
                for (int aiPushIndex : validIndices) {
                    for (Direction aiPushDirection : directions) {
                        if (!board.canShift(aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        // Where is opponent after this AI push?
                        Coordinates opponentPosAfterAiPush = boardSimulationHelper.calculatePositionAfterPush(
                                opponentPos, aiPushIndex, aiPushDirection,
                                board.getRows(), board.getCols()
                        );

                        // Get the new spare tile (after AI's push)
                        Tile spareTileAfterAiPush = boardSimulationHelper.getTilePushedOut(
                                board, aiPushIndex, aiPushDirection
                        );

                        boolean opponentCanWinAfterThisAiPush = false;

                        // Test rotations of the new spare tile
                        for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                            totalChecked++;

                            List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                                    spareTileAfterAiPush.getEntrances(),
                                    oppRotations
                            );

                            // Test possible opponent pushes
                            for (int oppPushIndex : validIndices) {
                                for (Direction oppPushDirection : directions) {
                                    if (!board.canShift(oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Skip reverse of AI's push
                                    if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                                        continue;
                                    }

                                    // Where is opponent after both pushes?
                                    Coordinates opponentPosAfterBothPushes =
                                            boardSimulationHelper.calculatePositionAfterPush(
                                                    opponentPosAfterAiPush,
                                                    oppPushIndex, oppPushDirection,
                                                    board.getRows(), board.getCols()
                                            );

                                    // Can opponent reach home?
                                    List<Coordinates> pathToHome =
                                            pathFindingService.findPathAfterTwoPushes(
                                                    board,
                                                    aiPushIndex, aiPushDirection, 0,
                                                    oppPushIndex, oppPushDirection, oppRotations,
                                                    opponentPosAfterBothPushes,
                                                    opponentHome
                                            );

                                    if (pathToHome != null && !pathToHome.isEmpty() &&
                                            pathToHome.contains(opponentHome)) {
                                        log.debug("DANGER detected: After Bot push " + aiPushIndex +
                                                " and direction " + aiPushDirection + ", opponent can win with push " +
                                                oppPushIndex + " " + oppPushDirection + " (rotation: " + oppRotations + ")!");
                                        opponentCanWinAfterThisAiPush = true;
                                        break;
                                    }
                                }
                                if (opponentCanWinAfterThisAiPush) break;
                            }
                            if (opponentCanWinAfterThisAiPush) break;
                        }

                        if (opponentCanWinAfterThisAiPush) {
                            dangerousAiPushes++;
                        }
                    }
                }

                if (dangerousAiPushes > 0) {
                    log.info("THREAT detected: Opponent can win after " +
                            dangerousAiPushes + " possible Bot pushes!");
                    return true;  // DANGER!
                }
            }
            else {
                // CASE 2: Opponent still needs last treasure

                // Find treasure position
                Coordinates treasurePos = boardSimulationHelper.findTreasurePosition(
                        board, opponent.getCurrentTarget()
                );

                if (treasurePos == null) {
                    continue; // Skip this opponent
                }

                List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
                Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

                int totalChecked = 0;
                boolean foundThreat = false;

                // Test possible AI pushes
                for (int aiPushIndex : validIndices) {
                    for (Direction aiPushDirection : directions) {
                        if (!board.canShift(aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        // Where is opponent and treasure AFTER AI's push?
                        Coordinates opponentPosAfterAiPush = boardSimulationHelper.calculatePositionAfterPush(
                                opponentPos, aiPushIndex, aiPushDirection,
                                board.getRows(), board.getCols()
                        );

                        Coordinates treasurePosAfterAiPush = boardSimulationHelper.calculatePositionAfterPush(
                                treasurePos, aiPushIndex, aiPushDirection,
                                board.getRows(), board.getCols()
                        );

                        // Get NEW spare tile after AI's push
                        Tile spareTileAfterAiPush = boardSimulationHelper.getTilePushedOut(
                                board, aiPushIndex, aiPushDirection
                        );

                        // Test rotations of the NEW spare tile
                        for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                            totalChecked++;

                            List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                                    spareTileAfterAiPush.getEntrances(),
                                    oppRotations
                            );

                            // Test possible opponent pushes
                            for (int oppPushIndex : validIndices) {
                                for (Direction oppPushDirection : directions) {
                                    if (!board.canShift(oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Skip reverse of AI's push
                                    if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                                        continue;
                                    }

                                    // Where is opponent and treasure after both pushes?
                                    Coordinates opponentPosAfterBothPushes =
                                            boardSimulationHelper.calculatePositionAfterPush(
                                                    opponentPosAfterAiPush,
                                                    oppPushIndex, oppPushDirection,
                                                    board.getRows(), board.getCols()
                                            );

                                    Coordinates treasurePosAfterBothPushes =
                                            boardSimulationHelper.calculatePositionAfterPush(
                                                    treasurePosAfterAiPush,
                                                    oppPushIndex, oppPushDirection,
                                                    board.getRows(), board.getCols()
                                            );

                                    // Does opponent land on treasure after both pushes?
                                    if (!opponentPosAfterBothPushes.equals(treasurePosAfterBothPushes)) {
                                        continue;
                                    }

                                    // Can opponent reach home from treasure?
                                    List<Coordinates> pathToHome =
                                            pathFindingService.findPathAfterTwoPushes(
                                                    board,
                                                    aiPushIndex, aiPushDirection, 0,
                                                    oppPushIndex, oppPushDirection, oppRotations,
                                                    treasurePosAfterBothPushes,  // Start from treasure
                                                    opponentHome
                                            );

                                    if (pathToHome != null && !pathToHome.isEmpty() &&
                                            pathToHome.contains(opponentHome)) {
                                        foundThreat = true;
                                        break;
                                    }
                                }
                                if (foundThreat) break;
                            }
                            if (foundThreat) break;
                        }
                        if (foundThreat) break;
                    }
                    if (foundThreat) break;
                }

                if (foundThreat) {
                    return true;
                }
            }
        }
        log.warn("No threat: Opponent cannot win after any push of bot!");
        return false;
    }

    /**
     * Checks whether a specific opponent can win after a given AI push configuration.
     * <p>
     * This method assumes the AI has already chosen a push (index, direction, rotations) and the opponent's
     * position after that AI push is known. It then enumerates all legal opponent pushes and rotations and
     * uses {@code findPathAfterTwoPushes} to verify if the opponent can reach home after the two-push sequence.
     * </p>
     *
     * <p>
     * The method returns early as soon as a single winning opponent continuation is found.
     * </p>
     *
     * @param board the current board state (pre-push baseline for virtual two-push pathfinding)
     * @param aiPushIndex the AI push index
     * @param aiPushDirection the AI push direction
     * @param aiRotations the number of clockwise 90° rotations applied to the spare tile for the AI push
     * @param opponent the opponent to evaluate
     * @param opponentPosAfterAiPush the opponent position after applying the AI push effect (coordinate shift)
     * @return {@code true} if the opponent can win after this AI push, otherwise {@code false}
     */
    public boolean canOpponentWinAfterThisPush(
            Board board,
            int aiPushIndex,
            Direction aiPushDirection,
            int aiRotations,
            Player opponent,
            Coordinates opponentPosAfterAiPush) {

        Coordinates opponentHome = opponent.getHomePosition();

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        int checkedCombinations = 0;
        int winningCombinations = 0;

        // Try possible opponent pushes after the AI push
        for (int oppPushIndex : validIndices) {

            for (Direction oppPushDirection : directions) {
                // Skip reverse of AI's push
                if (!board.canShift(oppPushIndex, oppPushDirection)) {
                    continue;
                }
                if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                    continue;
                }

                for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                    checkedCombinations++;

                    // Where would opponent be after BOTH pushes?
                    Coordinates opponentPosAfterBothPushes = boardSimulationHelper.calculatePositionAfterPush(
                            opponentPosAfterAiPush,
                            oppPushIndex,
                            oppPushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    List<Coordinates> pathToHome = pathFindingService.findPathAfterTwoPushes(
                            board,
                            aiPushIndex, aiPushDirection, aiRotations,
                            oppPushIndex, oppPushDirection, oppRotations,
                            opponentPosAfterBothPushes,
                            opponentHome
                    );


                    // Can opponent reach home after both pushes?
                    if (pathToHome != null && !pathToHome.isEmpty() &&
                            pathToHome.contains(opponentHome)) {
                        winningCombinations++;
                        // Early exit - One winning path is enough
                        return true;
                    }
                }
            }
        }

        log.debug("After bot push " + aiPushIndex + " " + aiPushDirection +
                " (rotations: " + aiRotations + "), checked " + checkedCombinations +
                " opponent combinations, " + winningCombinations + " would lead to victory");
        return false;
    }

}