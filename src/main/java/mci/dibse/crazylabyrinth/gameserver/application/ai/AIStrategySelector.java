package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;


import java.util.List;

/**
 * Main AI strategy orchestrator.
 * Implements the 3-priority decision logic:
 * 1. WINNING: Can AI win? → Go home
 * 2. DEFENSE: Can opponent win? → Block them
 * 3. OFFENSE: Normal play → Collect treasures (greedy algorithm)
 */
@Component
public class AIStrategySelector {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;
    private final OpponentThreatDetector opponentThreatDetector;
    private final DefensiveMoveCalculator defensiveMoveCalculator;
    private final OffensiveMoveCalculator offensiveMoveCalculator;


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
     * Calculates the complete turn decision for the AI player.
     * Implements 3-priority logic: Winning → Defense → Offense
     *
     * @param game the current state of the game
     * @return the calculated decision for the AI player's turn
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
        System.out.println("TARGET TREASURE POSITION: " + treasurePosition);



        // TODO: entfernen?
        // Log: Prüfe LastPush
        if (board.getLastPush() != null) {
            logStrategyAction("🔍 Last push was: Index " + board.getLastPush().index() +
                    ", Direction " + board.getLastPush().direction());
        } else {
            logStrategyAction("🔍 No previous push (first turn)");
        }


        // PRIORITY 1: WINNING - Can AI win by going home?
        if (targetTreasure == null) { // All treasures collected
            return offensiveMoveCalculator.calculateMoveToHome(game, currentPlayer, playerPosition);
        }


        // PRIORITY 2: DEFENSE - Can opponent win? Block them!
        if (opponentThreatDetector.canOpponentWinNextTurn(game, board)) {
            return defensiveMoveCalculator.calculateDefensiveMove(game, board);
        }


        // PRIORITY 3: OFFENSE - Normal treasure hunting
        // If no treasures left and no opponent threat, go home
        // old
        /*
        if (targetTreasure == null) {
            return offensiveMoveCalculator.calculateMoveToHome(game, currentPlayer, playerPosition);
        } */

        if (treasurePosition == null) {
            if (offensiveMoveCalculator.isTreasureOnSpareTile(board, targetTreasure)) {
                logStrategyAction("Treasure is on spare tile -> inserting it strategically!");
                return offensiveMoveCalculator.calculateMoveTreasureOnSpareTile(
                        game, board, currentPlayer, playerPosition
                );
            }

            // wirklich "not found" (inkonsistenter state) -> irgendein legaler Push
            logStrategyAction("treasurePosition = null and NOT on spare tile -> fallback to any valid push");
            AiDecision.PushDecision push = findAnyValidPush(board);
            return new AiDecision(push, new AiDecision.MoveDecision(playerPosition));
        }


        // offensive Greedy Algorithm
        return offensiveMoveCalculator.calculateOffensiveMove(game, board, currentPlayer, playerPosition, treasurePosition);
    }

    /**
     * Calculates the pawn move decision for the AI player if the user already made push decision (move-only, no push).
     *
     * @param game the current state of the game
     * @return the calculated move decision for the AI player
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
                // Then just stay or move arbitrarily safe → stay
                // TODO: Collect Bonus possible?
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

        return new AiDecision(new AiDecision.MoveDecision(moveTarget));
    }

    /**
     * Checks if a position is occupied by another player.
     *
     * @param game the game state
     * @param position the position to check
     * @param excludePlayerId the player ID to exclude (typically the AI itself)
     * @return true if position is occupied by another player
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

    //TODO JAVADOC
    private AiDecision.PushDecision findAnyValidPush(Board board) {
        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        for (int idx : validIndices) {
            for (Direction dir : directions) {
                if (!board.canShift(idx, dir)) continue;
                if (boardSimulationHelper.isReversePush(board, idx, dir)) continue;

                // Rotation egal, wir nehmen 0 als stabilen Default
                return new AiDecision.PushDecision(idx, dir, 0);
            }
        }

        // Sollte nie passieren – aber damit kommt die AI zumindest nicht mit null zurück.
        return new AiDecision.PushDecision(1, Direction.DOWN, 0);
    }

    /**
     * Finds the best unoccupied position from a path.
     * If target is occupied, finds the closest unoccupied position along the path.
     *
     * @param game the game state
     * @param path the path to traverse
     * @param target the desired target position
     * @param currentPlayerId the current player's ID
     * @return the best unoccupied position (or current position if path is null/empty)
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
                logStrategyAction("   ⚠️  Target occupied, moving to alternative position: " +
                        "Column " + (candidate.column() + 1) + ", Row " + (candidate.row() + 1));
                return candidate;
            }
        }

        // All positions on path are occupied → stay at current position
        Coordinates currentPos = game.getPlayer(currentPlayerId).getCurrentPosition();
        logStrategyAction("   ⚠️  All positions on path occupied, staying in place");
        return currentPos;
    }

    /**
     * Logs strategy actions to console for debugging.
     *
     * @param message the message to log
     */
    private void logStrategyAction(String message) {
        System.out.println(message);
    }
}