package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

class OffensiveMoveCalculatorTest {

    private static OffensiveMoveCalculator createSutWithMockedPathService(
            BoardSimulationHelper boardSimulationHelper,
            BonusCalculator bonusCalculator,
            BonusUsageDecider bonusUsageDecider,
            MoveTargetHelper moveTargetHelper,
            PathFindingService pathFindingService
    ) {
        OffensiveMoveCalculator sut = new OffensiveMoveCalculator(
                boardSimulationHelper, bonusCalculator, bonusUsageDecider, moveTargetHelper
        );

        try {
            Field f = OffensiveMoveCalculator.class.getDeclaredField("pathFindingService");
            f.setAccessible(true);
            f.set(sut, pathFindingService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mocked PathFindingService via reflection", e);
        }

        return sut;
    }

    /**
     * UT-AISERVER-46:
     * Treasure is reachable after chosen virtual push and treasure position is not occupied-after-push
     * => returns full turn (push + move) and moves directly to treasure-after-push.
     */
    @Test
    @DisplayName("UT-AISERVER-46: calculateOffensiveMove moves directly to treasure when reachable and unoccupied after push")
    void treasureReachableAndUnoccupiedMovesDirectlyToTreasure() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        BonusCalculator bonusCalculator = mock(BonusCalculator.class);
        BonusUsageDecider bonusUsageDecider = mock(BonusUsageDecider.class);
        MoveTargetHelper moveTargetHelper = mock(MoveTargetHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);

        OffensiveMoveCalculator sut = createSutWithMockedPathService(
                boardSimulationHelper, bonusCalculator, bonusUsageDecider, moveTargetHelper, pathFindingService
        );

        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Tile spare = mock(Tile.class);

        when(game.getBoard()).thenReturn(board);
        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);
        when(board.getSpareTile()).thenReturn(spare);
        when(spare.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));
        when(board.canShift(1, Direction.RIGHT)).thenReturn(true);
        when(boardSimulationHelper.isReversePush(board, 1, Direction.RIGHT)).thenReturn(false);

        List<Direction> rotatedEntrances = List.of(Direction.UP, Direction.RIGHT);
        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt())).thenReturn(rotatedEntrances);

        Player player = mock(Player.class);
        when(player.getId()).thenReturn("AI-1");
        when(player.getAvailableBonuses()).thenReturn(List.of()); // no bonus used

        Coordinates playerPos = new Coordinates(3, 3);
        Coordinates treasurePos = new Coordinates(0, 0);

        Coordinates playerAfterPush = new Coordinates(3, 4);
        Coordinates treasureAfterPush = new Coordinates(0, 1);

        when(boardSimulationHelper.calculatePositionAfterPush(eq(playerPos), eq(1), eq(Direction.RIGHT), eq(7), eq(7)))
                .thenReturn(playerAfterPush);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(treasurePos), eq(1), eq(Direction.RIGHT), eq(7), eq(7)))
                .thenReturn(treasureAfterPush);

        List<Coordinates> path = List.of(playerAfterPush, new Coordinates(2, 4), treasureAfterPush);
        when(pathFindingService.findPathAfterVirtualPush(
                eq(board),
                eq(1), eq(Direction.RIGHT), eq(rotatedEntrances),
                eq(playerAfterPush), eq(treasureAfterPush)
        )).thenReturn(path);

        when(moveTargetHelper.isPositionOccupiedAfterPush(
                eq(game), eq(treasureAfterPush), eq("AI-1"), eq(1), eq(Direction.RIGHT)
        )).thenReturn(false);

        when(boardSimulationHelper.findBonusPositions(board)).thenReturn(Collections.emptyList());

        // when
        AiDecision decision = sut.calculateOffensiveMove(game, board, player, playerPos, treasurePos);

        // then
        assertNotNull(decision);
        assertTrue(decision.isFullTurn());
        assertFalse(decision.isBonusTurn());
        assertFalse(decision.isPushTwiceTurn());

        assertNotNull(decision.getPushDecision());
        assertEquals(1, decision.getPushDecision().getPushIndex());
        assertEquals(Direction.RIGHT, decision.getPushDecision().getPushDirection());
        assertEquals(0, decision.getPushDecision().getRotations());

        assertNotNull(decision.getMoveDecision());
        assertEquals(treasureAfterPush, decision.getMoveDecision().getTarget());

        assertNull(decision.getBonusDecision());

        verifyNoInteractions(bonusUsageDecider);
        verifyNoInteractions(bonusCalculator);
    }

    /**
     * UT-AISERVER-47:
     * Treasure is not reachable with normal pushes
     * and BonusUsageDecider provides a PUSH_FIXED direct-goal turn
     * => returns that bonus decision immediately.
     */
    @Test
    @DisplayName("UT-AISERVER-47: calculateOffensiveMove returns PUSH_FIXED decision when treasure not reachable and PUSH_FIXED enables direct goal")
    void treasureNotReachablePushFixedEnablesGoalReturnsBonusDecision() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        BonusCalculator bonusCalculator = mock(BonusCalculator.class);
        BonusUsageDecider bonusUsageDecider = mock(BonusUsageDecider.class);
        MoveTargetHelper moveTargetHelper = mock(MoveTargetHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);

        OffensiveMoveCalculator sut = createSutWithMockedPathService(
                boardSimulationHelper, bonusCalculator, bonusUsageDecider, moveTargetHelper, pathFindingService
        );

        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Tile spare = mock(Tile.class);

        when(game.getBoard()).thenReturn(board);
        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);
        when(board.getSpareTile()).thenReturn(spare);
        when(spare.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));
        when(board.canShift(1, Direction.RIGHT)).thenReturn(true);
        when(boardSimulationHelper.isReversePush(board, 1, Direction.RIGHT)).thenReturn(false);

        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt()))
                .thenReturn(List.of(Direction.UP, Direction.RIGHT));

        Player player = mock(Player.class);
        when(player.getId()).thenReturn("AI-1");
        when(player.getAvailableBonuses()).thenReturn(List.of(BonusType.PUSH_FIXED));

        Coordinates playerPos = new Coordinates(3, 3);
        Coordinates treasurePos = new Coordinates(0, 0);

        when(boardSimulationHelper.calculatePositionAfterPush(any(Coordinates.class), anyInt(), any(Direction.class), anyInt(), anyInt()))
                .thenAnswer(inv -> inv.getArgument(0));

        when(pathFindingService.findPathAfterVirtualPush(any(), anyInt(), any(), anyList(), any(), any()))
                .thenReturn(Collections.emptyList()); // not reachable for all candidates

        AiDecision pushFixedDecision = new AiDecision(
                AiDecision.BonusDecision.pushFixed(1, Direction.RIGHT, 0),
                new AiDecision.MoveDecision(treasurePos)
        );

        when(bonusUsageDecider.tryUsePushFixedForDirectGoal(
                eq(game), eq(player), eq(playerPos), eq(treasurePos)
        )).thenReturn(pushFixedDecision);

        when(boardSimulationHelper.findBonusPositions(board)).thenReturn(Collections.emptyList());

        // when
        AiDecision decision = sut.calculateOffensiveMove(game, board, player, playerPos, treasurePos);

        // then
        assertSame(pushFixedDecision, decision);
        assertTrue(decision.isBonusTurn());
        assertNotNull(decision.getBonusDecision());
        assertEquals(BonusType.PUSH_FIXED, decision.getBonusDecision().getBonusType());

        verify(bonusUsageDecider).tryUsePushFixedForDirectGoal(eq(game), eq(player), eq(playerPos), eq(treasurePos));
        verifyNoInteractions(bonusCalculator);
    }

    /**
     * UT-AISERVER-48:
     * Move-to-home: BEAM is available
     * => beams directly to home (immediate win), no push evaluation.
     */
    @Test
    @DisplayName("UT-AISERVER-48: calculateMoveToHome uses BEAM immediately when available")
    void moveToHomeWithBeamAvailableBeamsToHome() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        BonusCalculator bonusCalculator = mock(BonusCalculator.class);
        BonusUsageDecider bonusUsageDecider = mock(BonusUsageDecider.class);
        MoveTargetHelper moveTargetHelper = mock(MoveTargetHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);

        OffensiveMoveCalculator sut = createSutWithMockedPathService(
                boardSimulationHelper, bonusCalculator, bonusUsageDecider, moveTargetHelper, pathFindingService
        );

        Game game = mock(Game.class);
        Board board = mock(Board.class);
        when(game.getBoard()).thenReturn(board);

        Player player = mock(Player.class);
        Coordinates home = new Coordinates(6, 6);

        when(player.getHomePosition()).thenReturn(home);
        when(player.getAvailableBonuses()).thenReturn(List.of(BonusType.BEAM));

        Coordinates currentPos = new Coordinates(1, 1);

        // when
        AiDecision decision = sut.calculateMoveToHome(game, player, currentPos);

        // then
        assertNotNull(decision);
        assertTrue(decision.isBonusTurn());
        assertNotNull(decision.getBonusDecision());
        assertEquals(BonusType.BEAM, decision.getBonusDecision().getBonusType());
        assertEquals(home, decision.getBonusDecision().getBeamTarget());

        assertNotNull(decision.getMoveDecision());
        assertEquals(home, decision.getMoveDecision().getTarget());

        assertNull(decision.getPushDecision());
        assertNull(decision.getSecondPushDecision());

        verifyNoInteractions(bonusUsageDecider);
        verifyNoInteractions(bonusCalculator);
        verifyNoInteractions(moveTargetHelper);
        verifyNoInteractions(pathFindingService);
    }

    /**
     * UT-AISERVER-49:
     * Best-move-without-push: goal reachable, but goal tile occupied
     * => chooses farthest unoccupied position along the path (scans backwards).
     */
    @Test
    @DisplayName("UT-AISERVER-49: calculateBestMoveWithoutPush returns best unoccupied path position when goal is occupied")
    void bestMoveWithoutPushGoalOccupiedReturnsBestUnoccupiedOnPath() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        BonusCalculator bonusCalculator = mock(BonusCalculator.class);
        BonusUsageDecider bonusUsageDecider = mock(BonusUsageDecider.class);
        MoveTargetHelper moveTargetHelper = mock(MoveTargetHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);

        OffensiveMoveCalculator sut = createSutWithMockedPathService(
                boardSimulationHelper, bonusCalculator, bonusUsageDecider, moveTargetHelper, pathFindingService
        );

        Game game = mock(Game.class);
        Board board = mock(Board.class);

        Player player = mock(Player.class);
        when(player.getId()).thenReturn("AI-1");

        Coordinates start = new Coordinates(1, 1);
        Coordinates mid = new Coordinates(1, 2);
        Coordinates goal = new Coordinates(1, 3);

        List<Coordinates> path = List.of(start, mid, goal);
        when(pathFindingService.findPath(eq(board), eq(start), eq(goal))).thenReturn(path);

        when(moveTargetHelper.isPositionOccupied(eq(game), eq(goal), eq("AI-1"))).thenReturn(true);
        when(moveTargetHelper.isPositionOccupied(eq(game), eq(mid), eq("AI-1"))).thenReturn(false);

        when(boardSimulationHelper.findBonusPositions(board)).thenReturn(Collections.emptyList());
        when(bonusCalculator.chooseBonusMoveTargetWithoutPush(any(), any(), any(), anyList(), any(), any()))
                .thenReturn(null);

        // when
        Coordinates best = sut.calculateBestMoveWithoutPush(game, board, player, start, goal);

        // then
        assertEquals(mid, best);
        verify(bonusCalculator).chooseBonusMoveTargetWithoutPush(eq(game), eq(board), eq(player), anyList(), eq(start), eq(goal));
        verifyNoInteractions(bonusUsageDecider);
    }
}
