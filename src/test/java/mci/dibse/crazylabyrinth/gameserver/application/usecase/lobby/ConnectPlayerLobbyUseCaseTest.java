package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.GameAlreadyStartedException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.LobbyFullException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.UsernameTakenException;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.PlayerStateAssembler;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Unit tests for ConnectPlayerLobbyUseCase
 * Tests player connection to lobby
 * Maps to test cases: UT-CONNECT-01 through UT-CONNECT-10
 * Requirements: S6.1.1 (Lobby Connection)
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ConnectPlayerLobbyUseCase Tests")
class ConnectPlayerLobbyUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private GameFactory gameFactory;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationLifecycleService lifecycleService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private PlayerStateAssembler playerStateAssembler;

    @Mock
    private GameLockService gameLockService;

    private ConnectPlayerLobbyUseCase connectPlayerLobbyUseCase;

    private Game lobbyGame;

    @BeforeEach
    void setUp() {
        // Mock both Runnable and Supplier versions of executeWithLock
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        doAnswer(invocation -> {
            java.util.function.Supplier<?> action = invocation.getArgument(0);
            return action.get();
        }).when(gameLockService).executeWithLock(any(java.util.function.Supplier.class));

        connectPlayerLobbyUseCase = new ConnectPlayerLobbyUseCase(
                gameRepository,
                gameFactory,
                playerContextService,
                lifecycleService,
                applicationEventPublisher,
                playerStateAssembler,
                4, // maxPlayers
                gameLockService
        );

        lobbyGame = TestDataBuilder.createLobbyGame(0);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-CONNECT-01: First player creates lobby and becomes admin")
        void testFirstPlayerCreatesLobbyAndBecomesAdmin() {
            // GIVEN: No existing game
            when(gameRepository.getGame()).thenReturn(null);
            when(gameFactory.createLobby()).thenReturn(lobbyGame);
            when(playerContextService.generateToken(any())).thenReturn("token-123");
            ConnectCommand cmd = new ConnectCommand("Alice", null);

            // WHEN: First player connects
            String playerId = connectPlayerLobbyUseCase.execute("player-1", cmd);

            // THEN: Lobby created, player registered as admin
            verify(lifecycleService).prepareForNewLobby();
            verify(gameFactory).createLobby();
            verify(playerContextService).registerPlayer("player-1", true);
            assertNotNull(playerId);
        }

        @Test
        @DisplayName("UT-CONNECT-02: Second player joins existing lobby")
        void testSecondPlayerJoinsExistingLobby() {
            // GIVEN: Lobby with 1 player
            lobbyGame = TestDataBuilder.createLobbyGame(1);
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.generateToken(any())).thenReturn("token-123");
            ConnectCommand cmd = new ConnectCommand("Bob", null);

            // WHEN: Second player connects
            String playerId = connectPlayerLobbyUseCase.execute("player-2", cmd);

            // THEN: Player added to existing lobby, not admin
            verify(playerContextService).registerPlayer("player-2", false);
            verify(gameFactory, never()).createLobby();
            assertNotNull(playerId);
        }

        @Test
        @DisplayName("UT-CONNECT-03: Token generated for player")
        void testTokenGeneratedForPlayer() {
            // GIVEN: Existing lobby
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.generateToken(any())).thenReturn("token-123");
            ConnectCommand cmd = new ConnectCommand("Charlie", null);

            // WHEN: Player connects
            connectPlayerLobbyUseCase.execute("player-3", cmd);

            // THEN: Token generated
            verify(playerContextService).generateToken("player-3");
        }

        @Test
        @DisplayName("UT-CONNECT-04: Events published on connection")
        void testEventsPublishedOnConnection() {
            // GIVEN: Existing lobby
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.generateToken(any())).thenReturn("token-123");
            ConnectCommand cmd = new ConnectCommand("David", null);

            // WHEN: Player connects
            connectPlayerLobbyUseCase.execute("player-4", cmd);

            // THEN: Both events published
            verify(applicationEventPublisher).publish(any(PlayerConnectedEvent.class));
            verify(applicationEventPublisher).publish(any(LobbyStateChangedEvent.class));
        }

        @Test
        @DisplayName("UT-CONNECT-05: Multiple players can join")
        void testMultiplePlayersCanJoin() {
            // GIVEN: Empty lobby
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.generateToken(any())).thenReturn("token-123");

            // WHEN: 3 players connect
            connectPlayerLobbyUseCase.execute("p1", new ConnectCommand("Alice", null));
            connectPlayerLobbyUseCase.execute("p2", new ConnectCommand("Bob", null));
            connectPlayerLobbyUseCase.execute("p3", new ConnectCommand("Charlie", null));

            // THEN: All registered (first is admin since lobby is empty, others not)
            verify(playerContextService).registerPlayer("p1", true);
            verify(playerContextService).registerPlayer("p2", false);
            verify(playerContextService).registerPlayer("p3", false);
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        @Test
        @DisplayName("UT-CONNECT-06: Fails when lobby is full")
        void testFailsWhenLobbyIsFull() {
            // GIVEN: Lobby with max players (4)
            lobbyGame = TestDataBuilder.createLobbyGame(4);
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            ConnectCommand cmd = new ConnectCommand("Late", null);

            // WHEN & THEN: Exception thrown
            assertThrows(LobbyFullException.class,
                    () -> connectPlayerLobbyUseCase.execute("player-5", cmd));
        }

        @Test
        @DisplayName("UT-CONNECT-07: Fails when game in progress")
        void testFailsWhenGameInProgress() {
            // GIVEN: Game in progress
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            ConnectCommand cmd = new ConnectCommand("Late", null);

            // WHEN & THEN: Exception thrown
            assertThrows(GameAlreadyStartedException.class,
                    () -> connectPlayerLobbyUseCase.execute("player-x", cmd));
        }

        @Test
        @DisplayName("UT-CONNECT-08: Fails with empty username")
        void testFailsWithEmptyUsername() {
            // GIVEN: Lobby exists
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            ConnectCommand cmd = new ConnectCommand("   ", null);

            // WHEN & THEN: Exception thrown
            assertThrows(IllegalArgumentException.class,
                    () -> connectPlayerLobbyUseCase.execute("player-x", cmd));
        }

        @Test
        @DisplayName("UT-CONNECT-09: Fails with duplicate username")
        void testFailsWithDuplicateUsername() {
            // GIVEN: Lobby with a player
            lobbyGame = TestDataBuilder.createLobbyGame(1);
            String existingName = lobbyGame.getPlayers().get(0).getName();
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            ConnectCommand cmd = new ConnectCommand(existingName, null);

            // WHEN & THEN: Exception thrown
            assertThrows(UsernameTakenException.class,
                    () -> connectPlayerLobbyUseCase.execute("player-x", cmd));
        }

        @Test
        @DisplayName("UT-CONNECT-10: Fails with null username")
        void testFailsWithNullUsername() {
            // GIVEN: Lobby exists
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            ConnectCommand cmd = new ConnectCommand(null, null);

            // WHEN & THEN: Exception thrown
            assertThrows(IllegalArgumentException.class,
                    () -> connectPlayerLobbyUseCase.execute("player-x", cmd));
        }
    }
}
