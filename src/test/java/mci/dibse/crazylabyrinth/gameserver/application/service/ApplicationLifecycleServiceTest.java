package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for ApplicationLifecycleService
 * Tests application lifecycle coordination
 * Maps to test cases: UT-LIFECYCLE-01 through UT-LIFECYCLE-12
 * Requirements: S16.1.1 (Application Lifecycle Management)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationLifecycleService Tests")
class ApplicationLifecycleServiceTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private TimerServicePort timerService;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private AchievementService achievementService;

    private ApplicationLifecycleService lifecycleService;

    @BeforeEach
    void setUp() {
        lifecycleService = new ApplicationLifecycleService(
                gameRepository,
                timerService,
                playerContextService,
                achievementService
        );
    }

    @Nested
    @DisplayName("Complete Reset")
    class CompleteResetTests {

        @Test
        @DisplayName("UT-LIFECYCLE-01: Complete reset stops timers")
        void testCompleteResetStopsTimers() {
            // WHEN: Perform complete reset
            lifecycleService.performCompleteReset();

            // THEN: Both timers stopped
            verify(timerService).stopTurnTimer();
            verify(timerService).stopGameTimer();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-02: Complete reset clears game state")
        void testCompleteResetClearsGameState() {
            // WHEN: Perform complete reset
            lifecycleService.performCompleteReset();

            // THEN: Repository cleared
            verify(gameRepository).clear();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-03: Complete reset clears player context")
        void testCompleteResetClearsPlayerContext() {
            // WHEN: Perform complete reset
            lifecycleService.performCompleteReset();

            // THEN: Player context reset
            verify(playerContextService).resetAll();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-04: Complete reset clears achievements")
        void testCompleteResetClearsAchievements() {
            // WHEN: Perform complete reset
            lifecycleService.performCompleteReset();

            // THEN: Achievements reset
            verify(achievementService).resetAllAchievements();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-05: Complete reset executes in correct order")
        void testCompleteResetExecutesInCorrectOrder() {
            // WHEN: Perform complete reset
            lifecycleService.performCompleteReset();

            // THEN: Operations in order (timers first, then state)
            InOrder inOrder = inOrder(timerService, gameRepository, playerContextService, achievementService);
            inOrder.verify(timerService).stopTurnTimer();
            inOrder.verify(timerService).stopGameTimer();
            inOrder.verify(gameRepository).clear();
            inOrder.verify(playerContextService).resetAll();
            inOrder.verify(achievementService).resetAllAchievements();
        }
    }

    @Nested
    @DisplayName("Game Start Preparation")
    class GameStartPreparationTests {

        @Test
        @DisplayName("UT-LIFECYCLE-06: Game start preparation resets player stats")
        void testGameStartPreparationResetsPlayerStats() {
            // WHEN: Prepare for game start
            lifecycleService.prepareForGameStart();

            // THEN: Player context prepared
            verify(playerContextService).prepareForNewGame();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-07: Game start preparation resets achievements")
        void testGameStartPreparationResetsAchievements() {
            // WHEN: Prepare for game start
            lifecycleService.prepareForGameStart();

            // THEN: Achievements reset
            verify(achievementService).resetAllAchievements();
        }
    }

    @Nested
    @DisplayName("Lobby Return Preparation")
    class LobbyReturnPreparationTests {

        @Test
        @DisplayName("UT-LIFECYCLE-08: Lobby return stops timers")
        void testLobbyReturnStopsTimers() {
            // GIVEN: Finished game
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            when(playerContextService.isConnected(any())).thenReturn(true);
            when(playerContextService.getAllStatistics()).thenReturn(new HashMap<>());

            // WHEN: Prepare for lobby return
            lifecycleService.prepareForLobbyReturn(game);

            // THEN: Timers stopped
            verify(timerService).stopTurnTimer();
            verify(timerService).stopGameTimer();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-09: Lobby return evaluates achievements")
        void testLobbyReturnEvaluatesAchievements() {
            // GIVEN: Finished game with player stats
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            when(playerContextService.isConnected(any())).thenReturn(true);

            Map<String, PlayerGameStats> stats = new HashMap<>();
            when(playerContextService.getAllStatistics()).thenReturn(stats);

            // WHEN: Prepare for lobby return
            lifecycleService.prepareForLobbyReturn(game);

            // THEN: Achievements evaluated
            verify(achievementService).evaluateAndUnlockAchievements(stats);
        }

        @Test
        @DisplayName("UT-LIFECYCLE-10: Lobby return handles disconnected players")
        void testLobbyReturnHandlesDisconnectedPlayers() {
            // GIVEN: Game with one disconnected player
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            String player1Id = game.getPlayers().get(0).getId();
            String player2Id = game.getPlayers().get(1).getId();
            when(playerContextService.isConnected(player1Id)).thenReturn(false);
            when(playerContextService.isConnected(player2Id)).thenReturn(true);
            when(playerContextService.getAllStatistics()).thenReturn(new HashMap<>());

            // WHEN: Prepare for lobby return
            lifecycleService.prepareForLobbyReturn(game);

            // THEN: Disconnected players handled
            verify(playerContextService).prepareForLobbyReturn(any(List.class));
        }
    }

    @Nested
    @DisplayName("Player Disconnect Handling")
    class PlayerDisconnectHandlingTests {

        @Test
        @DisplayName("UT-LIFECYCLE-11: handlePlayerDisconnect resets when all disconnected")
        void testHandlePlayerDisconnectResetsWhenAllDisconnected() {
            // GIVEN: All players disconnected
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(true);

            // WHEN: Handle player disconnect
            lifecycleService.handlePlayerDisconnect();

            // THEN: Complete reset performed
            verify(timerService).stopTurnTimer();
            verify(timerService).stopGameTimer();
            verify(gameRepository).clear();
            verify(playerContextService).resetAll();
            verify(achievementService).resetAllAchievements();
        }

        @Test
        @DisplayName("UT-LIFECYCLE-12: handlePlayerDisconnect does nothing when players remain")
        void testHandlePlayerDisconnectDoesNothingWhenPlayersRemain() {
            // GIVEN: Some players still connected
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Handle player disconnect
            lifecycleService.handlePlayerDisconnect();

            // THEN: No reset performed
            verify(timerService, never()).stopTurnTimer();
            verify(gameRepository, never()).clear();
            verify(playerContextService, never()).resetAll();
        }
    }

    @Nested
    @DisplayName("New Lobby Preparation")
    class NewLobbyPreparationTests {

        @Test
        @DisplayName("UT-LIFECYCLE-13: New lobby preparation clears tokens")
        void testNewLobbyPreparationClearsTokens() {
            // WHEN: Prepare for new lobby
            lifecycleService.prepareForNewLobby();

            // THEN: Tokens cleared
            verify(playerContextService).clearAllTokens();
        }
    }
}
