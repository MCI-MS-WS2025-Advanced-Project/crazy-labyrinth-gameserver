package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

class MoveTargetHelperTest {

    /**
     * UT-AISERVER-42:
     * Path contains an occupied end position after virtual push
     * => selects the farthest unoccupied coordinate (scans backwards).
     */
    @Test
    @DisplayName("UT-AISERVER-42: findBestUnoccupiedPositionAfterPush skips occupied end and returns farthest safe coordinate")
    void pathEndOccupiedAfterPushReturnsFarthestSafeCandidate() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        MoveTargetHelper sut = new MoveTargetHelper(boardSimulationHelper);

        Game game = mock(Game.class);
        Board board = mock(Board.class);
        when(game.getBoard()).thenReturn(board);
        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);

        String aiId = "AI-1";
        Player ai = mock(Player.class);
        when(ai.getId()).thenReturn(aiId);

        Player other = mock(Player.class);
        when(other.getId()).thenReturn("P-2");
        when(other.getCurrentPosition()).thenReturn(new Coordinates(0, 0));

        when(game.getPlayers()).thenReturn(List.of(ai, other));

        int pushIndex = 1;
        Direction pushDirection = Direction.RIGHT;

        Coordinates aiPosAfterPush = new Coordinates(4, 4);

        Coordinates c0 = new Coordinates(4, 4);
        Coordinates c1 = new Coordinates(4, 5);
        Coordinates c2 = new Coordinates(4, 6); // end of path (occupied after push)
        List<Coordinates> path = List.of(c0, c1, c2);

        Coordinates targetAfterPush = c2;

        when(boardSimulationHelper.calculatePositionAfterPush(
                eq(other.getCurrentPosition()),
                eq(pushIndex),
                eq(pushDirection),
                eq(7),
                eq(7)
        )).thenReturn(c2);

        // when
        Coordinates decision = sut.findBestUnoccupiedPositionAfterPush(
                game, path, targetAfterPush, aiId, pushIndex, pushDirection, aiPosAfterPush
        );

        // then
        assertEquals(c1, decision);
        verify(boardSimulationHelper, atLeastOnce()).calculatePositionAfterPush(
                any(Coordinates.class), eq(pushIndex), eq(pushDirection), eq(7), eq(7)
        );
    }

    /**
     * UT-AISERVER-43:
     * Path is empty (or null)
     * => falls back to aiPosAfterPush.
     */
    @Test
    @DisplayName("UT-AISERVER-43: findBestUnoccupiedPositionAfterPush returns aiPosAfterPush when path is empty")
    void emptyPathReturnsAiPosAfterPush() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        MoveTargetHelper sut = new MoveTargetHelper(boardSimulationHelper);

        Game game = mock(Game.class);

        Coordinates aiPosAfterPush = new Coordinates(2, 2);

        // when
        Coordinates decisionEmpty = sut.findBestUnoccupiedPositionAfterPush(
                game, List.of(), new Coordinates(9, 9), "AI-1", 1, Direction.UP, aiPosAfterPush
        );
        Coordinates decisionNull = sut.findBestUnoccupiedPositionAfterPush(
                game, null, new Coordinates(9, 9), "AI-1", 1, Direction.UP, aiPosAfterPush
        );

        // then
        assertEquals(aiPosAfterPush, decisionEmpty);
        assertEquals(aiPosAfterPush, decisionNull);
        verifyNoInteractions(boardSimulationHelper);
    }

    /**
     * UT-AISERVER-44:
     * Position is currently occupied by another player
     * => isPositionOccupied returns true.
     */
    @Test
    @DisplayName("UT-AISERVER-44: isPositionOccupied returns true when another player is on the position")
    void currentOccupationReturnsTrue() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        MoveTargetHelper sut = new MoveTargetHelper(boardSimulationHelper);

        Game game = mock(Game.class);

        String aiId = "AI-1";
        Player ai = mock(Player.class);
        when(ai.getId()).thenReturn(aiId);
        when(ai.getCurrentPosition()).thenReturn(new Coordinates(1, 1));

        Player other = mock(Player.class);
        when(other.getId()).thenReturn("P-2");
        when(other.getCurrentPosition()).thenReturn(new Coordinates(3, 3));

        when(game.getPlayers()).thenReturn(List.of(ai, other));

        // when
        boolean occupied = sut.isPositionOccupied(game, new Coordinates(3, 3), aiId);

        // then
        assertTrue(occupied);
        verifyNoInteractions(boardSimulationHelper);
    }

    /**
     * UT-AISERVER-45:
     * After virtual push, another player ends up on the checked position
     * => isPositionOccupiedAfterPush returns true.
     */
    @Test
    @DisplayName("UT-AISERVER-45: isPositionOccupiedAfterPush returns true when another player would occupy the position after push")
    void virtualOccupationReturnsTrue() {
        // given
        BoardSimulationHelper boardSimulationHelper = mock(BoardSimulationHelper.class);
        MoveTargetHelper sut = new MoveTargetHelper(boardSimulationHelper);

        Game game = mock(Game.class);
        Board board = mock(Board.class);
        when(game.getBoard()).thenReturn(board);
        when(board.getRows()).thenReturn(7);
        when(board.getCols()).thenReturn(7);

        String aiId = "AI-1";
        Player ai = mock(Player.class);
        when(ai.getId()).thenReturn(aiId);

        Player other = mock(Player.class);
        when(other.getId()).thenReturn("P-2");
        when(other.getCurrentPosition()).thenReturn(new Coordinates(0, 0));

        when(game.getPlayers()).thenReturn(List.of(ai, other));

        int pushIndex = 2;
        Direction pushDirection = Direction.DOWN;

        Coordinates occupiedAfterPush = new Coordinates(6, 6);
        when(boardSimulationHelper.calculatePositionAfterPush(
                eq(other.getCurrentPosition()),
                eq(pushIndex),
                eq(pushDirection),
                eq(7),
                eq(7)
        )).thenReturn(occupiedAfterPush);

        // when
        boolean result = sut.isPositionOccupiedAfterPush(
                game, occupiedAfterPush, aiId, pushIndex, pushDirection
        );

        // then
        assertTrue(result);
        verify(boardSimulationHelper).calculatePositionAfterPush(
                any(Coordinates.class), eq(pushIndex), eq(pushDirection), eq(7), eq(7)
        );
    }
}
