package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerControlStrategyChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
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

    private TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;

    private Game game;
    private String playerId;

    @BeforeEach
    void setUp() {
        togglePlayerAiControlUseCase = new TogglePlayerAiControlUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher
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

            // THEN: Event published with AI strategy
            ArgumentCaptor<PlayerControlStrategyChangedEvent> captor =
                    ArgumentCaptor.forClass(PlayerControlStrategyChangedEvent.class);
            verify(applicationEventPublisher).publish(captor.capture());

            PlayerControlStrategyChangedEvent event = captor.getValue();
            assertEquals(playerId, event.getPlayerId());
            assertEquals(PlayerControlStrategy.AI, event.getNewStrategy());
        }

        @Test
        @DisplayName("UT-TOGGLE-04: Event published with HUMAN strategy")
        void testEventPublishedWithHumanStrategy() {
            // GIVEN: Game exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Toggle AI off
            togglePlayerAiControlUseCase.execute(playerId, false);

            // THEN: Event published with HUMAN strategy
            ArgumentCaptor<PlayerControlStrategyChangedEvent> captor =
                    ArgumentCaptor.forClass(PlayerControlStrategyChangedEvent.class);
            verify(applicationEventPublisher).publish(captor.capture());

            PlayerControlStrategyChangedEvent event = captor.getValue();
            assertEquals(playerId, event.getPlayerId());
            assertEquals(PlayerControlStrategy.HUMAN, event.getNewStrategy());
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
            assertThrows(GameException.GeneralGameException.class,
                    () -> togglePlayerAiControlUseCase.execute(playerId, true));

            verify(playerContextService, never()).setControlStrategy(any(), any());
            verify(applicationEventPublisher, never()).publish(any());
        }
    }
}
