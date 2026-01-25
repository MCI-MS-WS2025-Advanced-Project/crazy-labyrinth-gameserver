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
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;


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
    private final TaskScheduler taskScheduler;
    private final GameRepositoryPort gameRepository;
    private final PlayerContextService playerContextService;

    private final long pushDelayMs;
    private final long moveDelayMs;

    private static final Logger log = LoggerFactory.getLogger(AIPlayerService.class);

    /**
     * Constructs the AIPlayerService with the required dependencies.
     *
     * @param aiStrategySelector the strategy selector for AI decisions
     * @param executePushTileUseCase the use case for executing tile push actions
     * @param executeMovePawnUseCase the use case for executing pawn move actions
     * @param executeRotateTileUseCase the use case for executing tile rotation actions
     * @param executeBonusUseCase the use case for executing bonus actions
     * @param offensiveMoveCalculator calculator for AI movement decisions
     * @param boardSimulationHelper helper for board state simulation
     * @param taskScheduler scheduler for asynchronous task execution
     * @param gameRepository repository for retrieving game state
     * @param playerContextService service for checking player state
     * @param pushDelayMs delay in ms before executing push/bonus phase
     * @param moveDelayMs delay in ms before executing move phase
     */
    public AIPlayerService(
            AIStrategySelector aiStrategySelector,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase,
            ExecuteRotateTileUseCase executeRotateTileUseCase,
            ExecuteBonusUseCase executeBonusUseCase,
            OffensiveMoveCalculator offensiveMoveCalculator,
            BoardSimulationHelper boardSimulationHelper,
            TaskScheduler taskScheduler,
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            @Value("${game.ai.push-delay-ms:1000}") long pushDelayMs,
            @Value("${game.ai.move-delay-ms:2000}") long moveDelayMs) {
        this.aiStrategySelector = aiStrategySelector;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeRotateTileUseCase = executeRotateTileUseCase;
        this.executeBonusUseCase = executeBonusUseCase;
        this.offensiveMoveCalculator = offensiveMoveCalculator;
        this.boardSimulationHelper = boardSimulationHelper;
        this.taskScheduler = taskScheduler;
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.pushDelayMs = pushDelayMs;
        this.moveDelayMs = moveDelayMs;
    }

    /**
     * Executes a complete turn for the AI player using asynchronous scheduling.
     * <p>
     * Strategy:
     * 1. Immediately execute rotation phase (synchronous)
     * 2. Schedule push/bonus phase with delay
     * 3. After push/bonus, schedule move phase with delay
     * <p>
     * Each scheduled phase validates that execution is still needed before proceeding.
     *
     * @param game the current state of the game
     * @param playerId the unique identifier of the AI player
     */
    public void executeFullTurn(Game game, String playerId) {
        AiDecision decision = aiStrategySelector.calculateFullTurn(game);

        // Handle Bonus Turn (BEAM, SWAP, PUSH_FIXED)
        if (decision.isBonusTurn()) {
            executeBonusTurn(game, playerId, decision);
            return;
        }

        // Handle Push Twice Bonus
        if (decision.isPushTwiceTurn()) {
            executePushTwiceTurn(game, playerId, decision);
            return;
        }

        // Handle incomplete turn (shouldn't happen in full turn)
        if (!decision.isFullTurn()) {
            log.info("BOT: Bot turn is not a full turn, only move!");
            return;
        }

        // === STANDARD FULL TURN ===
        executeStandardFullTurn(game, playerId, decision);
    }

    /**
     * Executes a bonus turn (BEAM, SWAP, or PUSH_FIXED).
     * These bonuses execute immediately, then schedule the move phase.
     */
    private void executeBonusTurn(Game game, String playerId, AiDecision decision) {
        Player aiPlayer = game.getPlayer(playerId);
        String playerName = aiPlayer.getName();

        log.info("BONUS: Bot is executing a bonus turn!");

        AiDecision.BonusDecision bonus = decision.getBonusDecision();

        // Immediately execute rotation if needed
        if (bonus.getBonusType() == BonusType.PUSH_FIXED) {
            int r = (bonus.getRotations() == null) ? 0 : bonus.getRotations();
            for (int i = 0; i < r; i++) {
                executeRotateTileUseCase.execute(playerId);
                log.debug("ROTATION: Bot rotated Tile before push fixed with: " + bonus.getRotations());
            }
        }

        // Schedule bonus execution with push delay
        taskScheduler.schedule(() -> {
            if (!shouldExecutePhase(playerId)) {
                log.info("AI: Skipping bonus phase - player {} is no longer AI-controlled, connected, or not current player", playerId);
                return;
            }

            try {
                executeBonusPhase(playerId, bonus);

                // Calculate move target after bonus (for BEAM/SWAP, position may have changed)
                Coordinates targetPos = calculateMoveTargetAfterBonus(playerId, decision, bonus);

                // Schedule move phase
                scheduleMovePhase(playerId, targetPos, playerName);
            } catch (Exception e) {
                log.error("AI: Error executing bonus phase for player {}: {}", playerId, e.getMessage(), e);
            }
        }, Instant.now().plusMillis(pushDelayMs));
    }

    /**
     * Executes the actual bonus action.
     */
    private void executeBonusPhase(String playerId, AiDecision.BonusDecision bonus) {
        if (bonus.getBonusType() == BonusType.BEAM) {
            executeBonusUseCase.executeBeam(playerId, new UseBeamCommand(playerId, bonus.getBeamTarget()));
            log.info("BONUS: Bot used bonus beam to " + bonus.getBeamTarget());
        } else if (bonus.getBonusType() == BonusType.PUSH_FIXED) {
            executeBonusUseCase.executePushFixed(
                    playerId,
                    new UsePushFixedCommand(playerId, bonus.getPushFixedIndex(), bonus.getPushFixedDirection())
            );
            log.info("BONUS: Bot used bonus push fixed with index " + bonus.getPushFixedIndex() + " and direction " + bonus.getPushFixedDirection());
        } else if (bonus.getBonusType() == BonusType.SWAP) {
            executeBonusUseCase.executeSwap(playerId, bonus.getSwapTargetPlayerId());
            log.info("BONUS: Bot used bonus swap to " + bonus.getSwapTargetPlayerId());
        }
    }

    /**
     * Calculates the move target after a bonus action.
     * For BEAM/SWAP, recalculates based on new position.
     * For PUSH_FIXED, uses the original decision.
     */
    private Coordinates calculateMoveTargetAfterBonus(String playerId, AiDecision decision, AiDecision.BonusDecision bonus) {
        if (bonus.getBonusType() == BonusType.BEAM || bonus.getBonusType() == BonusType.SWAP) {
            Game currentGame = gameRepository.getGame();
            if (currentGame == null) return decision.getMoveDecision().getTarget();

            Player aiPlayerAfterBonus = currentGame.getPlayer(playerId);
            Board boardAfterBonus = currentGame.getBoard();
            Coordinates newPos = aiPlayerAfterBonus.getCurrentPosition();
            Treasure newTargetTreasure = aiPlayerAfterBonus.getCurrentTarget();

            if (newTargetTreasure == null) {
                Coordinates homePos = aiPlayerAfterBonus.getHomePosition();
                log.debug("MOVE (after " + bonus.getBonusType() + "): all treasures collected -> moving towards home " + homePos);
                return offensiveMoveCalculator.calculateBestMoveWithoutPush(
                        currentGame, boardAfterBonus, aiPlayerAfterBonus, newPos, homePos
                );
            } else {
                Coordinates newTreasurePos = boardSimulationHelper.findTreasurePosition(boardAfterBonus, newTargetTreasure);
                log.debug("MOVE (after " + bonus.getBonusType() + "): moving towards next treasure " + newTreasurePos);
                return offensiveMoveCalculator.calculateBestMoveWithoutPush(
                        currentGame, boardAfterBonus, aiPlayerAfterBonus, newPos, newTreasurePos
                );
            }
        } else {
            return decision.getMoveDecision().getTarget();
        }
    }

    /**
     * Executes a push-twice bonus turn.
     * Rotates, executes bonus, then two pushes immediately, then schedules move.
     */
    private void executePushTwiceTurn(Game game, String playerId, AiDecision decision) {
        log.debug("BONUS: Bot is using push twice!");

        // Immediately execute rotation for first push
        AiDecision.PushDecision push1 = decision.getPushDecision();
        int rot1 = Math.floorMod(push1.getRotations(), 4);
        for (int i = 0; i < rot1; i++) {
            executeRotateTileUseCase.execute(playerId);
        }

        // Schedule bonus and pushes with push delay
        taskScheduler.schedule(() -> {
            if (!shouldExecutePhase(playerId)) {
                log.info("AI: Skipping push-twice phase - player {} is no longer AI-controlled, connected, or not current player", playerId);
                return;
            }

            try {
                // Execute bonus
                executeBonusUseCase.executePushTwice(playerId);
                log.debug("EXECUTED BONUS PUSH_TWICE (before first push)");

                // Push 1
                executePushTileUseCase.execute(playerId,
                        new PushTileCommand(playerId, push1.getPushIndex(), push1.getPushDirection()));
                log.debug("EXECUTED FIRST PUSH!");

                // Rotate for Push 2
                AiDecision.PushDecision push2 = decision.getSecondPushDecision();
                int rot2 = Math.floorMod(push2.getRotations(), 4);
                for (int i = 0; i < rot2; i++) {
                    executeRotateTileUseCase.execute(playerId);
                }

                // Push 2
                executePushTileUseCase.execute(playerId,
                        new PushTileCommand(playerId, push2.getPushIndex(), push2.getPushDirection()));
                log.debug("EXECUTED SECOND PUSH!");

                // Schedule move
                Coordinates target = decision.getMoveDecision().getTarget();
                scheduleMovePhase(playerId, target, game.getPlayer(playerId).getName());
            } catch (Exception e) {
                log.error("AI: Error executing push-twice turn for player {}: {}", playerId, e.getMessage(), e);
            }
        }, Instant.now().plusMillis(pushDelayMs));
    }

    /**
     * Executes a standard full turn with rotation, push, and move phases.
     */
    private void executeStandardFullTurn(Game game, String playerId, AiDecision decision) {
        Player aiPlayer = game.getPlayer(playerId);
        Treasure currentTreasure = aiPlayer.getCurrentTarget();
        String playerName = aiPlayer.getName();

        log.info("Bot full turn started for player: " + playerName + "!");

        if (currentTreasure != null) {
            log.info("TARGET: Bots current target is treasure " + currentTreasure.name() + "!");
        } else {
            log.info("TARGET: Bots current target is HOME (all treasures collected)!");
        }

        // PHASE 1: Immediately execute rotation
        AiDecision.PushDecision pushDecision = decision.getPushDecision();
        int rotations = Math.floorMod(pushDecision.getRotations(), 4);
        for (int i = 0; i < rotations; i++) {
            executeRotateTileUseCase.execute(playerId);
            log.info("ROTATION: Rotated spare tile (step " + (i + 1) + "/" + rotations + ")");
        }

        // PHASE 2: Schedule push with delay
        taskScheduler.schedule(() -> {
            if (!shouldExecutePhase(playerId)) {
                log.info("AI: Skipping push phase - player {} is no longer AI-controlled, connected, or not current player", playerId);
                return;
            }

            try {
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

                // Schedule move phase
                Coordinates targetPos = decision.getMoveDecision().getTarget();
                scheduleMovePhase(playerId, targetPos, playerName);
            } catch (Exception e) {
                log.error("AI: Error executing push phase for player {}: {}", playerId, e.getMessage(), e);
            }
        }, Instant.now().plusMillis(pushDelayMs));
    }

    /**
     * Schedules the move phase with validation.
     */
    private void scheduleMovePhase(String playerId, Coordinates targetPos, String playerName) {
        taskScheduler.schedule(() -> {
            if (!shouldExecutePhase(playerId)) {
                log.info("AI: Skipping move phase - player {} is no longer AI-controlled, connected, or not current player", playerId);
                return;
            }

            try {
                Game currentGame = gameRepository.getGame();
                if (currentGame == null) {
                    log.warn("AI: Game not found, skipping move phase for player {}", playerId);
                    return;
                }

                Coordinates currentPos = currentGame.getPlayer(playerId).getCurrentPosition();

                if (currentPos.equals(targetPos)) {
                    log.info("Current position = target position: Bot stays in place!");
                }

                MovePawnCommand moveCmd = new MovePawnCommand(playerId, targetPos);
                executeMovePawnUseCase.execute(playerId, moveCmd);

                log.info("PHASE 2: move executed");
                log.info("   → From: Column " + (currentPos.column() + 1) + ", Row " + (currentPos.row() + 1));
                log.info("   → To: Column " + (targetPos.column() + 1) + ", Row " + (targetPos.row() + 1));

                log.info("Bot turn complete for " + playerName);
            } catch (Exception e) {
                log.error("AI: Error executing move phase for player {}: {}", playerId, e.getMessage(), e);
            }
        }, Instant.now().plusMillis(moveDelayMs));
    }

    /**
     * Validates whether AI should execute the next phase.
     * Checks:
     * - Game exists
     * - Player is current player
     * - Player is AI-controlled
     * - Player is not connected
     *
     * @param playerId the player ID to validate
     * @return true if execution should proceed, false otherwise
     */
    private boolean shouldExecutePhase(String playerId) {
        Game game = gameRepository.getGame();
        if (game == null) {
            log.debug("AI: Game not found, skipping phase for player {}", playerId);
            return false;
        }

        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null || !currentPlayer.getId().equals(playerId)) {
            log.debug("AI: Player {} is not the current player, skipping phase", playerId);
            return false;
        }

        if (!playerContextService.isAiControlled(playerId)) {
            log.debug("AI: Player {} is no longer AI-controlled, skipping phase", playerId);
            return false;
        }

        if (playerContextService.isConnected(playerId)) {
            log.debug("AI: Player {} is now connected, skipping phase", playerId);
            return false;
        }

        return true;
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

}

