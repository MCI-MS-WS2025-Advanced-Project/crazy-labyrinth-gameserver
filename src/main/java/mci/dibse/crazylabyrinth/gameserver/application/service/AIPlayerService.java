package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.RotateTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for automating the actions of AI players in the game.
 * This service orchestrates AI turns by delegating strategy decisions to AIStrategySelector
 * and executing the resulting commands through use cases.
 */
@Service
public class AIPlayerService {

    private final AIStrategySelector aiStrategySelector;
    private final ExecutePushTileUseCase executePushTileUseCase;
    private final ExecuteMovePawnUseCase executeMovePawnUseCase;
    private final ExecuteRotateTileUseCase executeRotateTileUseCase;

    /**
     * Constructs the AIPlayerService with the required dependencies.
     *
     * @param aiStrategySelector the strategy selector for AI decisions
     * @param executePushTileUseCase the use case for executing tile push actions
     * @param executeMovePawnUseCase the use case for executing pawn move actions
     */
    public AIPlayerService(
            AIStrategySelector aiStrategySelector,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase,
            ExecuteRotateTileUseCase executeRotateTileUseCase) {
        this.aiStrategySelector = aiStrategySelector;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeRotateTileUseCase = executeRotateTileUseCase;
    }

    /**
     * Executes a complete turn for the AI player, including both tile push and pawn move actions.
     * Includes detailed logging for debugging AI behavior.
     *
     * @param game the current state of the game
     * @param playerId the unique identifier of the AI player
     */
    public void executeFullTurn(Game game, String playerId) {
        AiDecision decision = aiStrategySelector.calculateFullTurn(game);

        if (!decision.isFullTurn()) {
            logAIAction("❌ AI DECISION: NOT A FULL TURN");
            return;
        }

        // === LOGGING: Turn Start ===
        Player aiPlayer = game.getPlayer(playerId);
        Treasure currentTreasure = aiPlayer.getCurrentTarget();
        String playerName = aiPlayer.getName();

        logAIAction("╔═══════════════════════════════════════════╗");
        logAIAction("    🤖 AI TURN START - " + playerName );
        logAIAction("╚═══════════════════════════════════════════╝");

        logAIAction("📍 Current Position: " +
                "Column " + (aiPlayer.getCurrentPosition().column() + 1) +
                ", Row " + (aiPlayer.getCurrentPosition().row() + 1));

        if (currentTreasure != null) {
            logAIAction("🎯 Target Treasure: " + currentTreasure.name());
        } else {
            logAIAction("🎯 Target: HOME (all treasures collected!)");
        }
        logAIAction("");

        // PHASE 1: PUSH
        AiDecision.PushDecision pushDecision = decision.getPushDecision();

        logAIAction("⬇️  PHASE 1: PUSH");
        logAIAction("   → Index: " + pushDecision.getPushIndex());
        logAIAction("   → Direction: " + pushDecision.getPushDirection());
        logAIAction("   → Rotations: " + pushDecision.getRotations());

        // deprecated
        /*
        // Calculate rotated entrances for the push command
        List<Direction> entrances = calculateRotatedEntrances(
                game.getBoard().getSpareTile().getEntrances(),
                pushDecision.getRotations()
        );*/

        // 1) Rotate spare tile N times (each RotateTileCommand = 90° clockwise)
        int rotations = Math.floorMod(pushDecision.getRotations(), 4);
        for (int i = 0; i < rotations; i++) {
            executeRotateTileUseCase.execute(playerId);
            logAIAction("   🔄 Rotated spare tile (step " + (i + 1) + "/" + rotations + ")");
        }

        PushTileCommand pushCmd = new PushTileCommand(
                playerId,
                pushDecision.getPushIndex(),
                pushDecision.getPushDirection()
        );
        executePushTileUseCase.execute(playerId, pushCmd);

        logAIAction("   ✅ Push executed");
        logAIAction("");

        sleep(2000); // Pause for visual clarity

        // PHASE 2: MOVE
        Coordinates currentPos = game.getPlayer(playerId).getCurrentPosition();
        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        Coordinates targetPos = moveDecision.getTarget();

        logAIAction("🚶 PHASE 2: MOVE");
        logAIAction("   → From: Column " + (currentPos.column() + 1) + ", Row " + (currentPos.row() + 1));
        logAIAction("   → To: Column " + (targetPos.column() + 1) + ", Row " + (targetPos.row() + 1));

        if (currentPos.equals(targetPos)) {
            logAIAction("   ⚠️  AI stays in place");
        }

        MovePawnCommand moveCmd = new MovePawnCommand(playerId, targetPos);
        executeMovePawnUseCase.execute(playerId, moveCmd);

        logAIAction("   ✅ Move executed");
        logAIAction("");

        // LOGGING: Turn Complete
        logAIAction("╔═══════════════════════════════════════════╗");
        logAIAction("   ✅ AI TURN COMPLETE - " + playerName  );
        logAIAction("╚═══════════════════════════════════════════╝");
        logAIAction("");
    }

    /**
     * Executes only the pawn move action for the AI player.
     * Used when the push phase has already been completed.
     *
     * @param game the current state of the game
     * @param playerId the unique identifier of the AI player
     */
    public void executeMove(Game game, String playerId) {
        AiDecision decision = aiStrategySelector.calculateMove(game);

        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        MovePawnCommand moveCmd = new MovePawnCommand(playerId, moveDecision.getTarget());
        executeMovePawnUseCase.execute(playerId, moveCmd);
    }

    // ===================================================================
    // PRIVATE HELPER METHODS
    // ===================================================================

    /**
     * Pauses execution for a specified duration (for visual clarity in UI).
     *
     * @param millis duration in milliseconds
     */
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Logs AI actions to console for debugging.
     *
     * @param message the message to log
     */
    private void logAIAction(String message) {
        System.out.println(message);
    }

    /**
     * Calculates rotated entrances based on the number of clockwise rotations.
     * Temporary helper method - delegates to similar logic that exists in helpers.
     *
     * @param originalEntrances the original set of entrances
     * @param rotations the number of 90-degree clockwise rotations
     * @return list of rotated entrance directions
     */
    private List<Direction> calculateRotatedEntrances(
            java.util.Set<Direction> originalEntrances,
            int rotations) {
        java.util.List<Direction> entrances = new java.util.ArrayList<>(originalEntrances);

        for (int i = 0; i < rotations; i++) {
            entrances = rotateEntrancesClockwise(entrances);
        }

        return entrances;
    }

    /**
     * Rotates a list of entrances by 90 degrees clockwise.
     *
     * @param entrances the list of entrances to rotate
     * @return the rotated list
     */
    private List<Direction> rotateEntrancesClockwise(List<Direction> entrances) {
        java.util.List<Direction> rotated = new java.util.ArrayList<>();
        for (Direction dir : entrances) {
            rotated.add(rotateDirectionClockwise(dir));
        }
        return rotated;
    }

    /**
     * Rotates a single direction by 90 degrees clockwise.
     *
     * @param dir the direction to rotate
     * @return the rotated direction
     */
    private Direction rotateDirectionClockwise(Direction dir) {
        return switch (dir) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };
    }
}