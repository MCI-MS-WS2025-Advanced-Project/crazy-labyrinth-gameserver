package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private final ExecuteBonusUseCase executeBonusUseCase;

    private static final Logger log = LoggerFactory.getLogger(AIPlayerService.class);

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
            ExecuteRotateTileUseCase executeRotateTileUseCase,
            ExecuteBonusUseCase executeBonusUseCase) {
        this.aiStrategySelector = aiStrategySelector;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeRotateTileUseCase = executeRotateTileUseCase;
        this.executeBonusUseCase = executeBonusUseCase;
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

        if (decision.isBonusTurn()) {
            Player aiPlayer = game.getPlayer(playerId);
            String playerName = aiPlayer.getName();

            log.warn("BONUS: Bot is executing a bonus turn!");

            // 1) Execute BONUS
            AiDecision.BonusDecision bonus = decision.getBonusDecision();

            // BEAM
            if (bonus.getBonusType() == BonusType.BEAM) {
                executeBonusUseCase.executeBeam(playerId, new UseBeamCommand(playerId, bonus.getBeamTarget()));
                log.warn("BONUS: Bot used bonus beam to " + bonus.getBeamTarget());
            }

            // PUSH FIXED
            if (bonus.getBonusType() == BonusType.PUSH_FIXED) {
                int r = (bonus.getRotations() == null) ? 0 : bonus.getRotations();
                for (int i = 0; i < r; i++) {
                    executeRotateTileUseCase.execute(playerId);
                    log.warn("ROTATION: Bot rotated Tile before push fixed with: " + bonus.getRotations() );
                }

                executeBonusUseCase.executePushFixed(
                        playerId,
                        new UsePushFixedCommand(playerId, bonus.getPushFixedIndex(), bonus.getPushFixedDirection())
                );
                log.warn("BONUS: Bot used bonus push fixed with index " + bonus.getPushFixedIndex() + " and direction " + bonus.getPushFixedDirection());
            }

            // SWAP
            if (bonus.getBonusType() == BonusType.SWAP) {
                executeBonusUseCase.executeSwap(
                        playerId,
                        bonus.getSwapTargetPlayerId());
                log.warn("BONUS: Bot used bonus swap to " + bonus.getSwapTargetPlayerId());
            }

            // 2) Execute MOVE
            Coordinates targetPos = decision.getMoveDecision().getTarget();
            executeMovePawnUseCase.execute(playerId, new MovePawnCommand(playerId, targetPos));
            log.warn("MOVE: bot moved to " + targetPos);

            log.warn("BONUS: Turn complete for bot:" + playerName);
            return;
        }

        // PUSH TWICE BONUS
        if (decision.isPushTwiceTurn()) {

            log.warn("BONUS DECISION IS PUSH TWICE TURN!");

            // === PREP PUSH #1 (rotations on current spare tile) ===
            AiDecision.PushDecision push1 = decision.getPushDecision();
            int rot1 = Math.floorMod(push1.getRotations(), 4);
            for (int i = 0; i < rot1; i++) {
                executeRotateTileUseCase.execute(playerId);
            }

            // === BONUS: PUSH_TWICE (MUST be before first push) ===
            executeBonusUseCase.executePushTwice(playerId);
            log.warn("EXECUTED BONUS PUSH_TWICE (before first push)");

            // === PUSH #1 ===
            executePushTileUseCase.execute(playerId,
                    new PushTileCommand(playerId, push1.getPushIndex(), push1.getPushDirection()));
            log.warn("EXECUTED FIRST PUSH!");

            // === PREP PUSH #2 (rotations on new spare tile after push #1) ===
            AiDecision.PushDecision push2 = decision.getSecondPushDecision();
            int rot2 = Math.floorMod(push2.getRotations(), 4);
            for (int i = 0; i < rot2; i++) {
                executeRotateTileUseCase.execute(playerId);
            }



            // === PUSH #2 ===
            executePushTileUseCase.execute(playerId,
                    new PushTileCommand(playerId, push2.getPushIndex(), push2.getPushDirection()));
            log.warn("EXECUTED SECOND PUSH!");

            // TODO: entfernen sobald bug gefunden
            // Safety net gegen Kollisionen
           /* boolean occupied = game.getPlayers().stream()
                    .anyMatch(p -> !p.getId().equals(playerId) && p.getCurrentPosition().equals(target));
            if (occupied) {
                target = currentPosAfterPushes;
            }*/

            // === MOVE ===
            Coordinates target = decision.getMoveDecision().getTarget();
            executeMovePawnUseCase.execute(playerId, new MovePawnCommand(playerId, target));
            log.warn("EXECUTED MOVE AFTER SECOND PUSH!");
            return;
        }


        if (!decision.isFullTurn()) {
            log.warn("BOT DECISION: Bot turn is not a full turn, only move!");
            return;
        }

        // === LOGGING: Turn Start ===
        Player aiPlayer = game.getPlayer(playerId);
        Treasure currentTreasure = aiPlayer.getCurrentTarget();
        String playerName = aiPlayer.getName();

        log.warn("Bot full turn started for player: " + playerName + "!");

        if (currentTreasure != null) {
            log.warn("TARGET: Bots current target is treasure " + currentTreasure.name() + "!");
        } else {
            log.warn("TARGET: Bots current target is HOME (all treasures collected)!");
        }

        // PHASE 1: PUSH
        AiDecision.PushDecision pushDecision = decision.getPushDecision();

        // 1) Rotate spare tile N times (each RotateTileCommand = 90° clockwise)
        int rotations = Math.floorMod(pushDecision.getRotations(), 4);
        for (int i = 0; i < rotations; i++) {
            executeRotateTileUseCase.execute(playerId);
            log.warn("ROTATION: Rotated spare tile (step " + (i + 1) + "/" + rotations + ")");
        }

        PushTileCommand pushCmd = new PushTileCommand(
                playerId,
                pushDecision.getPushIndex(),
                pushDecision.getPushDirection()
        );
        executePushTileUseCase.execute(playerId, pushCmd);

        log.warn("PHASE 1: push executed");
        log.warn("   → Index: " + pushDecision.getPushIndex());
        log.warn("   → Direction: " + pushDecision.getPushDirection());
        log.warn("   → Rotations: " + pushDecision.getRotations());

        // Todo: mit animation noch nötig?
        sleep(2000); // Pause for visual clarity

        // PHASE 2: MOVE
        Coordinates currentPos = game.getPlayer(playerId).getCurrentPosition();
        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        Coordinates targetPos = moveDecision.getTarget();

        if (currentPos.equals(targetPos)) {
            log.warn("Current position = target position: Bot stays in place!");
        }

        // TODO: DELET LOG for player positions and move target
        log.warn("📍 Player positions AFTER push:");
        for (Player p : game.getPlayers()) {
            Coordinates pos = p.getCurrentPosition();
            log.warn("   - " + p.getName() + " (" + p.getId() + "): row=" + pos.row() + ", col=" + pos.column());
        }

        Coordinates target = decision.getMoveDecision().getTarget();
        log.warn("🎯 Planned move target: row=" + target.row() + ", col=" + target.column());


        MovePawnCommand moveCmd = new MovePawnCommand(playerId, targetPos);
        executeMovePawnUseCase.execute(playerId, moveCmd);

        log.warn("PHASE 2: move executed");
        log.warn("   → From: Column " + (currentPos.column() + 1) + ", Row " + (currentPos.row() + 1));
        log.warn("   → To: Column " + (targetPos.column() + 1) + ", Row " + (targetPos.row() + 1));

        log.warn("Full bot turn complete for " + playerName  );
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

}