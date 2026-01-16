package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Helper class for detecting opponent winning threats.
 * Analyzes if opponents can win in their next turn, either immediately or after one push.
 */
@Component
public class OpponentThreatDetector {

    private final PathFindingService pathFindingService;
    private final BoardSimulationHelper boardSimulationHelper;

    public OpponentThreatDetector(BoardSimulationHelper boardSimulationHelper) {
        this.pathFindingService = new PathFindingService();
        this.boardSimulationHelper = boardSimulationHelper;
    }


    /**
     * Checks if any opponent can win in their next turn,
     * considering that AI will make a push first.
     *
     * This method simulates ALL possible AI pushes and checks if
     * the opponent can win AFTER any of those pushes.
     *
     * @param game the current game state
     * @param board the game board
     * @return true if at least one opponent can win after ANY AI push
     */
    public boolean canOpponentWinNextTurn(Game game, Board board) {
        Player aiPlayer = game.getCurrentPlayer();

        for (Player opponent : game.getPlayers()) {
            if (opponent.getId().equals(aiPlayer.getId())) {
                continue; // Skip AI itself
            }

            Coordinates opponentPos = opponent.getCurrentPosition();
            Coordinates opponentHome = opponent.getHomePosition();

            // CASE 1: Opponent has collected all treasures
            if (opponent.getCurrentTarget() == null) {
                System.out.println("\nOpponent has collected all targets!");
                System.out.println("   Opponent: " + opponent.getName() + " at " + opponentPos);
                System.out.println("   Home: " + opponentHome);

                // Can opponent reach home NOW? (without any push)
                List<Coordinates> pathNow = pathFindingService.findPath(
                        board, opponentPos, opponentHome
                );

                if (pathNow != null && !pathNow.isEmpty() && pathNow.contains(opponentHome)) {
                    System.out.println("   🚨 DANGER: Opponent can win NOW (without push)!");
                    return true;
                }

                // ================================================================
                // CRITICAL: Check if opponent can win AFTER any AI push!
                // ================================================================

                System.out.println("   🔍 Checking: Can opponent win after ANY possible AI push?");

                List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
                Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

                int totalChecked = 0;
                int dangerousAiPushes = 0;

                // Test ALL possible AI pushes
                for (int aiPushIndex : validIndices) {
                    for (Direction aiPushDirection : directions) {
                        if (!board.canShift(aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        if (boardSimulationHelper.isReversePush(board, aiPushIndex, aiPushDirection)) {
                            continue;
                        }

                        // Where is opponent AFTER this AI push?
                        Coordinates opponentPosAfterAiPush = boardSimulationHelper.calculatePositionAfterPush(
                                opponentPos, aiPushIndex, aiPushDirection,
                                board.getRows(), board.getCols()
                        );

                        // Get the NEW spare tile (after AI's push)
                        Tile spareTileAfterAiPush = boardSimulationHelper.getTilePushedOut(
                                board, aiPushIndex, aiPushDirection
                        );

                        // Test all rotations of the NEW spare tile
                        boolean opponentCanWinAfterThisAiPush = false;

                        for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                            totalChecked++;

                            // Rotate the NEW spare tile
                            List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                                    spareTileAfterAiPush.getEntrances(),
                                    oppRotations
                            );

                            // Test ALL possible opponent pushes
                            for (int oppPushIndex : validIndices) {
                                for (Direction oppPushDirection : directions) {
                                    if (!board.canShift(oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Skip reverse of AI's push
                                    if (isReversePush(aiPushIndex, aiPushDirection,
                                            oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Where is opponent after BOTH pushes?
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
                                                    aiPushIndex, aiPushDirection, 0,  // AI's push (rotation doesn't matter for threat detection)
                                                    oppPushIndex, oppPushDirection, oppRotations,  // Opponent's push
                                                    opponentPosAfterBothPushes,
                                                    opponentHome
                                            );

                                    if (pathToHome != null && !pathToHome.isEmpty() &&
                                            pathToHome.contains(opponentHome)) {
                                        System.out.println("   🚨 DANGER: After AI push " + aiPushIndex +
                                                " " + aiPushDirection + ", opponent can win with push " +
                                                oppPushIndex + " " + oppPushDirection + " (rot " + oppRotations + ")");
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
                    System.out.println("   🚨 THREAT DETECTED: Opponent can win after " +
                            dangerousAiPushes + " possible AI pushes!");
                    System.out.println("   Total combinations checked: " + totalChecked);
                    return true;  // DANGER!
                }

                System.out.println("   ✅ No threat: Checked " + totalChecked +
                        " combinations, opponent cannot win after any AI push");
            }
            else {
                // CASE 2: Opponent still needs last treasure
                System.out.println("\n   ⚠️  Opponent still needs last treasure: " +
                        opponent.getCurrentTarget().name());

                // Find treasure position
                Coordinates treasurePos = boardSimulationHelper.findTreasurePosition(
                        board, opponent.getCurrentTarget()
                );

                if (treasurePos == null) {
                    System.out.println("   ⚠️  Treasure not found on board");
                    continue; // Skip this opponent
                }

                System.out.println("   Treasure at: " + treasurePos);
                System.out.println("   🔍 Checking: Can opponent collect treasure + win after ANY AI push?");

                List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
                Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

                int totalChecked = 0;
                boolean foundThreat = false;

                // Test ALL possible AI pushes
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

                        // Test all rotations of the NEW spare tile
                        for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                            totalChecked++;

                            List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                                    spareTileAfterAiPush.getEntrances(),
                                    oppRotations
                            );

                            // Test ALL possible opponent pushes
                            for (int oppPushIndex : validIndices) {
                                for (Direction oppPushDirection : directions) {
                                    if (!board.canShift(oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Skip reverse of AI's push
                                    if (isReversePush(aiPushIndex, aiPushDirection,
                                            oppPushIndex, oppPushDirection)) {
                                        continue;
                                    }

                                    // Where is opponent and treasure after BOTH pushes?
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

                                    // Does opponent land ON treasure after both pushes?
                                    if (!opponentPosAfterBothPushes.equals(treasurePosAfterBothPushes)) {
                                        continue; // Opponent doesn't land on treasure
                                    }

                                    // Can opponent reach home FROM treasure?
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
                                        System.out.println("   🚨 DANGER: After AI push " + aiPushIndex +
                                                " " + aiPushDirection + ", opponent can collect treasure + win!");
                                        System.out.println("      Opponent push: " + oppPushIndex +
                                                " " + oppPushDirection + " (rot " + oppRotations + ")");
                                        System.out.println("      Lands on treasure at: " + treasurePosAfterBothPushes);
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
                    System.out.println("   🚨 THREAT DETECTED for treasure collection!");
                    System.out.println("   Total combinations checked: " + totalChecked);
                    return true;
                }

                System.out.println("   ✅ No threat: Opponent cannot collect treasure + win after any AI push");
                System.out.println("   Total combinations checked: " + totalChecked);
            }
        }

        System.out.println("✅ No opponent threat detected");
        return false;
    }



    /**
     * Checks if an opponent can win with any single push + move combination.
     *
     * @param board the game board
     * @param opponent the opponent player to check
     * @return true if opponent can win with one push
     */
    /*
    public boolean canOpponentWinWithOnePush(Board board, Player opponent) {
        Coordinates opponentPos = opponent.getCurrentPosition();
        Coordinates opponentHome = opponent.getHomePosition();

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        System.out.println("\n🔍 Checking: Can opponent win with one push?");
        System.out.println("   Opponent: " + opponent.getName() + " at " + opponentPos);
        System.out.println("   Home: " + opponentHome);
        System.out.println("   Spare tile: " + board.getSpareTile().getEntrances());

        int checkedPushes = 0;
        int winningPushes = 0;

        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }

                for (int rotations = 0; rotations < 4; rotations++) {
                    checkedPushes++;

                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(), rotations
                    );

                    // Where is opponent after this push?
                    Coordinates newOpponentPos = boardSimulationHelper.calculatePositionAfterPush(
                            opponentPos, pushIndex, pushDirection,
                            board.getRows(), board.getCols()
                    );

                    // Can opponent reach home from there?
                    List<Coordinates> path = pathFindingService.findPathAfterVirtualPush(
                            board, pushIndex, pushDirection, rotatedEntrances,
                            newOpponentPos, opponentHome
                    );

                    if (path != null && !path.isEmpty() && path.contains(opponentHome)) {
                        winningPushes++;
                        System.out.println("⚠️  DEBUG: Opponent can win with push " + pushIndex +
                                " " + pushDirection + " (rotation " + rotations + ")");
                        System.out.println("      Entrances: " + rotatedEntrances);
                        System.out.println("   Opponent position: " + opponentPos +
                                " → " + newOpponentPos + " → Home: " + opponentHome);
                        return true;
                    }
                }
            }
        }

        System.out.println("🔍 DEBUG: Checked " + checkedPushes + " possible opponent pushes, " +
                winningPushes + " would lead to win");
        return false;
    }*/

/*
    private boolean canOpponentCollectLastTreasureAndWin(Game game, Board board, Player opponent) {
        // Find last treasure position
        Coordinates treasurePos = boardSimulationHelper.findTreasurePosition(
                board, opponent.getCurrentTarget()
        );

        if (treasurePos == null) {
            return false; // Treasure not found
        }

        Coordinates opponentPos = opponent.getCurrentPosition();
        Coordinates opponentHome = opponent.getHomePosition();

        List<Integer> validIndices = boardSimulationHelper.getValidPushIndices(board);
        Direction[] directions = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};

        // Try all possible opponent pushes
        for (int pushIndex : validIndices) {
            for (Direction pushDirection : directions) {
                if (!board.canShift(pushIndex, pushDirection)) {
                    continue;
                }


                for (int rotations = 0; rotations < 4; rotations++) {
                    List<Direction> rotatedEntrances = boardSimulationHelper.calculateRotatedEntrances(
                            board.getSpareTile().getEntrances(), rotations
                    );

                    // CHECK 1: Where is opponent after push?
                    Coordinates newOpponentPos = boardSimulationHelper.calculatePositionAfterPush(
                            opponentPos, pushIndex, pushDirection,
                            board.getRows(), board.getCols()
                    );

                    // CHECK 2: Where is treasure after push?
                    Coordinates newTreasurePos = boardSimulationHelper.calculatePositionAfterPush(
                            treasurePos, pushIndex, pushDirection,
                            board.getRows(), board.getCols()
                    );

                    // CHECK 3: Does opponent land ON treasure after push?
                    if (!newOpponentPos.equals(newTreasurePos)) {
                        continue; // Opponent doesn't land on treasure - skip
                    }

                    // CHECK 4: Can opponent reach home FROM treasure position?
                    List<Coordinates> pathToHome = pathFindingService.findPathAfterVirtualPush(
                            board, pushIndex, pushDirection, rotatedEntrances,
                            newTreasurePos, // Start from treasure (where opponent lands)
                            opponentHome     // Goal is home
                    );

                    if (pathToHome != null && !pathToHome.isEmpty() &&
                            pathToHome.contains(opponentHome)) {
                        // DANGER! All conditions met!
                        System.out.println("   🚨 DANGER: Opponent can collect last treasure + win!");
                        System.out.println("      Push: " + pushIndex + " " + pushDirection + " (rot " + rotations + ")");
                        System.out.println("      Opponent lands ON treasure: " + newTreasurePos);
                        System.out.println("      Can reach home from there: YES");
                        return true;
                    }
                }
            }
        }

        return false;
    }*/


    /**
     * Checks if opponent can still win AFTER a given AI push.
     * Uses PERFECT simulation with findPathAfterTwoPushes().
     *
     * @param board the game board
     * @param aiPushIndex the AI's push index
     * @param aiPushDirection the AI's push direction
     * @param aiRotations number of 90-degree clockwise rotations
     * @param opponent the opponent to check
     * @param opponentPosAfterAiPush opponent's position after AI's push
     * @return true if opponent can still win after AI's push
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

        // Try all possible opponent pushes after the AI push
        for (int oppPushIndex : validIndices) {

            for (Direction oppPushDirection : directions) {
                // Skip reverse of AI's push (opponent's reverse rule)
                // TODO: Brauch ich isReverse wenn board.canShift?
                if (!board.canShift(oppPushIndex, oppPushDirection)) {
                    continue;
                }
                if (isReversePush(aiPushIndex, aiPushDirection, oppPushIndex, oppPushDirection)) {
                    continue;
                }

                for (int oppRotations = 0; oppRotations < 4; oppRotations++) {
                    checkedCombinations++;

                    // Where would opponent be after BOTH pushes?
                    // First apply AI push, then apply opponent push
                    Coordinates opponentPosAfterBothPushes = boardSimulationHelper.calculatePositionAfterPush(
                            opponentPosAfterAiPush, // Start from position after AI push
                            oppPushIndex,
                            oppPushDirection,
                            board.getRows(),
                            board.getCols()
                    );

                    // PERFECT SIMULATION: Check path after TWO pushes!
                    List<Coordinates> pathToHome = pathFindingService.findPathAfterTwoPushes(
                            board,
                            aiPushIndex, aiPushDirection, aiRotations,        // AI's push
                            oppPushIndex, oppPushDirection, oppRotations,     // Opponent's push
                            opponentPosAfterBothPushes,                              // Start position
                            opponentHome                                              // Goal
                    );


                    // Can opponent reach home after both pushes?
                    if (pathToHome != null && !pathToHome.isEmpty() &&
                            pathToHome.contains(opponentHome)) {
                        winningCombinations++;
                        System.out.println("   ⚠️  CONFIRMED: After AI push " + aiPushIndex + " " + aiPushDirection +
                                " (AI rot " + aiRotations + "), opponent can still win with push " +
                                oppPushIndex + " " + oppPushDirection +
                                " (opp rot " + oppRotations + ")");


                        // Early exit - we found ONE winning path, that's enough!
                        return true;
                    }
                }
            }
        }

        System.out.println("   ✅ After AI push " + aiPushIndex + " " + aiPushDirection +
                " (AI rot " + aiRotations + "), checked " + checkedCombinations +
                " opponent combinations, " + winningCombinations + " would lead to victory");
        return false;
    }

    /**
     * Checks if a push would reverse another push.
     *
     * @param pushIndex1 first push index
     * @param pushDir1 first push direction
     * @param pushIndex2 second push index
     * @param pushDir2 second push direction
     * @return true if push2 would reverse push1
     */
    private boolean isReversePush(int pushIndex1, Direction pushDir1, int pushIndex2, Direction pushDir2) {
        if (pushIndex1 != pushIndex2) {
            return false;
        }

        return (pushDir1 == Direction.LEFT && pushDir2 == Direction.RIGHT) ||
                (pushDir1 == Direction.RIGHT && pushDir2 == Direction.LEFT) ||
                (pushDir1 == Direction.UP && pushDir2 == Direction.DOWN) ||
                (pushDir1 == Direction.DOWN && pushDir2 == Direction.UP);
    }

}