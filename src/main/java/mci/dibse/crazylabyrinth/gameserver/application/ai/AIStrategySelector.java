package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


import java.util.List;

/**
 * Central strategy orchestrator for the AI player.
 * <p>
 * This class coordinates the complete turn decision process of the AI by combining
 * push, rotation and movement decisions into a single {@link AiDecision}.
 * </p>
 *
 * <p>
 * The strategy follows a strict priority order:
 * <ol>
 *   <li>Try to win immediately if possible</li>
 *   <li>Try to block opponents from winning</li>
 *   <li>Otherwise perform an offensive move towards the current target</li>
 * </ol>
 * </p>
 *
 */
@Component
public class AIStrategySelector {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final OpponentThreatDetector opponentThreatDetector;
    private final DefensiveMoveCalculator defensiveMoveCalculator;
    private final OffensiveMoveCalculator offensiveMoveCalculator;
    private final Logger log = LoggerFactory.getLogger(AIStrategySelector.class);

    public AIStrategySelector(
            BoardSimulationHelper boardSimulationHelper,
            OpponentThreatDetector opponentThreatDetector,
            DefensiveMoveCalculator defensiveMoveCalculator,
            OffensiveMoveCalculator offensiveMoveCalculator

    ) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
        this.opponentThreatDetector = opponentThreatDetector;
        this.defensiveMoveCalculator = defensiveMoveCalculator;
        this.offensiveMoveCalculator = offensiveMoveCalculator;
    }

    /**
     * Calculates the complete AI turn consisting of tile rotation, tile push and pawn movement.
     * <p>
     * This method represents the main entry point for AI decision making. It evaluates
     * the current game state and selects the best possible move according to the
     * configured strategy priorities (win, defend, attack).
     * </p>
     *
     * @param game the current game state
     * @return a fully specified {@link AiDecision} describing the chosen turn
     */
    public AiDecision calculateFullTurn(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        Coordinates playerPosition = currentPlayer.getCurrentPosition();
        Board board = game.getBoard();
        Treasure targetTreasure = currentPlayer.getCurrentTarget();

        Coordinates treasurePosition = null;
        if(targetTreasure != null) {
            treasurePosition = boardSimulationHelper.findTreasurePosition(board, targetTreasure);
        }
        log.warn("Target Treasure of AI: " + treasurePosition);



        // TODO: entfernen?
        // Log: Prüfe LastPush
        if (board.getLastPush() != null) {
            log.debug("Last push was: Index " + board.getLastPush().index() +
                    ", Direction " + board.getLastPush().direction());
        } else {
            log.debug("No previous push (first turn)");
        }


        // PRIORITY 1: WINNING - Can AI win by going home?
        if (targetTreasure == null) { // All treasures collected
            return offensiveMoveCalculator.calculateMoveToHome(game, currentPlayer, playerPosition);
        }


        // PRIORITY 2: DEFENSE - Can opponent win? Block them!
        if (opponentThreatDetector.canOpponentWinNextTurn(game, board)) {
            return defensiveMoveCalculator.calculateDefensiveMove(game, board);
        }


        // PRIORITY 3: OFFENSE - Normal treasure/bonus hunting
        if (treasurePosition == null) {
            if (offensiveMoveCalculator.isTreasureOnSpareTile(board, targetTreasure)) {
                log.warn("Treasure is on spare tile: Bot inserts it strategically!");
                return offensiveMoveCalculator.calculateMoveTreasureOnSpareTile(
                        game, board, currentPlayer, playerPosition
                );
            }

            // wirklich "not found" (inkonsistenter state)
            log.warn("treasurePosition = null and NOT on spare tile (inconsistent state) : Bot uses fallback to any valid push!");
            AiDecision.PushDecision push = findAnyValidPush(board);
            return new AiDecision(push, new AiDecision.MoveDecision(playerPosition));
        }

        // offensive move for treasure/bonus hunting
        return offensiveMoveCalculator.calculateOffensiveMove(game, board, currentPlayer, playerPosition, treasurePosition);
    }

    /**
     * Calculates the movement target position for the AI after the board has been pushed.
     * <p>
     * The method tries to follow the optimal path towards the current target. If the
     * desired target position is blocked by another player, the AI selects the nearest
     * reachable alternative position on the same path.
     * </p>
     *
     * @param game the current game state
     * @return the position the AI should move to
     */
    public AiDecision calculateMove(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        Coordinates currentPos = currentPlayer.getCurrentPosition();

        Treasure targetTreasure = currentPlayer.getCurrentTarget();
        Coordinates target;

        if (targetTreasure == null) {
            // No treasures left, go home
            target = currentPlayer.getHomePosition();
        } else {
            // Find treasure position
            target = boardSimulationHelper.findTreasurePosition(game.getBoard(), targetTreasure);

            // Safety: Treasure not on board (e.g. on spare tile)
            if (target == null) {
                // Then just stay
                // TODO: Collect Bonus possible?
                log.warn("Target treasure not found: Bot stays on current position!");
                return new AiDecision(new AiDecision.MoveDecision(currentPos));
            }
        }

        List<Coordinates> path = pathFindingService.findPath(
                game.getBoard(),
                currentPos,
                target
        );

        // Find best unoccupied position along the path
        Coordinates moveTarget = findBestUnoccupiedPosition(
                game, path, target, currentPlayer.getId()
        );

        log.warn("Move Decision: Bot moves to target or close to it if target is occupied!");
        return new AiDecision(new AiDecision.MoveDecision(moveTarget));
    }

    /**
     * Checks whether a given board position is currently occupied by another player.
     *
     * @param game the current game state
     * @param position the position to check
     * @return true if another player occupies the position, false otherwise
     */
    private boolean isPositionOccupied(Game game, Coordinates position, String excludePlayerId) {
        for (Player player : game.getPlayers()) {
            if (player.getId().equals(excludePlayerId)) {
                continue; // Skip the AI itself
            }
            if (player.getCurrentPosition().equals(position)) {
                return true; // Position is occupied by another player
            }
        }
        return false;
    }

    /**
     * Finds any valid push operation that is allowed by the game rules.
     * <p>
     * This method is used as a fallback if no strategically meaningful push could be found.
     * It guarantees that the AI always produces a legal move.
     * </p>
     *
     * @param board the current board
     * @return an {@link AiDecision} containing a valid push operation
     */
    private AiDecision.PushDecision findAnyValidPush(Board board) {
        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        for (int idx : validIndices) {
            for (Direction dir : directions) {
                if (!board.canShift(idx, dir)) continue;
                if (boardSimulationHelper.isReversePush(board, idx, dir)) continue;

                // Rotation not important, 0 as default
                return new AiDecision.PushDecision(idx, dir, 0);
            }
        }

        // Should never happen, but at least AI always returns valid Decision
        return new AiDecision.PushDecision(1, Direction.DOWN, 0);
    }

    /**
     * Searches for the nearest unoccupied position along a given path.
     * <p>
     * If the desired target position is blocked by another player, this method scans
     * the path backwards and returns the closest free position. If no free position
     * exists, the current position of the player is returned.
     * </p>
     *
     * @param game the current game state
     * @param path the planned movement path
     * @param currentPlayerId the id of the AI player
     * @return the best reachable and unoccupied position
     */
    private Coordinates findBestUnoccupiedPosition(
            Game game,
            List<Coordinates> path,
            Coordinates target,
            String currentPlayerId) {

        // If no path exists, stay at current position
        if (path == null || path.isEmpty()) {
            return game.getPlayer(currentPlayerId).getCurrentPosition();
        }

        // If target is reachable and unoccupied, go there
        if (path.contains(target) && !isPositionOccupied(game, target, currentPlayerId)) {
            return target;
        }

        // Target is occupied or not reachable -> find closest unoccupied position along path
        for (int i = path.size() - 1; i >= 0; i--) {
            Coordinates candidate = path.get(i);
            if (!isPositionOccupied(game, candidate, currentPlayerId)) {
                log.warn("Target occupied: Bot moves to alternative position: " +
                        "Column " + (candidate.column() + 1) + ", Row " + (candidate.row() + 1));
                return candidate;
            }
        }

        // All positions on path are occupied → stay at current position
        Coordinates currentPos = game.getPlayer(currentPlayerId).getCurrentPosition();
        log.warn("All positions on path occupied: Bot stays at current position!");
        return currentPos;
    }

}