package mci.dibse.crazylabyrinth.gameserver.domain.factory;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for GameFactory
 * Tests game creation and initialization
 * Maps to test cases: UT-GAMEFACTORY-01 through UT-GAMEFACTORY-05
 * Requirements: S1.1.1 (Game Factory)
 */
@DisplayName("GameFactory Tests")
class GameFactoryTest {

    private GameFactory gameFactory;
    private BoardFactory boardFactory;

    @BeforeEach
    void setUp() {
        boardFactory = new BoardFactory();
        gameFactory = new GameFactory(boardFactory);
    }

    @Test
    @DisplayName("UT-GAMEFACTORY-01: Create lobby creates game with empty board")
    void testCreateLobbyCreatesGameWithEmptyBoard() {
        // WHEN: Create lobby
        Game lobby = gameFactory.createLobby();

        // THEN: Lobby created with no board
        assertNotNull(lobby);
        assertNull(lobby.getBoard());
        assertEquals(GameStatus.LOBBY, lobby.getStatus());
    }

    @Test
    @DisplayName("UT-GAMEFACTORY-02: Create initialized game creates board")
    void testCreateInitializedGameCreatesBoard() {
        // GIVEN: Players
        List<Player> players = List.of(
            new Player("1", "Alice", PlayerColor.RED),
            new Player("2", "Bob", PlayerColor.BLUE)
        );

        // WHEN: Create initialized game
        Game game = gameFactory.createInitializedGame(players, 7, 7, 12, 4);

        // THEN: Game has board
        assertNotNull(game.getBoard());
        assertEquals(7, game.getBoard().getRows());
        assertEquals(7, game.getBoard().getCols());
    }

    @Test
    @DisplayName("UT-GAMEFACTORY-03: Create initialized game assigns home positions")
    void testCreateInitializedGameAssignsHomePositions() {
        // GIVEN: Players
        List<Player> players = List.of(
            new Player("1", "Alice", PlayerColor.RED),
            new Player("2", "Bob", PlayerColor.BLUE)
        );

        // WHEN: Create initialized game
        Game game = gameFactory.createInitializedGame(players, 7, 7, 12, 4);

        // THEN: Players have home positions
        assertEquals(2, game.getPlayers().size());
        assertNotNull(game.getPlayers().get(0).getHomePosition());
        assertNotNull(game.getPlayers().get(1).getHomePosition());
    }

    @Test
    @DisplayName("UT-GAMEFACTORY-04: Create initialized game distributes treasures")
    void testCreateInitializedGameDistributesTreasures() {
        // GIVEN: Players
        List<Player> players = List.of(
            new Player("1", "Alice", PlayerColor.RED),
            new Player("2", "Bob", PlayerColor.BLUE)
        );

        // WHEN: Create initialized game with 12 treasures
        Game game = gameFactory.createInitializedGame(players, 7, 7, 12, 4);

        // THEN: Players have treasures (6 each)
        assertEquals(6, game.getPlayers().get(0).getTreasureDeck().size());
        assertEquals(6, game.getPlayers().get(1).getTreasureDeck().size());
    }

    @Test
    @DisplayName("UT-GAMEFACTORY-05: Create initialized game handles variable players")
    void testCreateInitializedGameHandlesVariablePlayers() {
        // GIVEN: 4 players
        List<Player> players = List.of(
            new Player("1", "A", PlayerColor.RED),
            new Player("2", "B", PlayerColor.BLUE),
            new Player("3", "C", PlayerColor.GREEN),
            new Player("4", "D", PlayerColor.YELLOW)
        );

        // WHEN: Create initialized game
        Game game = gameFactory.createInitializedGame(players, 7, 7, 24, 4);

        // THEN: All players initialized (6 treasures each)
        assertEquals(4, game.getPlayers().size());
        game.getPlayers().forEach(p -> {
            assertNotNull(p.getHomePosition());
            assertEquals(6, p.getTreasureDeck().size());
        });
    }
}
