package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

class OpponentThreatDetectorTest {

    private static OpponentThreatDetector createSutWithMockedPathService(
            BoardSimulationHelper boardSimulationHelper,
            PathFindingService pathFindingService
    ) {
        OpponentThreatDetector sut = new OpponentThreatDetector(boardSimulationHelper);

        try {
            Field f = OpponentThreatDetector.class.getDeclaredField("pathFindingService");
            f.setAccessible(true);
            f.set(sut, pathFindingService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mocked PathFindingService via reflection", e);
        }

        return sut;
    }

    /**
     * UT-AISERVER-50:
     * Opponent has no current target (all treasures collected) and can reach home immediately without push
     * => canOpponentWinNextTurn returns true.
     */
    @Test
    @DisplayName("UT-AISERVER-50: canOpponentWinNextTurn returns true when opponent can reach home immediately without push")
    void opponentNoTargetHomeReachableNowReturnsTrue() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);
        OpponentThreatDetector sut = createSutWithMockedPathService(boardSimulationHelper, pathFindingService);

        Game game = mock(Game.class);
        Board board = mock(Board.class);

        Player ai = mock(Player.class);
        when(ai.getId()).thenReturn("AI-1");
        when(game.getCurrentPlayer()).thenReturn(ai);

        Player opponent = mock(Player.class);
        when(opponent.getId()).thenReturn("P-2");
        when(opponent.getCurrentTarget()).thenReturn(null);

        Coordinates oppPos = new Coordinates(1, 1);
        Coordinates oppHome = new Coordinates(1, 3);
        when(opponent.getCurrentPosition()).thenReturn(oppPos);
        when(opponent.getHomePosition()).thenReturn(oppHome);

        when(game.getPlayers()).thenReturn(List.of(ai, opponent));

        when(pathFindingService.findPath(eq(board), eq(oppPos), eq(oppHome)))
                .thenReturn(List.of(oppPos, new Coordinates(1, 2), oppHome));

        // when
        boolean result = sut.canOpponentWinNextTurn(game, board);

        // then
        assertTrue(result);
        verify(pathFindingService).findPath(eq(board), eq(oppPos), eq(oppHome));
        verifyNoMoreInteractions(pathFindingService);
    }

    /**
     * UT-AISERVER-51:
     * Opponent has no current target, cannot reach home now,
     * and there exists at least one AI push + opponent response that allows reaching home
     * => canOpponentWinNextTurn returns true.
     */
    @Test
    @DisplayName("UT-AISERVER-51: canOpponentWinNextTurn returns true when opponent can win after some AI push and opponent push")
    void opponentNoTargetWinAfterSomeAiPushReturnsTrue() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);
        OpponentThreatDetector sut = createSutWithMockedPathService(boardSimulationHelper, pathFindingService);

        Game game = mock(Game.class);
        Board board = mock(Board.class);

        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);

        Player ai = mock(Player.class);
        when(ai.getId()).thenReturn("AI-1");
        when(game.getCurrentPlayer()).thenReturn(ai);

        Player opponent = mock(Player.class);
        when(opponent.getId()).thenReturn("P-2");
        when(opponent.getCurrentTarget()).thenReturn(null);

        Coordinates oppPos = new Coordinates(1, 1);
        Coordinates oppHome = new Coordinates(1, 3);
        when(opponent.getCurrentPosition()).thenReturn(oppPos);
        when(opponent.getHomePosition()).thenReturn(oppHome);

        when(game.getPlayers()).thenReturn(List.of(ai, opponent));


        when(pathFindingService.findPath(eq(board), eq(oppPos), eq(oppHome))).thenReturn(Collections.emptyList());


        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));


        when(board.canShift(1, Direction.RIGHT)).thenReturn(true);
        when(board.canShift(1, Direction.LEFT)).thenReturn(false);
        when(board.canShift(1, Direction.UP)).thenReturn(false);
        when(board.canShift(1, Direction.DOWN)).thenReturn(false);

        when(boardSimulationHelper.isReversePush(board, 1, Direction.RIGHT)).thenReturn(false);

        // Opponent after AI push
        Coordinates oppAfterAiPush = new Coordinates(1, 2);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(oppPos), eq(1), eq(Direction.RIGHT), eq(7), eq(7)))
                .thenReturn(oppAfterAiPush);

        // Tile pushed out after AI push
        Tile pushedOut = mock(Tile.class);
        when(pushedOut.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));
        when(boardSimulationHelper.getTilePushedOut(board, 1, Direction.RIGHT)).thenReturn(pushedOut);

        // Rotated entrances
        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt()))
                .thenReturn(List.of(Direction.UP, Direction.RIGHT));

        // Opponent after both pushes (AI RIGHT then opponent RIGHT)
        Coordinates oppAfterBoth = new Coordinates(1, 3);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(oppAfterAiPush), eq(1), eq(Direction.RIGHT), eq(7), eq(7)))
                .thenReturn(oppAfterBoth);

        // Winning path after two pushes exists (return contains home)
        when(pathFindingService.findPathAfterTwoPushes(
                eq(board),
                eq(1), eq(Direction.RIGHT), eq(0),
                eq(1), eq(Direction.RIGHT), eq(0),
                eq(oppAfterBoth),
                eq(oppHome)
        )).thenReturn(List.of(oppAfterBoth, oppHome));

        // when
        boolean result = sut.canOpponentWinNextTurn(game, board);

        // then
        assertTrue(result);
        verify(pathFindingService).findPath(eq(board), eq(oppPos), eq(oppHome));
        verify(pathFindingService, atLeastOnce()).findPathAfterTwoPushes(
                eq(board),
                eq(1), eq(Direction.RIGHT), eq(0),
                eq(1), eq(Direction.RIGHT), anyInt(),
                any(Coordinates.class),
                eq(oppHome)
        );
    }

    /**
     * UT-AISERVER-52:
     * canOpponentWinAfterThisPush: after chosen AI push, there exists an opponent push+rotation that enables reaching home
     * => returns true (early exit).
     */
    @Test
    @DisplayName("UT-AISERVER-52: canOpponentWinAfterThisPush returns true when any opponent continuation reaches home")
    void canOpponentWinAfterThisPushWinningContinuationReturnsTrue() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        PathFindingService pathFindingService = mock(PathFindingService.class);
        OpponentThreatDetector sut = createSutWithMockedPathService(boardSimulationHelper, pathFindingService);

        Board board = mock(Board.class);
        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);

        Player opponent = mock(Player.class);
        Coordinates opponentHome = new Coordinates(6, 6);
        when(opponent.getHomePosition()).thenReturn(opponentHome);

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));


        when(board.canShift(1, Direction.RIGHT)).thenReturn(true);
        when(board.canShift(1, Direction.LEFT)).thenReturn(false);
        when(board.canShift(1, Direction.UP)).thenReturn(false);
        when(board.canShift(1, Direction.DOWN)).thenReturn(false);

        int aiPushIndex = 1;
        Direction aiPushDirection = Direction.UP;
        int aiRotations = 0;


        when(boardSimulationHelper.isReversePush(eq(board), eq(aiPushIndex), eq(aiPushDirection))).thenReturn(false);

        Coordinates oppAfterAiPush = new Coordinates(2, 2);
        Coordinates oppAfterBoth = new Coordinates(2, 3);

        when(boardSimulationHelper.calculatePositionAfterPush(
                eq(oppAfterAiPush),
                eq(1),
                eq(Direction.RIGHT),
                eq(7),
                eq(7)
        )).thenReturn(oppAfterBoth);

        when(pathFindingService.findPathAfterTwoPushes(
                eq(board),
                eq(aiPushIndex), eq(aiPushDirection), eq(aiRotations),
                eq(1), eq(Direction.RIGHT), eq(0),
                eq(oppAfterBoth),
                eq(opponentHome)
        )).thenReturn(List.of(oppAfterBoth, opponentHome));

        // when
        boolean result = sut.canOpponentWinAfterThisPush(
                board,
                aiPushIndex,
                aiPushDirection,
                aiRotations,
                opponent,
                oppAfterAiPush
        );

        // then
        assertTrue(result);

        verify(pathFindingService).findPathAfterTwoPushes(
                eq(board),
                eq(aiPushIndex), eq(aiPushDirection), eq(aiRotations),
                eq(1), eq(Direction.RIGHT), eq(0),
                eq(oppAfterBoth),
                eq(opponentHome)
        );
    }
}
