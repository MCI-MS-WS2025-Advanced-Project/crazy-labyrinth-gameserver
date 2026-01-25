package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link BonusUsageDecider}.
 * <p>
 * Only "real logic" tests: no pure null/guard-clause tests.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class BonusUsageDeciderTest {

    private BoardSimulationHelper boardSimulationHelper;
    private MoveTargetHelper moveTargetHelper;
    private BonusUsageDecider sut;

    @BeforeEach
    void setUp() {
        boardSimulationHelper = mock(BoardSimulationHelper.class);
        moveTargetHelper = mock(MoveTargetHelper.class);
        sut = new BonusUsageDecider(boardSimulationHelper, moveTargetHelper);
    }

    @Nested
    class BeamForTreasure {

        /**
         * UT-AISERVER-36:
         * If treasure tile is occupied, BEAM is not used.
         */
        @Test
        @DisplayName("UT-AISERVER-36: tryUseBeamForDirectTreasure returns null when target occupied")
        void beamTargetOccupiedReturnsNull() {
            // given
            Game game = mock(Game.class);
            Board board = mock(Board.class);
            Player player = mock(Player.class);
            Coordinates treasurePos = new Coordinates(2, 3);

            when(player.getId()).thenReturn("AI-1");
            when(player.getAvailableBonuses()).thenReturn(List.of(BonusType.BEAM));
            when(moveTargetHelper.isPositionOccupied(game, treasurePos, "AI-1")).thenReturn(true);

            // when
            AiDecision decision = sut.tryUseBeamForDirectTreasure(game, board, player, treasurePos);

            // then
            assertNull(decision);
            verify(moveTargetHelper).isPositionOccupied(game, treasurePos, "AI-1");
            verifyNoInteractions(boardSimulationHelper);
        }

        /**
         * UT-AISERVER-37:
         * Happy path: BEAM available + target unoccupied => decision beams and moves onto treasurePos.
         *
         */
        @Test
        @DisplayName("UT-AISERVER-37: tryUseBeamForDirectTreasure returns decision when BEAM available and target free")
        void beamHappyPathReturnsDecision() {
            // given
            Game game = mock(Game.class);
            Board board = mock(Board.class);
            Player player = mock(Player.class);
            Coordinates treasurePos = new Coordinates(2, 3);

            when(player.getId()).thenReturn("AI-1");
            when(player.getAvailableBonuses()).thenReturn(List.of(BonusType.BEAM));
            when(moveTargetHelper.isPositionOccupied(game, treasurePos, "AI-1")).thenReturn(false);

            // when
            AiDecision decision = sut.tryUseBeamForDirectTreasure(game, board, player, treasurePos);

            // then
            assertNotNull(decision);

            assertNotNull(decision.getBonusDecision());
            assertEquals(BonusType.BEAM, decision.getBonusDecision().getBonusType());
            assertEquals(treasurePos, decision.getBonusDecision().getBeamTarget());

            assertNotNull(decision.getMoveDecision());
            assertEquals(treasurePos, decision.getMoveDecision().getTarget());

            verify(moveTargetHelper).isPositionOccupied(game, treasurePos, "AI-1");
            verifyNoInteractions(boardSimulationHelper);
        }
    }

    @Nested
    class SwapForGoal {

        /**
         * UT-AISERVER-38:
         * If an opponent already stands on goalPos => choose that opponent immediately (no pathfinding needed).
         *
         */
        @Test
        @DisplayName("UT-AISERVER-38: tryUseSwapIfItEnablesGoal returns swap decision when opponent stands on goal")
        void swapGoalOccupiedByOpponentReturnsSwapDecision() {
            // given
            Game game = mock(Game.class);
            Player ai = mock(Player.class);
            Player opponent = mock(Player.class);

            Coordinates goalPos = new Coordinates(2, 2);

            when(ai.getId()).thenReturn("AI-1");
            when(ai.getAvailableBonuses()).thenReturn(List.of(BonusType.SWAP));

            when(opponent.getId()).thenReturn("P-2");
            when(opponent.getCurrentPosition()).thenReturn(goalPos);

            when(game.getPlayers()).thenReturn(List.of(ai, opponent));

            // when
            AiDecision decision = sut.tryUseSwapIfItEnablesGoal(game, ai, goalPos);

            // then
            assertNotNull(decision);

            assertNotNull(decision.getBonusDecision());
            assertEquals(BonusType.SWAP, decision.getBonusDecision().getBonusType());
            assertEquals("P-2", decision.getBonusDecision().getSwapTargetPlayerId());

            assertNotNull(decision.getMoveDecision());
            assertEquals(goalPos, decision.getMoveDecision().getTarget());

            verify(game).getPlayers();
            verifyNoInteractions(boardSimulationHelper);
            verifyNoInteractions(moveTargetHelper);
        }
    }
}
