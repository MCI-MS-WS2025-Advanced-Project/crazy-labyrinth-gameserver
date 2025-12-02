package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.domain.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Async wrapper service for AI decision making.
 * <p>
 * Provides asynchronous AI execution to prevent blocking game threads during
 * AI calculation. This service wraps the synchronous AiDecisionService and
 * executes it on a separate thread pool.
 * </p>
 * <p>
 * Addresses Issue #3.4: AI Service Integration Issues - Part 2 (Async Execution)
 * </p>
 * <p>
 * Note: The actual AI logic implementation is still TODO and returns placeholder
 * decisions. This service provides the infrastructure for proper async execution
 * once AI logic is implemented.
 * </p>
 */
@Service
public class AsyncAiService {

    private static final Logger log = LoggerFactory.getLogger(AsyncAiService.class);

    private final AiDecisionService aiDecisionService;

    public AsyncAiService(AiDecisionService aiDecisionService) {
        this.aiDecisionService = aiDecisionService;
    }

    /**
     * Calculates a full AI turn asynchronously.
     * <p>
     * Executes on a separate thread to avoid blocking the main game thread.
     * The returned CompletableFuture allows the caller to handle the result
     * when the AI calculation completes.
     * </p>
     * @param game the current game state
     * @return CompletableFuture containing the AI decision
     */
    @Async
    public CompletableFuture<AiDecision> calculateFullTurnAsync(Game game) {
        log.debug("Starting async AI calculation for game {}", game.getId());

        try {
            AiDecision decision = aiDecisionService.calculateFullTurn(game);
            log.debug("AI calculation completed for game {}", game.getId());
            return CompletableFuture.completedFuture(decision);
        } catch (Exception e) {
            log.error("AI calculation failed for game {}", game.getId(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Calculates only an AI move asynchronously.
     * <p>
     * Used when the AI player has already pushed a tile and only needs to move.
     * </p>
     * @param game the current game state
     * @return CompletableFuture containing the AI decision
     */
    @Async
    public CompletableFuture<AiDecision> calculateMoveAsync(Game game) {
        log.debug("Starting async AI move calculation for game {}", game.getId());

        try {
            AiDecision decision = aiDecisionService.calculateMove(game);
            log.debug("AI move calculation completed for game {}", game.getId());
            return CompletableFuture.completedFuture(decision);
        } catch (Exception e) {
            log.error("AI move calculation failed for game {}", game.getId(), e);
            return CompletableFuture.failedFuture(e);
        }
    }
}

