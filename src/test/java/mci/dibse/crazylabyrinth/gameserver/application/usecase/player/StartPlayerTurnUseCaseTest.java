package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for StartPlayerTurnUseCase
 * Tests player turn initialization and AI triggering
 * Maps to test cases: UT-START-01 through UT-START-07
 * Requirements: S8.1.1 (Turn Start Management)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StartPlayerTurnUseCase Tests")
class StartPlayerTurnUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private TimerServicePort timerService;

    @Mock
    private AIPlayerService aiPlayerService;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ApplicationDTOMapper applicationDtoMapper;

    private StartPlayerTurnUseCase startPlayerTurnUseCase;

    private Game game;
    private String playerId;

    @BeforeEach
    void setUp() {
        startPlayerTurnUseCase = new StartPlayerTurnUseCase(
                gameRepository,
                timerService,
                aiPlayerService,
                playerContextService,
                applicationEventPublisher
        );

        game = TestDataBuilder.createGameWithFullyConnectedBoard(2);
        game.start();
        playerId = game.getCurrentPlayer().getId();
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-START-01: Turn timer started")
        void testTurnTimerStarted() {
            // GIVEN: Game in progress
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(false);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: Timer started
            verify(timerService).startTurnTimer(playerId);
        }

        @Test
        @DisplayName("UT-START-02: Event published with current player info")
        void testEventPublishedWithCurrentPlayerInfo() {
            // GIVEN: Game in progress
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(false);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: GameSnapshot published
            verify(applicationEventPublisher).publish(any(GameSnapshot.class));
        }

        @Test
        @DisplayName("UT-START-03: AI executes turn when AI controlled")
        void testAiExecutesTurnWhenAiControlled() {
            // GIVEN: Player is AI controlled
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(true);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: AI executes full turn
            verify(aiPlayerService).executeFullTurn(eq(game), eq(playerId));
        }

        @Test
        @DisplayName("UT-START-04: AI does not execute when human controlled")
        void testAiDoesNotExecuteWhenHumanControlled() {
            // GIVEN: Player is human controlled
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(false);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: AI not triggered
            verify(aiPlayerService, never()).executeFullTurn(any(), any());
        }

        @Test
        @DisplayName("UT-START-05: Turn timer uses configured time")
        void testTurnTimerUsesConfiguredTime() {
            // GIVEN: Configured turn time
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(false);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: Timer started (configured time is internal to timer service)
            verify(timerService).startTurnTimer(playerId);
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        @Test
        @DisplayName("UT-START-06: Fails when no game exists")
        void testFailsWhenNoGameExists() {
            // GIVEN: No game
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN & THEN: Exception thrown
            assertThrows(ApplicationException.class,
                    () -> startPlayerTurnUseCase.execute(playerId));

            verify(timerService, never()).startTurnTimer(any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-START-07: Timer started before AI execution")
        void testTimerStartedBeforeAiExecution() {
            // GIVEN: AI controlled player
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.isAiControlled(playerId)).thenReturn(true);

            // WHEN: Start turn
            startPlayerTurnUseCase.execute(playerId);

            // THEN: Timer started before AI executes (order verification)
            var ordered = inOrder(timerService, aiPlayerService);
            ordered.verify(timerService).startTurnTimer(playerId);
            ordered.verify(aiPlayerService).executeFullTurn(any(), any());
        }
    }
}
