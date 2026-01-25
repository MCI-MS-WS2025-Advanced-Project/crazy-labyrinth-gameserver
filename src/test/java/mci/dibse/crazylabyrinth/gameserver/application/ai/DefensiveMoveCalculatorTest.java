package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DefensiveMoveCalculator}.
 */
@ExtendWith(MockitoExtension.class)
class DefensiveMoveCalculatorTest {

    private BoardSimulationHelper boardSimulationHelper;
    private OpponentThreatDetector opponentThreatDetector;
    private MoveTargetHelper moveTargetHelper;

    private PathFindingService pathFindingService; // injected via reflection
    private DefensiveMoveCalculator sut;

    @BeforeEach
    void setUp() throws Exception {
        boardSimulationHelper = mock(BoardSimulationHelper.class);
        opponentThreatDetector = mock(OpponentThreatDetector.class);
        moveTargetHelper = mock(MoveTargetHelper.class);

        sut = new DefensiveMoveCalculator(boardSimulationHelper, opponentThreatDetector, moveTargetHelper);

        // Inject mock PathFindingService (class creates its own instance internally)
        pathFindingService = mock(PathFindingService.class);
        Field f = DefensiveMoveCalculator.class.getDeclaredField("pathFindingService");
        f.setAccessible(true);
        f.set(sut, pathFindingService);
    }

    /**
     * UT-AISERVER-39: A normal defensive push candidate exists that does not allow the dangerousopponent to win immediately or on the next turn.
     *
     * The AI does not own a {@link BonusType#PUSH_FIXED} bonus.
     * Therefore, the calculator must select the safe normal push
     * and return a defensive move decision without spending any bonus.
     *
     */
    @Test
    @DisplayName("UT-AISERVER-39: calculateDefensiveMove returns normal push when safe candidate exists and no PUSH_FIXED")
    void normalSafeCandidateNoPushFixedReturnsNormalPushDecision() {
        // given
        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Tile spare = mock(Tile.class);

        Player ai = mock(Player.class);
        Player opponent = mock(Player.class);

        Coordinates aiPos = new Coordinates(0, 0);
        Coordinates aiAfterPush = new Coordinates(0, 1);
        Coordinates oppPos = new Coordinates(2, 2);
        Coordinates oppAfterPush = new Coordinates(2, 2);
        Coordinates oppHome = new Coordinates(6, 6);
        Coordinates aiHome = new Coordinates(7, 7);

        when(game.getCurrentPlayer()).thenReturn(ai);
        when(game.getPlayers()).thenReturn(List.of(ai, opponent));

        when(ai.getId()).thenReturn("AI-1");
        when(ai.getCurrentPosition()).thenReturn(aiPos);

        lenient().when(ai.getCurrentTarget()).thenReturn(null);
        lenient().when(ai.getHomePosition()).thenReturn(aiHome);


        when(opponent.getId()).thenReturn("P-2");
        when(opponent.getCurrentTarget()).thenReturn(null);
        when(opponent.getCurrentPosition()).thenReturn(oppPos);
        when(opponent.getHomePosition()).thenReturn(oppHome);

        when(board.getRows()).thenReturn(9);
        when(board.getCols()).thenReturn(9);
        when(board.getSpareTile()).thenReturn(spare);


        when(spare.getShape()).thenReturn(TileShape.L_SHAPE);
        when(spare.getTreasure()).thenReturn(null);
        when(spare.getBonus()).thenReturn(null);
        when(spare.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));
        when(board.canShift(eq(1), any(Direction.class))).thenReturn(true);
        when(boardSimulationHelper.isReversePush(eq(board), eq(1), any(Direction.class))).thenReturn(false);


        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt()))
                .thenAnswer(inv -> new ArrayList<>((Set<Direction>) inv.getArgument(0)));

        when(boardSimulationHelper.calculatePositionAfterPush(eq(aiPos), eq(1), any(Direction.class), eq(9), eq(9)))
                .thenReturn(aiAfterPush);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(oppPos), eq(1), any(Direction.class), eq(9), eq(9)))
                .thenReturn(oppAfterPush);


        when(pathFindingService.findPathAfterVirtualPushWithTile(
                eq(board), eq(1), any(Direction.class), any(Tile.class),
                eq(oppAfterPush), eq(oppHome)
        )).thenReturn(List.of());

        // Safe: opponent cannot win next turn
        when(opponentThreatDetector.canOpponentWinAfterThisPush(
                eq(board), eq(1), any(Direction.class), anyInt(),
                eq(opponent), eq(oppAfterPush)
        )).thenReturn(false);

        // AI path to home
        lenient().when(pathFindingService.findPathAfterVirtualPushWithTile(
                eq(board), eq(1), any(Direction.class), any(Tile.class),
                eq(aiAfterPush), eq(aiHome)
        )).thenReturn(List.of(aiAfterPush, aiHome));

        lenient().when(moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                eq(game), anyList(), eq(aiHome), eq("AI-1"),
                eq(1), any(Direction.class), eq(aiAfterPush)
        )).thenReturn(aiHome);

        lenient().when(moveTargetHelper.isPositionOccupiedAfterPush(
                eq(game), any(Coordinates.class), eq("AI-1"), eq(1), any(Direction.class)
        )).thenReturn(false);

        // when
        AiDecision decision = sut.calculateDefensiveMove(game, board);

        // then
        assertNotNull(decision);
        assertNull(decision.getBonusDecision(), "normal defense should not spend a bonus");
        assertNotNull(decision.getMoveDecision());
    }

    /**
     * UT-AISERVER-40: The best normal defensive push candidate is unsafe because it allows the dangerous opponent to win on the next turn.
     *
     * The AI owns a {@link BonusType#PUSH_FIXED} bonus and a push-fixed candidate
     * exists that prevents the opponent from winning.
     * The calculator must therefore prefer the PUSH_FIXED option
     * and return a defensive decision that consumes the bonus.
     */
    @Test
    @DisplayName("UT-AISERVER-40: calculateDefensiveMove prefers PUSH_FIXED when normal is unsafe and pushFixed is safe")
    void normalUnsafePushFixedSafePrefersPushFixedBonus() {
        // given
        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Tile spare = mock(Tile.class);

        Player ai = mock(Player.class);
        Player opponent = mock(Player.class);

        Coordinates aiPos = new Coordinates(0, 0);
        Coordinates aiAfterPush = new Coordinates(0, 1);
        Coordinates oppPos = new Coordinates(2, 2);
        Coordinates oppAfterPush = new Coordinates(2, 2);
        Coordinates oppHome = new Coordinates(6, 6);
        Coordinates aiHome = new Coordinates(7, 7);

        when(game.getCurrentPlayer()).thenReturn(ai);
        when(game.getPlayers()).thenReturn(List.of(ai, opponent));

        when(ai.getId()).thenReturn("AI-1");
        when(ai.getCurrentPosition()).thenReturn(aiPos);
        lenient().when(ai.getCurrentTarget()).thenReturn(null);
        lenient().when(ai.getHomePosition()).thenReturn(aiHome);
        when(ai.getAvailableBonuses()).thenReturn(List.of(BonusType.PUSH_FIXED));

        when(opponent.getId()).thenReturn("P-2");
        when(opponent.getCurrentTarget()).thenReturn(null);
        when(opponent.getCurrentPosition()).thenReturn(oppPos);
        when(opponent.getHomePosition()).thenReturn(oppHome);

        when(board.getRows()).thenReturn(9);
        when(board.getCols()).thenReturn(9);
        when(board.getSpareTile()).thenReturn(spare);

        when(spare.getShape()).thenReturn(TileShape.L_SHAPE);
        when(spare.getTreasure()).thenReturn(null);
        when(spare.getBonus()).thenReturn(null);
        when(spare.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));
        when(boardSimulationHelper.getValidPushFixedIndices(board)).thenReturn(List.of(99));

        when(board.canShift(eq(1), any(Direction.class))).thenReturn(true);
        when(board.canShift(eq(99), any(Direction.class))).thenReturn(true);

        when(boardSimulationHelper.isReversePush(eq(board), eq(1), any(Direction.class))).thenReturn(false);
        when(boardSimulationHelper.isReversePush(eq(board), eq(99), any(Direction.class))).thenReturn(false);

        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt()))
                .thenAnswer(inv -> new ArrayList<>((Set<Direction>) inv.getArgument(0)));

        when(boardSimulationHelper.calculatePositionAfterPush(eq(aiPos), anyInt(), any(Direction.class), eq(9), eq(9)))
                .thenReturn(aiAfterPush);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(oppPos), anyInt(), any(Direction.class), eq(9), eq(9)))
                .thenReturn(oppAfterPush);

        when(pathFindingService.findPathAfterVirtualPushWithTile(
                eq(board), anyInt(), any(Direction.class), any(Tile.class),
                eq(oppAfterPush), eq(oppHome)
        )).thenReturn(List.of());

        when(opponentThreatDetector.canOpponentWinAfterThisPush(
                eq(board), eq(1), any(Direction.class), anyInt(),
                eq(opponent), eq(oppAfterPush)
        )).thenReturn(true);

        when(opponentThreatDetector.canOpponentWinAfterThisPush(
                eq(board), eq(99), any(Direction.class), anyInt(),
                eq(opponent), eq(oppAfterPush)
        )).thenReturn(false);

        lenient().when(pathFindingService.findPathAfterVirtualPushWithTile(
                eq(board), anyInt(), any(Direction.class), any(Tile.class),
                eq(aiAfterPush), eq(aiHome)
        )).thenReturn(List.of(aiAfterPush, aiHome));

        lenient().when(moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                eq(game), anyList(), eq(aiHome), eq("AI-1"),
                anyInt(), any(Direction.class), eq(aiAfterPush)
        )).thenReturn(aiHome);

        lenient().when(moveTargetHelper.isPositionOccupiedAfterPush(
                eq(game), any(Coordinates.class), eq("AI-1"), anyInt(), any(Direction.class)
        )).thenReturn(false);

        // when
        AiDecision decision = sut.calculateDefensiveMove(game, board);

        // then
        assertNotNull(decision);
        assertNotNull(decision.getBonusDecision(), "should spend PUSH_FIXED to get a safe defense");
        assertEquals(BonusType.PUSH_FIXED, decision.getBonusDecision().getBonusType());
        assertNotNull(decision.getMoveDecision());
    }

    /**
     * UT-AISERVER-41: All evaluated defensive push candidates open a direct winning path for the dangerous opponent.
     *
     * Since no safe defensive option exists (and no bonus rescue applies),
     * the calculator must fall back to its absolute fallback behavior:
     * returning a default push and keeping the AI pawn at its current position.
     */
    @Test
    @DisplayName("UT-AISERVER-41: calculateDefensiveMove returns absolute fallback when every candidate opens direct win")
    void allCandidatesOpenDirectWinReturnsAbsoluteFallback() {
        // given
        Game game = mock(Game.class);
        Board board = mock(Board.class);
        Tile spare = mock(Tile.class);

        Player ai = mock(Player.class);
        Player opponent = mock(Player.class);

        Coordinates aiPos = new Coordinates(0, 0);
        Coordinates aiAfterPush = new Coordinates(0, 1);
        Coordinates oppPos = new Coordinates(2, 2);
        Coordinates oppAfterPush = new Coordinates(2, 2);
        Coordinates oppHome = new Coordinates(6, 6);

        when(game.getCurrentPlayer()).thenReturn(ai);
        when(game.getPlayers()).thenReturn(List.of(ai, opponent));

        when(ai.getId()).thenReturn("AI-1");
        when(ai.getCurrentPosition()).thenReturn(aiPos);
        when(ai.getAvailableBonuses()).thenReturn(List.of());

        when(opponent.getId()).thenReturn("P-2");
        when(opponent.getCurrentTarget()).thenReturn(null);
        when(opponent.getCurrentPosition()).thenReturn(oppPos);
        when(opponent.getHomePosition()).thenReturn(oppHome);

        when(board.getRows()).thenReturn(9);
        when(board.getCols()).thenReturn(9);
        when(board.getSpareTile()).thenReturn(spare);

        when(spare.getShape()).thenReturn(TileShape.L_SHAPE);
        when(spare.getTreasure()).thenReturn(null);
        when(spare.getBonus()).thenReturn(null);
        when(spare.getEntrances()).thenReturn(Set.of(Direction.UP, Direction.RIGHT));

        when(boardSimulationHelper.getValidPushIndices(board)).thenReturn(List.of(1));
        when(board.canShift(eq(1), any(Direction.class))).thenReturn(true);
        when(boardSimulationHelper.isReversePush(eq(board), eq(1), any(Direction.class))).thenReturn(false);

        when(boardSimulationHelper.calculateRotatedEntrances(anySet(), anyInt()))
                .thenAnswer(inv -> new ArrayList<>((Set<Direction>) inv.getArgument(0)));


        when(boardSimulationHelper.calculatePositionAfterPush(eq(aiPos), eq(1), any(Direction.class), eq(9), eq(9)))
                .thenReturn(aiAfterPush);
        when(boardSimulationHelper.calculatePositionAfterPush(eq(oppPos), eq(1), any(Direction.class), eq(9), eq(9)))
                .thenReturn(oppAfterPush);

        // Force direct win -> candidate rejected -> normalBest stays null -> absolute fallback returned
        when(pathFindingService.findPathAfterVirtualPushWithTile(
                eq(board), eq(1), any(Direction.class), any(Tile.class),
                eq(oppAfterPush), eq(oppHome)
        )).thenReturn(List.of(oppAfterPush, oppHome));


        // when
        AiDecision decision = sut.calculateDefensiveMove(game, board);

        // then
        assertNotNull(decision);
        assertNull(decision.getBonusDecision(), "absolute fallback should not spend a bonus");
        assertNotNull(decision.getMoveDecision());
        assertEquals(aiPos, decision.getMoveDecision().getTarget(), "absolute fallback stays in place");
    }
}
