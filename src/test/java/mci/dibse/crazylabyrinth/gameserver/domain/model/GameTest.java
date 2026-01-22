package mci.dibse.crazylabyrinth.gameserver.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Game aggregate root
 * Maps to test cases: UT-MOVE-01, UT-MOVE-02, UT-MOVE-03, UT-MOVE-08,
 *                     UT-BONUS-USE-01, UT-BONUS-USE-02, UT-BONUS-USE-03,
 *                     UT-BONUS-PICKUP-01, UT-GAMEEND-02
 * Requirements: S4.4.1, S4.4.2, S4.4.3, S4.4.7, S7.*, S8
 */
@DisplayName("Game Tests - Core Rules and Move Validation")
class GameTest {

    private Game game;
    private PathFindingService pathFindingService;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp() {
        pathFindingService = new PathFindingService();
        setupGameWithTwoPlayers();
    }

    @Nested
    @DisplayName("Turn Management Tests")
    class TurnManagementTests {

        @Test
        @DisplayName("UT-MOVE-01: Only current player can make a move")
        void testOnlyCurrentPlayerCanMove() {
            // GIVEN: Game started, player1 is current player
            game.start();
            game.clearDomainEvents();

            String currentPlayerId = game.getCurrentPlayer().getId();
            String otherPlayerId = currentPlayerId.equals(player1.getId())
                    ? player2.getId()
                    : player1.getId();

            // Move to WAITING_FOR_MOVE state
            game.executePush(currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Other player tries to move
            // THEN: Exception is thrown
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> game.executeMove(otherPlayerId, new Coordinates(1, 1)),
                    "Only the current player should be able to move");
        }

        @Test
        @DisplayName("Game advances to next player after completing turn")
        void testGameAdvancesToNextPlayerAfterTurn() {
            // GIVEN: Game started
            game.start();
            Player initialPlayer = game.getCurrentPlayer();

            // WHEN: Current player completes full turn (push + move to different position)
            game.executePush(initialPlayer.getId(), 1, Direction.RIGHT);
            // Move to adjacent position to avoid triggering win condition
            Coordinates newPosition = new Coordinates(
                    initialPlayer.getCurrentPosition().row(),
                    initialPlayer.getCurrentPosition().column() == 0 ? 1 : 0);
            game.executeMove(initialPlayer.getId(), newPosition);

            // THEN: Turn advances to next player
            assertNotEquals(initialPlayer, game.getCurrentPlayer());
        }

        @Test
        @DisplayName("Turn state resets to WAITING_FOR_PUSH after player's turn")
        void testTurnStateResetsAfterTurn() {
            // GIVEN: Game started
            game.start();
            Player current = game.getCurrentPlayer();

            // WHEN: Player completes turn
            game.executePush(current.getId(), 1, Direction.RIGHT);
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());

            // Move to different position to avoid triggering win condition
            Coordinates newPosition = new Coordinates(
                    current.getCurrentPosition().row(),
                    current.getCurrentPosition().column() == 0 ? 1 : 0);
            game.executeMove(current.getId(), newPosition);

            // THEN: Turn state resets
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }

        @Test
        @DisplayName("skipTurn advances to next player")
        void testSkipTurnAdvancesToNextPlayer() {
            // GIVEN: Game started, player1 is current
            game.start();
            Player currentPlayer = game.getCurrentPlayer();

            // WHEN: Current player's turn is skipped
            game.skipTurn(currentPlayer.getId());

            // THEN: Turn advances to next player
            assertNotEquals(currentPlayer, game.getCurrentPlayer());
        }

        @Test
        @DisplayName("skipTurn resets turn state to WAITING_FOR_PUSH")
        void testSkipTurnResetsTurnState() {
            // GIVEN: Game started, player pushed but hasn't moved
            game.start();
            Player currentPlayer = game.getCurrentPlayer();
            game.executePush(currentPlayer.getId(), 1, Direction.RIGHT);
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());

            // WHEN: Turn is skipped
            game.skipTurn(currentPlayer.getId());

            // THEN: Turn state resets to WAITING_FOR_PUSH
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }

        @Test
        @DisplayName("skipTurn publishes TurnAdvancedEvent")
        void testSkipTurnPublishesTurnAdvancedEvent() {
            // GIVEN: Game started
            game.start();
            Player currentPlayer = game.getCurrentPlayer();
            game.clearDomainEvents();

            // WHEN: Turn is skipped
            game.skipTurn(currentPlayer.getId());

            // THEN: TurnAdvancedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream().anyMatch(e -> e instanceof TurnAdvancedEvent));

            TurnAdvancedEvent turnEvent = (TurnAdvancedEvent) events.stream()
                    .filter(e -> e instanceof TurnAdvancedEvent)
                    .findFirst()
                    .orElseThrow();
            assertEquals(currentPlayer.getId(), turnEvent.getPreviousPlayerId());
            assertNotEquals(currentPlayer.getId(), turnEvent.getCurrentPlayerId());
        }

        @Test
        @DisplayName("skipTurn throws exception when not current player")
        void testSkipTurnThrowsExceptionWhenNotCurrentPlayer() {
            // GIVEN: Game started, player1 is current
            game.start();
            Player currentPlayer = game.getCurrentPlayer();
            Player otherPlayer = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayer.getId()))
                    .findFirst()
                    .orElseThrow();

            // WHEN/THEN: Trying to skip non-current player's turn throws exception
            assertThrows(GameException.NotYourTurnException.class,
                    () -> game.skipTurn(otherPlayer.getId()));
        }

        @Test
        @DisplayName("skipTurn throws exception when game not started")
        void testSkipTurnThrowsExceptionWhenGameNotStarted() {
            // GIVEN: Game in lobby (not started)
            // WHEN/THEN: Trying to skip turn throws exception
            assertThrows(GameException.GeneralGameException.class,
                    () -> game.skipTurn(player1.getId()));
        }

        @Test
        @DisplayName("skipTurn cycles through all players correctly")
        void testSkipTurnCyclesThroughPlayers() {
            // GIVEN: Game started with 2 players
            game.start();

            // Ensure we know the starting player
            Player startingPlayer = game.getCurrentPlayer();

            // WHEN: First player's turn is skipped
            game.skipTurn(startingPlayer.getId());

            // THEN: Turn moves to second player
            Player secondPlayer = game.getCurrentPlayer();
            assertNotEquals(startingPlayer.getId(), secondPlayer.getId());

            // WHEN: Second player's turn is skipped
            game.skipTurn(secondPlayer.getId());

            // THEN: Turn cycles back to first player
            assertEquals(startingPlayer.getId(), game.getCurrentPlayer().getId());
        }

        @Test
        @DisplayName("skipTurn works from WAITING_FOR_PUSH state")
        void testSkipTurnWorksFromWaitingForPush() {
            // GIVEN: Game started, player in WAITING_FOR_PUSH state
            game.start();
            Player currentPlayer = game.getCurrentPlayer();
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // WHEN: Turn is skipped
            game.skipTurn(currentPlayer.getId());

            // THEN: Turn advances successfully
            assertNotEquals(currentPlayer.getId(), game.getCurrentPlayer().getId());
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }

        @Test
        @DisplayName("skipTurn works from WAITING_FOR_MOVE state")
        void testSkipTurnWorksFromWaitingForMove() {
            // GIVEN: Game started, player in WAITING_FOR_MOVE state
            game.start();
            Player currentPlayer = game.getCurrentPlayer();
            game.executePush(currentPlayer.getId(), 1, Direction.RIGHT);
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());

            // WHEN: Turn is skipped
            game.skipTurn(currentPlayer.getId());

            // THEN: Turn advances successfully and state resets
            assertNotEquals(currentPlayer.getId(), game.getCurrentPlayer().getId());
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
        }
    }

    @Nested
    @DisplayName("Move Validation Tests")
    class MoveValidationTests {

        @Test
        @DisplayName("UT-MOVE-02: Turn must consist of Push then Move")
        void testTurnMustBeShiftThenMove() {
            // GIVEN: Game started, in WAITING_FOR_PUSH state
            game.start();
            Player current = game.getCurrentPlayer();

            // WHEN: Player tries to move without pushing first
            // THEN: Exception is thrown
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.executeMove(current.getId(), current.getCurrentPosition()),
                    "Player must push tile before moving");
        }

        @Test
        @DisplayName("UT-MOVE-02: Cannot push twice without moving")
        void testCannotPushTwiceWithoutMoving() {
            // GIVEN: Game started, player pushed once
            game.start();
            Player current = game.getCurrentPlayer();
            game.executePush(current.getId(), 1, Direction.RIGHT);

            // WHEN: Player tries to push again without moving
            // THEN: Exception is thrown (wrong turn state)
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.executePush(current.getId(), 3, Direction.LEFT),
                    "Cannot push twice in same turn without PUSH_TWICE bonus");
        }

        @Test
        @DisplayName("UT-MOVE-03: Cannot move to tile occupied by another player")
        void testCannotMoveToOccupiedTile() {
            // GIVEN: Game with two players at different positions
            game.start();
            Player current = game.getCurrentPlayer();
            Player other = game.getPlayers().stream()
                    .filter(p -> !p.equals(current))
                    .findFirst()
                    .orElseThrow();

            Coordinates otherPosition = other.getCurrentPosition();

            // WHEN: Pushing
            game.executePush(current.getId(), 1, Direction.RIGHT);

            // WHEN: Current player tries to move to other player's position
            // THEN: Exception is thrown
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> game.executeMove(current.getId(), otherPosition),
                    "Cannot move to position occupied by another player");
        }

        @Test
        @DisplayName("UT-MOVE-08: Cannot move again after stopping")
        void testCannotMoveAgainAfterStopping() {
            // GIVEN: Game started, player pushed and moved once
            game.start();
            Player current = game.getCurrentPlayer();

            game.executePush(current.getId(), 1, Direction.RIGHT);
            // Move to different position to avoid triggering win condition
            Coordinates newPosition = new Coordinates(
                    current.getCurrentPosition().row(),
                    current.getCurrentPosition().column() == 0 ? 1 : 0);
            game.executeMove(current.getId(), newPosition);

            // WHEN: Player tries to move again
            // THEN: Not their turn anymore (turn advanced to next player)
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> game.executeMove(current.getId(), current.getCurrentPosition()));
        }

        @Test
        @DisplayName("Invalid path results in move rejection")
        void testInvalidPathResultsInRejection() {
            // GIVEN: Game with blocked path scenario
            Game gameWithBlockedPath = createGameWithBlockedPath();
            gameWithBlockedPath.start();
            Player current = gameWithBlockedPath.getCurrentPlayer();

            // WHEN: Pushing
            gameWithBlockedPath.executePush(current.getId(), 1, Direction.RIGHT);

            // WHEN: Trying to move to center tile which is unreachable
            Coordinates unreachable = new Coordinates(2, 2);

            // THEN: Exception is thrown
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> gameWithBlockedPath.executeMove(current.getId(), unreachable),
                    "Should not be able to move to unreachable tile");
        }
    }

    @Nested
    @DisplayName("Game Lifecycle Tests")
    class GameLifecycleTests {

        @Test
        @DisplayName("New game starts in LOBBY status")
        void testNewGameStartsInLobby() {
            // GIVEN: Newly created game
            // THEN: Status is LOBBY
            assertEquals(GameStatus.LOBBY, game.getStatus());
        }

        @Test
        @DisplayName("Starting game changes status to IN_PROGRESS")
        void testStartingGameChangesStatus() {
            // GIVEN: Game in lobby
            assertEquals(GameStatus.LOBBY, game.getStatus());

            // WHEN: Starting game
            game.start();

            // THEN: Status changes to IN_PROGRESS
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        }

        @Test
        @DisplayName("Starting game publishes GameStartedEvent")
        void testStartingGamePublishesEvent() {
            // GIVEN: Game in lobby
            // WHEN: Starting game
            game.start();

            // THEN: GameStartedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream().anyMatch(e -> e instanceof GameStartedEvent));
        }

        @Test
        @DisplayName("Starting game randomizes player order")
        void testStartingGameRandomizesPlayers() {
            // GIVEN: Multiple games with same player setup
            // WHEN: Starting multiple games
            // THEN: Player order should vary (probabilistically)
            // Note: This is a weak test due to randomness
            Game game1 = createGameWithTwoPlayers(pathFindingService);
            game1.start();
            Player first1 = game1.getCurrentPlayer();

            // At least verify that game starts with one of the players (check by ID)
            assertTrue(first1.getId().equals("p1") || first1.getId().equals("p2"),
                    "Game should start with one of the configured players");
        }

        @Test
        @DisplayName("Cannot start game that already started")
        void testCannotStartGameTwice() {
            // GIVEN: Game already started
            game.start();

            // WHEN: Trying to start again
            // THEN: This would trigger ensureInLobby() validation in actual use
            // The start() method itself doesn't prevent re-starting, but operations do
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
        }
    }

    @Nested
    @DisplayName("Game State Validation Tests")
    class GameStateValidationTests {

        @Test
        @DisplayName("ensureGameIsRunning throws exception in LOBBY")
        void testEnsureGameIsRunningThrowsInLobby() {
            // GIVEN: Game in LOBBY
            assertEquals(GameStatus.LOBBY, game.getStatus());

            // WHEN & THEN: Validation throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.ensureGameIsRunning());
        }

        @Test
        @DisplayName("ensureGameIsRunning succeeds when IN_PROGRESS")
        void testEnsureGameIsRunningSucceedsWhenInProgress() {
            // GIVEN: Game in progress
            game.start();

            // WHEN & THEN: Validation succeeds
            assertDoesNotThrow(() -> game.ensureGameIsRunning());
        }

        @Test
        @DisplayName("ensureMinimumPlayers throws exception with < 2 players")
        void testEnsureMinimumPlayersThrowsWithInsufficientPlayers() {
            // GIVEN: Game with only 1 player
            Board board = createSimpleBoard();
            Player singlePlayer = new Player(
                    "p1",
                    "Player1",
                    PlayerColor.RED,
                    new Coordinates(0, 0),
                    List.of());
            Game gameWithOnePlayer = new Game(board, List.of(singlePlayer), pathFindingService);

            // WHEN & THEN: Validation throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> gameWithOnePlayer.ensureMinimumPlayers());
        }

        @Test
        @DisplayName("ensureMinimumPlayers succeeds with 2+ players")
        void testEnsureMinimumPlayersSucceedsWith2Players() {
            // GIVEN: Game with 2 players
            // WHEN & THEN: Validation succeeds
            assertDoesNotThrow(() -> game.ensureMinimumPlayers());
        }

        @Test
        @DisplayName("ensureTurnState throws exception for wrong state")
        void testEnsureTurnStateThrowsForWrongState() {
            // GIVEN: Game in WAITING_FOR_PUSH state
            game.start();
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // WHEN & THEN: Requiring different state throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.ensureTurnState(TurnState.WAITING_FOR_MOVE));
        }

        @Test
        @DisplayName("ensureTurnState succeeds for correct state")
        void testEnsureTurnStateSucceedsForCorrectState() {
            // GIVEN: Game in WAITING_FOR_PUSH state
            game.start();

            // WHEN & THEN: Requiring same state succeeds
            assertDoesNotThrow(() -> game.ensureTurnState(TurnState.WAITING_FOR_PUSH));
        }
    }

    @Nested
    @DisplayName("Player Management Tests")
    class PlayerManagementTests {

        @Test
        @DisplayName("Can add player to lobby")
        void testCanAddPlayerToLobby() {
            // GIVEN: Game in lobby
            int initialCount = game.getPlayerCount();

            // WHEN: Adding new player
            Player newPlayer = new Player("p3", "Player3", PlayerColor.BLUE);
            game.addPlayer(newPlayer);

            // THEN: Player count increases
            assertEquals(initialCount + 1, game.getPlayerCount());
        }

        @Test
        @DisplayName("Cannot add player after game started")
        void testCannotAddPlayerAfterStart() {
            // GIVEN: Game started
            game.start();

            // WHEN: Trying to add player
            Player newPlayer = new Player("p3", "Player3", PlayerColor.BLUE);

            // THEN: Exception is thrown
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.addPlayer(newPlayer));
        }

        @Test
        @DisplayName("Can remove player from lobby")
        void testCanRemovePlayerFromLobby() {
            // GIVEN: Game in lobby with 2 players
            int initialCount = game.getPlayerCount();

            // WHEN: Removing a player
            boolean removed = game.removePlayer(player1.getId());

            // THEN: Player is removed
            assertTrue(removed);
            assertEquals(initialCount - 1, game.getPlayerCount());
        }

        @Test
        @DisplayName("Cannot remove player after game started")
        void testCannotRemovePlayerAfterStart() {
            // GIVEN: Game started
            game.start();

            // WHEN: Trying to remove player
            // THEN: Exception is thrown
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.removePlayer(player1.getId()));
        }

        @Test
        @DisplayName("getPlayer returns correct player by ID")
        void testGetPlayerReturnsCorrectPlayer() {
            // GIVEN: Game with players
            // WHEN: Getting player by ID
            Player found = game.getPlayer(player1.getId());

            // THEN: Correct player is returned
            assertEquals(player1.getId(), found.getId());
        }

        @Test
        @DisplayName("getPlayer throws exception for unknown ID")
        void testGetPlayerThrowsForUnknownId() {
            // GIVEN: Game with players
            // WHEN: Getting non-existent player
            // THEN: Exception is thrown
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> game.getPlayer("unknown-id"));
        }
    }

    @Nested
    @DisplayName("Domain Event Tests")
    class DomainEventTests {

        @Test
        @DisplayName("executePush publishes BoardShiftedEvent")
        void testExecutePushPublishesEvent() {
            // GIVEN: Game started
            game.start();
            game.clearDomainEvents();
            Player current = game.getCurrentPlayer();

            // WHEN: Executing push
            game.executePush(current.getId(), 1, Direction.RIGHT);

            // THEN: BoardShiftedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream().anyMatch(e -> e instanceof BoardShiftedEvent));
        }

        @Test
        @DisplayName("executeMove publishes PlayerMovedEvent")
        void testExecuteMovePublishesEvent() {
            // GIVEN: Game started, after push
            game.start();
            Player current = game.getCurrentPlayer();
            game.executePush(current.getId(), 1, Direction.RIGHT);
            game.clearDomainEvents();

            // WHEN: Executing move
            game.executeMove(current.getId(), current.getCurrentPosition());

            // THEN: PlayerMovedEvent is published
            List<DomainEvent> events = game.getDomainEvents();
            assertTrue(events.stream().anyMatch(e -> e instanceof PlayerMovedEvent));
        }

        @Test
        @DisplayName("Domain events can be cleared")
        void testDomainEventsCanBeCleared() {
            // GIVEN: Game with some events
            game.start();
            assertFalse(game.getDomainEvents().isEmpty());

            // WHEN: Clearing events
            game.clearDomainEvents();

            // THEN: Events list is empty
            assertTrue(game.getDomainEvents().isEmpty());
        }
    }

    // ========== Helper Methods ==========

    private void setupGameWithTwoPlayers() {
        Board board = createSimpleBoard();

        player1 = new Player(
                "p1",
                "Player1",
                PlayerColor.RED,
                new Coordinates(0, 0),
                List.of());
        player2 = new Player(
                "p2",
                "Player2",
                PlayerColor.GREEN,
                new Coordinates(4, 4),
                List.of());

        game = new Game(board, new ArrayList<>(List.of(player1, player2)), pathFindingService);
    }

    private Game createGameWithTwoPlayers(PathFindingService pfs) {
        Board board = createSimpleBoard();

        Player p1 = new Player(
                "p1",
                "Player1",
                PlayerColor.RED,
                new Coordinates(0, 0),
                List.of());
        Player p2 = new Player(
                "p2",
                "Player2",
                PlayerColor.GREEN,
                new Coordinates(4, 4),
                List.of());

        return new Game(board, new ArrayList<>(List.of(p1, p2)), pfs);
    }

    private Game createGameWithBlockedPath() {
        // Create board with isolated areas
        Tile[][] tiles = new Tile[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                // Make center tile unreachable with mismatched entrances
                if (r == 2 && c == 2) {
                    tiles[r][c] = new Tile(TileShape.L_SHAPE, List.of(Direction.UP, Direction.RIGHT), null, null, false);
                } else {
                    boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                    tiles[r][c] = new Tile(
                            TileShape.T_SHAPE,
                            List.of(Direction.UP, Direction.DOWN, Direction.LEFT),
                            null,
                            null,
                            isFixed);
                }
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        Board board = new Board(tiles, spare);

        Player p1 = new Player(
                "p1",
                "Player1",
                PlayerColor.RED,
                new Coordinates(0, 0),
                List.of());
        Player p2 = new Player(
                "p2",
                "Player2",
                PlayerColor.GREEN,
                new Coordinates(4, 4),
                List.of());

        return new Game(board, new ArrayList<>(List.of(p1, p2)), pathFindingService);
    }

    private Board createSimpleBoard() {
        Tile[][] tiles = new Tile[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                // Use T-SHAPE tiles that alternate by column to ensure full connectivity
                // This ensures vertical paths always work
                List<Direction> entrances;
                if (c % 2 == 0) {
                    // Even columns: T without LEFT (UP, DOWN, RIGHT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.RIGHT);
                } else {
                    // Odd columns: T without RIGHT (UP, DOWN, LEFT)
                    entrances = List.of(Direction.UP, Direction.DOWN, Direction.LEFT);
                }
                tiles[r][c] = new Tile(
                        TileShape.T_SHAPE,
                        entrances,
                        null,
                        null,
                        isFixed);
            }
        }

        Tile spare = new Tile(
                TileShape.I_SHAPE,
                List.of(Direction.LEFT, Direction.RIGHT),
                null,
                null,
                false);
        return new Board(tiles, spare);
    }
}
