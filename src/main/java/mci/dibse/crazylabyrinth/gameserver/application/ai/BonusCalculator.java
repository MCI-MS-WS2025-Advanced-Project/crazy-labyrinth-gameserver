package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.List;

// TODO: JAVA DOC überarbeiten

@Component
public class BonusCalculator {

    private final BoardSimulationHelper boardSimulationHelper;
    private final PathFindingService pathFindingService;

    public BonusCalculator(BoardSimulationHelper boardSimulationHelper) {
        this.boardSimulationHelper = boardSimulationHelper;
        this.pathFindingService = new PathFindingService();
    }

    /**
     * Picks an opportunistic bonus move target AFTER the already chosen push.
     * Does NOT re-evaluate pushes. Uses the same virtual push inputs as the treasure decision.
     */
    public Coordinates chooseBonusMoveTargetAfterChosenPush(
            Game game,
            Board board,
            Player currentPlayer,
            List<Coordinates> bonusPositions,
            int bestPushIndex,
            Direction bestPushDirection,
            List<Direction> bestRotatedEntrances,
            Coordinates bestAiPosAfterPush,
            Coordinates bestTreasurePosAfterPush,
            java.util.function.BiFunction<Coordinates, Coordinates, Integer> manhattanDistanceFn,
            BonusHelpers helpers
    ) {
        if (bonusPositions == null || bonusPositions.isEmpty()) return null;
        if (bestRotatedEntrances == null) return null;
        if (bestAiPosAfterPush == null || bestTreasurePosAfterPush == null) return null;

        Coordinates bonusMoveTarget = null;
        int bestBonusScore = Integer.MIN_VALUE;

        int distNow = manhattanDistanceFn.apply(bestAiPosAfterPush, bestTreasurePosAfterPush);

        for (Coordinates bonusPos : bonusPositions) {
            if (bonusPos == null) continue;

            Coordinates bonusPosAfterPush = boardSimulationHelper.calculatePositionAfterPush(
                    bonusPos,
                    bestPushIndex,
                    bestPushDirection,
                    board.getRows(),
                    board.getCols()
            );

            List<Coordinates> pathToBonus = pathFindingService.findPathAfterVirtualPush(
                    board,
                    bestPushIndex,
                    bestPushDirection,
                    bestRotatedEntrances,
                    bestAiPosAfterPush,
                    bonusPosAfterPush
            );

            boolean bonusReachable = pathToBonus != null && !pathToBonus.isEmpty()
                    && pathToBonus.contains(bonusPosAfterPush);

            if (!bonusReachable) continue;

            int distFromBonus = manhattanDistanceFn.apply(bonusPosAfterPush, bestTreasurePosAfterPush);
            boolean bonusOnWay = distFromBonus <= distNow + 1;
            if (!bonusOnWay) continue;

            int pathLen = pathToBonus.size() - 1;
            int score = 100_000 - pathLen * 100;

            boolean occupied = helpers.isPositionOccupiedAfterPush(
                    game, bonusPosAfterPush, currentPlayer.getId(), bestPushIndex, bestPushDirection
            );
            if (occupied) score -= 500;

            if (score > bestBonusScore) {
                bonusMoveTarget = !occupied
                        ? bonusPosAfterPush
                        : helpers.findBestUnoccupiedPositionAfterPush(
                        game, pathToBonus, bonusPosAfterPush, currentPlayer.getId(),
                        bestPushIndex, bestPushDirection, bestAiPosAfterPush
                );
                bestBonusScore = score;
            }
        }

        return bonusMoveTarget;
    }

    public interface BonusHelpers {
        boolean isPositionOccupiedAfterPush(Game game, Coordinates position, String excludePlayerId,
                                            int pushIndex, Direction pushDirection);

        Coordinates findBestUnoccupiedPositionAfterPush(Game game, List<Coordinates> path, Coordinates target,
                                                        String currentPlayerId, int pushIndex, Direction pushDirection,
                                                        Coordinates aiPosAfterPush);
    }
}
