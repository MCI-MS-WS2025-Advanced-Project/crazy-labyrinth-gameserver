package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for TogglePlayerAiControlUseCase
 * Tests AI control toggle functionality
 * Maps to test cases: UT-TOGGLE-01 through UT-TOGGLE-05
 * Requirements: S7.5.1 (AI Control Toggle)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TogglePlayerAiControlUseCase Tests")
class TogglePlayerAiControlUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;

    private Game game;
    private String playerId;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        togglePlayerAiControlUseCase = new TogglePlayerAiControlUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher,
                gameLockService
        );

        game = TestDataBuilder.createGameInProgress(2, 0);
        playerId = game.getPlayers().get(0).getId();
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-TOGGLE-01: Toggle AI control on")
        void testToggleAiControlOn() {
            // GIVEN: Game exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Toggle AI on
            togglePlayerAiControlUseCase.execute(playerId, true);

            // THEN: Control strategy set to AI
            verify(playerContextService).setControlStrategy(playerId, PlayerControlStrategy.AI);
        }

        @Test
        @DisplayName("UT-TOGGLE-02: Toggle AI control off")
        void testToggleAiControlOff() {
            // GIVEN: Game exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Toggle AI off
            togglePlayerAiControlUseCase.execute(playerId, false);

            // THEN: Control strategy set to HUMAN
            verify(playerContextService).setControlStrategy(playerId, PlayerControlStrategy.HUMAN);
        }

        @Test
        @DisplayName("UT-TOGGLE-03: Event published with AI strategy")
        void testEventPublishedWithAiStrategy() {
            // GIVEN: Game exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Toggle AI on
            togglePlayerAiControlUseCase.execute(playerId, true);

            // THEN: Event published with player info
            ArgumentCaptor<PlayerInfoChangedEvent> captor =
                    ArgumentCaptor.forClass(PlayerInfoChangedEvent.class);
            verify(applicationEventPublisher).publish(captor.capture());

            PlayerInfoChangedEvent event = captor.getValue();
            assertNotNull(event.getPlayer());
            assertEquals(playerId, event.getPlayer().getId());
        }

        @Test
        @DisplayName("UT-TOGGLE-04: Event published with HUMAN strategy")
        void testEventPublishedWithHumanStrategy() {
            // GIVEN: Game exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Toggle AI off
            togglePlayerAiControlUseCase.execute(playerId, false);

            // THEN: Event published with player info
            ArgumentCaptor<PlayerInfoChangedEvent> captor =
                    ArgumentCaptor.forClass(PlayerInfoChangedEvent.class);
            verify(applicationEventPublisher).publish(captor.capture());

            PlayerInfoChangedEvent event = captor.getValue();
            assertNotNull(event.getPlayer());
            assertEquals(playerId, event.getPlayer().getId());
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        @Test
        @DisplayName("UT-TOGGLE-05: Fails when no game exists")
        void testFailsWhenNoGameExists() {
            // GIVEN: No game
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN & THEN: Exception thrown
            assertThrows(ApplicationException.class,
                    () -> togglePlayerAiControlUseCase.execute(playerId, true));

            verify(playerContextService, never()).setControlStrategy(any(), any());
            verify(applicationEventPublisher, never()).publish(any());
        }
    }
}
