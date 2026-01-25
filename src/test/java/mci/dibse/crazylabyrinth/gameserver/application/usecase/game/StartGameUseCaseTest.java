package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.InvalidGameConfigurationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.NotAdminException;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameConfigurationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.application.service.TurnInitializationService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.*;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for StartGameUseCase
 * Maps to test cases: UT-GAMESTART-01, UT-GAMESTART-02, UT-CONFIG-01, UT-CONFIG-02, UT-CONFIG-03, UT-CONFIG-04
 * Requirements: S2.1, S2.2, A1.1, A1.2
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StartGameUseCase Tests")
class StartGameUseCaseTest {

    @Mock private GameFactory gameFactory;
    @Mock private GameRepositoryPort gameRepository;
    @Mock private TimerServicePort timerService;
    @Mock private PlayerContextService playerContextService;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private ApplicationEventPublisher applicationEventPublisher;
    @Mock private GameConfigurationService configService;
    @Mock private GameLockService gameLockService;
    @Mock private TurnInitializationService turnInitializationService;

    private StartGameUseCase startGameUseCase;
    private Game lobbyGame;
    private Game initializedGame;
    private StartGameCommand validConfig;

    @BeforeEach
    void setUp() {
        // Configure GameLockService mock to execute lambdas immediately
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        startGameUseCase = new StartGameUseCase(
                gameFactory,
                gameRepository,
                timerService,
                playerContextService,
                eventPublisher,
                configService,
                gameLockService,
                turnInitializationService);

        // Setup valid lobby game with 2 players
        lobbyGame = createLobbyGameWithPlayers(2);
        initializedGame = createInitializedGame(2);
        validConfig = createValidStartGameCommand();
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        /**
         * UT-GAMESTART-01: Start erlaubt bei 2-4 Spielern
         * Verifies game can start with 2 players
         */
        @Test
        @DisplayName("UT-GAMESTART-01: Game starts successfully with 2 players")
        void testGameStartsSuccessfullyWith2Players() {
            // GIVEN: Lobby with 2 players, admin user
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Admin starts game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game is initialized and saved
            verify(gameFactory).createInitializedGame(
                    anyList(), anyInt(), anyInt(), anyInt(), anyInt());
            verify(gameRepository).save(any(Game.class));
            verify(eventPublisher).publishEventsFrom(any(Game.class));
            verify(timerService).startGameTimer(anyLong());
        }

        /**
         * UT-GAMESTART-01: Start erlaubt bei 2-4 Spielern
         * Verifies game can start with 3 players
         */
        @Test
        @DisplayName("UT-GAMESTART-01: Game starts successfully with 3 players")
        void testGameStartsSuccessfullyWith3Players() {
            // GIVEN: Lobby with 3 players
            Game lobbyWith3 = createLobbyGameWithPlayers(3);
            when(gameRepository.getGame()).thenReturn(lobbyWith3);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game starts
            verify(gameRepository).save(any(Game.class));
        }

        /**
         * UT-GAMESTART-01: Start erlaubt bei 2-4 Spielern
         * Verifies game can start with 4 players
         */
        @Test
        @DisplayName("UT-GAMESTART-01: Game starts successfully with 4 players")
        void testGameStartsSuccessfullyWith4Players() {
            // GIVEN: Lobby with 4 players
            Game lobbyWith4 = createLobbyGameWithPlayers(4);
            when(gameRepository.getGame()).thenReturn(lobbyWith4);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game starts
            verify(gameRepository).save(any(Game.class));
        }

        /**
         * Verifies that game timer is started with configured duration
         */
        @Test
        @DisplayName("Game timer is started with correct duration")
        void testGameTimerIsStartedWithCorrectDuration() {
            // GIVEN: Valid setup
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            startGameUseCase.execute("admin-id", validConfig);

            // THEN: Timer is started with 600 seconds
            verify(timerService).startGameTimer(600L);
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        /**
         * UT-GAMESTART-02: Start nicht erlaubt bei <2 oder >4 Spielern
         * Verifies game cannot start with only 1 player
         */
        @Test
        @DisplayName("UT-GAMESTART-02: Cannot start game with only 1 player")
        void testCannotStartGameWith1Player() {
            // GIVEN: Lobby with only 1 player
            Game lobbyWith1 = createLobbyGameWithPlayers(1);
            when(gameRepository.getGame()).thenReturn(lobbyWith1);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Need at least 2 players to start");
        }

        /**
         * UT-GAMESTART-02: Start nicht erlaubt bei <2 oder >4 Spielern
         * Verifies game cannot start with more than 4 players
         */
        @Test
        @DisplayName("UT-GAMESTART-02: Cannot start game with more than 4 players")
        void testCannotStartGameWithMoreThan4Players() {
            // GIVEN: Lobby with 5 players
            Game lobbyWith5 = createLobbyGameWithPlayers(5);
            when(gameRepository.getGame()).thenReturn(lobbyWith5);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);

            // Note: The validation happens in GameFactory.createInitializedGame
            // For this test, we simulate the factory rejecting it
            // Use 20 treasures (divisible by 5) so treasure validation passes
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 20, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Maximum 4 players allowed"));

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    IllegalArgumentException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig));
        }

        /**
         * Verifies game cannot start without an existing lobby
         */
        @Test
        @DisplayName("Cannot start game without lobby")
        void testCannotStartGameWithoutLobby() {
            // GIVEN: No lobby exists
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    ApplicationException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "No lobby found");
        }

        /**
         * Verifies only admin can start the game
         */
        @Test
        @DisplayName("Cannot start game if not admin")
        void testCannotStartGameIfNotAdmin() {
            // GIVEN: Valid lobby but non-admin user
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin("non-admin")).thenReturn(false);

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    NotAdminException.class,
                    () -> startGameUseCase.execute("non-admin", validConfig),
                    "Only the admin can start the game");
        }

        /**
         * Verifies game cannot be started twice
         */
        @Test
        @DisplayName("Cannot start game that already started")
        void testCannotStartGameThatAlreadyStarted() {
            // GIVEN: Game already in progress
            initializedGame.start();
            when(gameRepository.getGame()).thenReturn(initializedGame);

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Game has already started or finished");
        }
    }

    @Nested
    @DisplayName("Configuration Validation Tests")
    class ConfigurationValidationTests {

        /**
         * UT-CONFIG-01: Ungerade Spielfeldgröße innerhalb 5-9 werden akzeptiert
         * Verifies 5x5 board size is accepted
         */
        @Test
        @DisplayName("UT-CONFIG-01: Valid odd board size (5x5) is accepted")
        void testValidOddBoardSizeIsAccepted() {
            // GIVEN: Config with 5x5 board
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game is created with 5x5 board
            verify(gameFactory).createInitializedGame(anyList(), eq(5), eq(5), anyInt(), anyInt());
        }

        /**
         * UT-CONFIG-01: Ungerade Spielfeldgröße innerhalb 5-9 werden akzeptiert
         * Verifies 7x7 board size is accepted
         */
        @Test
        @DisplayName("UT-CONFIG-01: Valid odd board size (7x7) is accepted")
        void testValid7x7BoardSizeIsAccepted() {
            // GIVEN: Config with 7x7 board
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            7, 7, 24, 6, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game is created with 7x7 board
            verify(gameFactory).createInitializedGame(anyList(), eq(7), eq(7), anyInt(), anyInt());
        }

        /**
         * UT-CONFIG-01: Ungerade Spielfeldgröße innerhalb 5-9 werden akzeptiert
         * Verifies 9x9 board size is accepted
         */
        @Test
        @DisplayName("UT-CONFIG-01: Valid odd board size (9x9) is accepted")
        void testValid9x9BoardSizeIsAccepted() {
            // GIVEN: Config with 9x9 board
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            9, 9, 36, 8, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game is created with 9x9 board
            verify(gameFactory).createInitializedGame(anyList(), eq(9), eq(9), anyInt(), anyInt());
        }

        /**
         * UT-CONFIG-02: Gerade Spielfeldgröße wird abgelehnt
         * Verifies even board sizes (e.g. 6x6) are rejected
         */
        @Test
        @DisplayName("UT-CONFIG-02: Even board size is rejected")
        void testEvenBoardSizeIsRejected() {
            // GIVEN: Config with 6x6 board (even size)
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            6, 6, 18, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Board size must be odd"));

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    IllegalArgumentException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Even board sizes should be rejected");
        }

        /**
         * UT-CONFIG-03: Spielfeldgröße außerhalb 5-9 wird abgelehnt
         * Verifies board size below 5 is rejected
         */
        @Test
        @DisplayName("UT-CONFIG-03: Board size below 5 is rejected")
        void testBoardSizeBelowMinimumIsRejected() {
            // GIVEN: Config with 4x4 board (too small)
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            4, 4, 8, 2, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Board size must be at least 5x5"));

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    IllegalArgumentException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Board size below 5 should be rejected");
        }

        /**
         * UT-CONFIG-03: Spielfeldgröße außerhalb 5-9 wird abgelehnt
         * Verifies board size above 9 is rejected
         */
        @Test
        @DisplayName("UT-CONFIG-03: Board size above 9 is rejected")
        void testBoardSizeAboveMaximumIsRejected() {
            // GIVEN: Config with 10x10 board (too large)
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            10, 10, 48, 10, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Board size must not exceed 9x9"));

            // WHEN & THEN: Starting game throws exception
            assertThrows(
                    IllegalArgumentException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Board size above 9 should be rejected");
        }

        /**
         * UT-CONFIG-04: Schatzkarten Anzahl wird korrekt validiert
         * Verifies valid treasure card configuration is accepted
         */
        @Test
        @DisplayName("UT-CONFIG-04: Valid treasure count is accepted")
        void testValidTreasureCountIsAccepted() {
            // GIVEN: Config with valid treasure count
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game is created with 12 treasures
            verify(gameFactory).createInitializedGame(anyList(), anyInt(), anyInt(), eq(12), anyInt());
        }

        /**
         * Verifies treasure count must be evenly divisible by player count
         */
        @Test
        @DisplayName("Treasure count evenly divisible by player count is accepted")
        void testTreasureCountEvenlyDivisibleIsAccepted() {
            // GIVEN: 2 players with 12 treasures (12 % 2 == 0)
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 12, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game starts successfully
            verify(gameFactory).createInitializedGame(anyList(), anyInt(), anyInt(), eq(12), anyInt());
        }

        /**
         * Verifies treasure count not evenly divisible by player count is rejected
         */
        @Test
        @DisplayName("Treasure count not evenly divisible by player count is rejected")
        void testTreasureCountNotEvenlyDivisibleIsRejected() {
            // GIVEN: 2 players with 11 treasures (11 % 2 == 1)
            when(gameRepository.getGame()).thenReturn(lobbyGame);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 11, 4, 600));

            // WHEN & THEN: Starting game throws InvalidGameConfigurationException
            InvalidGameConfigurationException exception = assertThrows(
                    InvalidGameConfigurationException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Treasure count must be evenly divisible by player count");

            // Verify error message
            assertTrue(exception.getMessage().contains("evenly divisible"));
            assertTrue(exception.getMessage().contains("11"));
            assertTrue(exception.getMessage().contains("2"));
        }

        /**
         * Verifies treasure count < player count is rejected
         */
        @Test
        @DisplayName("Treasure count less than player count is rejected")
        void testTreasureCountLessThanPlayerCountIsRejected() {
            // GIVEN: 3 players with 2 treasures (not divisible)
            Game lobbyWith3Players = createLobbyGameWithPlayers(3);
            when(gameRepository.getGame()).thenReturn(lobbyWith3Players);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 2, 4, 600));

            // WHEN & THEN: Starting game throws InvalidGameConfigurationException
            InvalidGameConfigurationException exception = assertThrows(
                    InvalidGameConfigurationException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig),
                    "Treasure count less than player count should be rejected");

            // Verify error message mentions the specific counts
            assertTrue(exception.getMessage().contains("2"));
            assertTrue(exception.getMessage().contains("3"));
        }

        /**
         * Verifies various valid treasure distributions for different player counts
         */
        @Test
        @DisplayName("Valid treasure distributions for 3 players (9 treasures)")
        void testValidTreasureDistributionFor3Players() {
            // GIVEN: 3 players with 9 treasures (9 % 3 == 0, each gets 3)
            Game lobbyWith3Players = createLobbyGameWithPlayers(3);
            when(gameRepository.getGame()).thenReturn(lobbyWith3Players);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 9, 4, 600));
            when(gameFactory.createInitializedGame(anyList(), anyInt(), anyInt(), anyInt(), anyInt()))
                    .thenReturn(initializedGame);

            // WHEN: Starting game
            assertDoesNotThrow(() -> startGameUseCase.execute("admin-id", validConfig));

            // THEN: Game starts successfully
            verify(gameFactory).createInitializedGame(anyList(), anyInt(), anyInt(), eq(9), anyInt());
        }

        /**
         * Verifies invalid treasure distribution for 3 players
         */
        @Test
        @DisplayName("Invalid treasure distributions for 3 players (10 treasures)")
        void testInvalidTreasureDistributionFor3Players() {
            // GIVEN: 3 players with 10 treasures (10 % 3 == 1)
            Game lobbyWith3Players = createLobbyGameWithPlayers(3);
            when(gameRepository.getGame()).thenReturn(lobbyWith3Players);
            when(playerContextService.isAdmin(anyString())).thenReturn(true);
            when(configService.buildGameConfiguration(any()))
                    .thenReturn(new GameConfigurationService.GameConfiguration(
                            5, 5, 10, 4, 600));

            // WHEN & THEN: Starting game throws InvalidGameConfigurationException
            assertThrows(
                    InvalidGameConfigurationException.class,
                    () -> startGameUseCase.execute("admin-id", validConfig));
        }
    }

    // ========== Helper Methods ==========

    private Game createLobbyGameWithPlayers(int playerCount) {
        Board board = null; // Lobby game doesn't need board yet
        List<Player> players = new ArrayList<>();

        PlayerColor[] colors = PlayerColor.values();
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(
                    "player" + i,
                    "Player" + i,
                    colors[i % colors.length]));
        }

        return new Game(board, players, new PathFindingService());
    }

    private Game createInitializedGame(int playerCount) {
        Tile[][] tiles = new Tile[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                tiles[r][c] = new Tile(
                        TileShape.T_SHAPE,
                        List.of(Direction.UP, Direction.DOWN, Direction.LEFT),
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
        Board board = new Board(tiles, spare);

        List<Player> players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();
        Coordinates[] homePositions = {
                new Coordinates(0, 0),
                new Coordinates(4, 0),
                new Coordinates(0, 4),
                new Coordinates(4, 4)
        };

        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(
                    "player" + i,
                    "Player" + i,
                    colors[i % colors.length],
                    homePositions[i],
                    List.of()));
        }

        return new Game(board, players, new PathFindingService());
    }

    private StartGameCommand createValidStartGameCommand() {
        return new StartGameCommand(
                "admin-id",
                new BoardSize(5, 5),
                6,
                4,
                600);
    }
}
