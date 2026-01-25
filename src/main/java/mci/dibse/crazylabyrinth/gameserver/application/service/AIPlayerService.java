package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.ai.OffensiveMoveCalculator;
import mci.dibse.crazylabyrinth.gameserver.application.ai.BoardSimulationHelper;
import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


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
    private final OffensiveMoveCalculator offensiveMoveCalculator;
    private final BoardSimulationHelper boardSimulationHelper;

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
            ExecuteBonusUseCase executeBonusUseCase,
            OffensiveMoveCalculator offensiveMoveCalculator,
            BoardSimulationHelper boardSimulationHelper) {
        this.aiStrategySelector = aiStrategySelector;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeRotateTileUseCase = executeRotateTileUseCase;
        this.executeBonusUseCase = executeBonusUseCase;
        this.offensiveMoveCalculator = offensiveMoveCalculator;
        this.boardSimulationHelper = boardSimulationHelper;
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

            log.info("BONUS: Bot is executing a bonus turn!");

            // 1) Execute BONUS
            AiDecision.BonusDecision bonus = decision.getBonusDecision();

            // BEAM
            if (bonus.getBonusType() == BonusType.BEAM) {
                executeBonusUseCase.executeBeam(playerId, new UseBeamCommand(playerId, bonus.getBeamTarget()));
                log.info("BONUS: Bot used bonus beam to " + bonus.getBeamTarget());
            }

            // PUSH FIXED
            if (bonus.getBonusType() == BonusType.PUSH_FIXED) {
                int r = (bonus.getRotations() == null) ? 0 : bonus.getRotations();
                for (int i = 0; i < r; i++) {
                    executeRotateTileUseCase.execute(playerId);
                    log.debug("ROTATION: Bot rotated Tile before push fixed with: " + bonus.getRotations());
                }

                executeBonusUseCase.executePushFixed(
                        playerId,
                        new UsePushFixedCommand(playerId, bonus.getPushFixedIndex(), bonus.getPushFixedDirection())
                );
                log.info("BONUS: Bot used bonus push fixed with index " + bonus.getPushFixedIndex() + " and direction " + bonus.getPushFixedDirection());
            }

            // SWAP
            if (bonus.getBonusType() == BonusType.SWAP) {
                executeBonusUseCase.executeSwap(
                        playerId,
                        bonus.getSwapTargetPlayerId());
                log.info("BONUS: Bot used bonus swap to " + bonus.getSwapTargetPlayerId());
            }

            // 2) Execute MOVE
            Coordinates targetPos;

            if (bonus.getBonusType() == BonusType.BEAM || bonus.getBonusType() == BonusType.SWAP) {

                Player aiPlayerAfterBonus = game.getPlayer(playerId);
                Board boardAfterBonus = game.getBoard();

                Coordinates newPos = aiPlayerAfterBonus.getCurrentPosition();
                Treasure newTargetTreasure = aiPlayerAfterBonus.getCurrentTarget();

                if (newTargetTreasure == null) {
                    // all treasures collected -> move towards home (move-only)
                    targetPos = offensiveMoveCalculator.calculateBestMoveWithoutPush(
                            game, boardAfterBonus, aiPlayerAfterBonus, newPos, aiPlayerAfterBonus.getHomePosition()
                    );
                    log.debug("MOVE (after " + bonus.getBonusType() + "): all treasures collected -> moving towards home " + targetPos);
                } else {
                    Coordinates newTreasurePos = boardSimulationHelper.findTreasurePosition(boardAfterBonus, newTargetTreasure);

                    targetPos = offensiveMoveCalculator.calculateBestMoveWithoutPush(
                            game, boardAfterBonus, aiPlayerAfterBonus, newPos, newTreasurePos
                    );
                    log.debug("MOVE (after " + bonus.getBonusType() + "): moving towards next treasure " + newTreasurePos + " via " + targetPos);
                }

            } else {
                // PUSH_FIXED or other bonus flows: keep planned move
                targetPos = decision.getMoveDecision().getTarget();
            }

            executeMovePawnUseCase.execute(playerId, new MovePawnCommand(playerId, targetPos));
            log.debug("MOVE: bot moved to " + targetPos);

            log.info("BONUS: Turn complete for bot:" + playerName);
            return;
        }

            // PUSH TWICE BONUS
        if (decision.isPushTwiceTurn()) {

            log.debug("BONUS: Bot is using push twice!");

            AiDecision.PushDecision push1 = decision.getPushDecision();
            int rot1 = Math.floorMod(push1.getRotations(), 4);
            for (int i = 0; i < rot1; i++) {
                executeRotateTileUseCase.execute(playerId);
            }

            // Bonus
            executeBonusUseCase.executePushTwice(playerId);
            log.debug("EXECUTED BONUS PUSH_TWICE (before first push)");

            // Push 1
            executePushTileUseCase.execute(playerId,
                    new PushTileCommand(playerId, push1.getPushIndex(), push1.getPushDirection()));
            log.debug("EXECUTED FIRST PUSH!");

            // Rotate Tile before Push 2
            AiDecision.PushDecision push2 = decision.getSecondPushDecision();
            int rot2 = Math.floorMod(push2.getRotations(), 4);
            for (int i = 0; i < rot2; i++) {
                executeRotateTileUseCase.execute(playerId);
            }



            // Push 2
            executePushTileUseCase.execute(playerId,
                    new PushTileCommand(playerId, push2.getPushIndex(), push2.getPushDirection()));
            log.debug("EXECUTED SECOND PUSH!");

            // === MOVE ===
            Coordinates target = decision.getMoveDecision().getTarget();
            executeMovePawnUseCase.execute(playerId, new MovePawnCommand(playerId, target));
            log.debug("EXECUTED MOVE AFTER SECOND PUSH!");
            return;
        }


        if (!decision.isFullTurn()) {
            log.info("BOT: Bot turn is not a full turn, only move!");
            return;
        }

        // === LOGGING: Turn Start ===
        Player aiPlayer = game.getPlayer(playerId);
        Treasure currentTreasure = aiPlayer.getCurrentTarget();
        String playerName = aiPlayer.getName();

        log.info("Bot full turn started for player: " + playerName + "!");

        if (currentTreasure != null) {
            log.info("TARGET: Bots current target is treasure " + currentTreasure.name() + "!");
        } else {
            log.info("TARGET: Bots current target is HOME (all treasures collected)!");
        }

        // PHASE 1: PUSH
        AiDecision.PushDecision pushDecision = decision.getPushDecision();

        // 1) Rotate spare tile N times (each RotateTileCommand = 90° clockwise)
        int rotations = Math.floorMod(pushDecision.getRotations(), 4);
        for (int i = 0; i < rotations; i++) {
            executeRotateTileUseCase.execute(playerId);
            log.info("ROTATION: Rotated spare tile (step " + (i + 1) + "/" + rotations + ")");
        }

        PushTileCommand pushCmd = new PushTileCommand(
                playerId,
                pushDecision.getPushIndex(),
                pushDecision.getPushDirection()
        );
        executePushTileUseCase.execute(playerId, pushCmd);

        log.info("PHASE 1: push executed");
        log.info("   → Index: " + pushDecision.getPushIndex());
        log.info("   → Direction: " + pushDecision.getPushDirection());
        log.info("   → Rotations: " + pushDecision.getRotations());

        // Todo: mit animation noch nötig?
        sleep(2000); // Pause for visual clarity

        // PHASE 2: MOVE
        Coordinates currentPos = game.getPlayer(playerId).getCurrentPosition();
        AiDecision.MoveDecision moveDecision = decision.getMoveDecision();
        Coordinates targetPos = moveDecision.getTarget();

        if (currentPos.equals(targetPos)) {
            log.info("Current position = target position: Bot stays in place!");
        }


        Coordinates target = decision.getMoveDecision().getTarget();



        MovePawnCommand moveCmd = new MovePawnCommand(playerId, targetPos);
        executeMovePawnUseCase.execute(playerId, moveCmd);

        log.info("PHASE 2: move executed");
        log.info("   → From: Column " + (currentPos.column() + 1) + ", Row " + (currentPos.row() + 1));
        log.info("   → To: Column " + (targetPos.column() + 1) + ", Row " + (targetPos.row() + 1));

        log.info("Bot turn complete for " + playerName  );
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