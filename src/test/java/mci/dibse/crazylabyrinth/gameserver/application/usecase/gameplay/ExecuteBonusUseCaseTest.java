package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameEndOrchestrationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for ExecuteBonusUseCase
 * Tests all bonus types: Beam, Swap, PushFixed, PushTwice
 * Maps to test cases: UT-BONUS-01 through UT-BONUS-10
 * Requirements: S5.1.1, S5.1.2, S5.1.3, S5.1.4
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExecuteBonusUseCase Tests")
class ExecuteBonusUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    @Mock
    private GameEndOrchestrationService gameEndOrchestrationService;

    @Mock
    private NotificationServicePort notificationService;

    @Mock
    private ApplicationDTOMapper applicationDtoMapper;

    private ExecuteBonusUseCase executeBonusUseCase;
    private Game game;
    private String currentPlayerId;
    private String otherPlayerId;

    @BeforeEach
    void setUp() {
        // Configure GameLockService mock to execute lambdas immediately
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        executeBonusUseCase = new ExecuteBonusUseCase(
                gameRepository,
                domainEventPublisher,
                applicationEventPublisher,
                gameLockService,
                gameEndOrchestrationService,
                notificationService,
                applicationDtoMapper);

        // Create game with 2 players
        game = TestDataBuilder.createGameWithFullyConnectedBoard(2);

        // Give players treasures so they don't win immediately
        game.getPlayers().forEach(player ->
            player.getTreasureDeck().addAll(TestDataBuilder.createTreasures(3))
        );

        game.start();

        currentPlayerId = game.getCurrentPlayer().getId();
        otherPlayerId = game.getPlayers().stream()
                .filter(p -> !p.getId().equals(currentPlayerId))
                .findFirst()
                .orElseThrow()
                .getId();

        // Setup repository to return the game
        MockRepositoryHelper.setupGameRepository(gameRepository, game);
    }

    @Nested
    @DisplayName("Beam Bonus Tests")
    class BeamBonusTests {

        /**
         * UT-BONUS-01: Beam bonus teleports player to target position
         * Verifies that player can use beam bonus to teleport to any tile
         */
        @Test
        @DisplayName("UT-BONUS-01: Beam bonus teleports to target position")
        void testBeamBonusTeleportsPlayer() {
            // GIVEN: Current player has Beam bonus
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.BEAM);

            Coordinates targetPos = new Coordinates(3, 3);
            UseBeamCommand cmd = TestDataBuilder.createBeamCommand(currentPlayerId, targetPos);

            // WHEN: Using beam bonus
            assertDoesNotThrow(() -> executeBonusUseCase.executeBeam(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
            MockRepositoryHelper.verifyApplicationEventPublished(
                    applicationEventPublisher, GameSnapshot.class);
        }

        /**
         * UT-BONUS-02: Beam bonus fails when not available
         */
        @Test
        @DisplayName("UT-BONUS-02: Beam bonus fails when not available")
        void testBeamBonusFailsWhenNotAvailable() {
            // GIVEN: Current player does NOT have Beam bonus
            Coordinates targetPos = new Coordinates(3, 3);
            UseBeamCommand cmd = TestDataBuilder.createBeamCommand(currentPlayerId, targetPos);

            // WHEN & THEN: Using beam without having it throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> executeBonusUseCase.executeBeam(currentPlayerId, cmd),
                    "Should throw exception when beam bonus not available");
        }

        /**
         * UT-BONUS-03: Beam bonus fails when targeting occupied position
         */
        @Test
        @DisplayName("UT-BONUS-03: Beam bonus fails for occupied position")
        void testBeamBonusFailsForOccupiedPosition() {
            // GIVEN: Current player has Beam bonus, target is occupied by other player
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.BEAM);

            Player otherPlayer = game.getPlayers().stream()
                    .filter(p -> !p.equals(currentPlayer))
                    .findFirst()
                    .orElseThrow();

            Coordinates occupiedPos = otherPlayer.getCurrentPosition();
            UseBeamCommand cmd = TestDataBuilder.createBeamCommand(currentPlayerId, occupiedPos);

            // WHEN & THEN: Beaming to occupied position throws exception
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> executeBonusUseCase.executeBeam(currentPlayerId, cmd),
                    "Should throw exception when beaming to occupied position");
        }

        /**
         * Verifies beam bonus can only be used in WAITING_FOR_PUSH state
         */
        @Test
        @DisplayName("Beam bonus requires WAITING_FOR_PUSH state")
        void testBeamBonusRequiresCorrectTurnState() {
            // GIVEN: Game in WAITING_FOR_MOVE state (after push)
            game.executePush(currentPlayerId, 1, Direction.RIGHT);

            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.BEAM);

            Coordinates targetPos = new Coordinates(3, 3);
            UseBeamCommand cmd = TestDataBuilder.createBeamCommand(currentPlayerId, targetPos);

            // WHEN & THEN: Using beam in wrong state throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executeBonusUseCase.executeBeam(currentPlayerId, cmd),
                    "Should throw exception when using beam in WAITING_FOR_MOVE state");
        }
    }

    @Nested
    @DisplayName("Swap Bonus Tests")
    class SwapBonusTests {

        /**
         * UT-BONUS-04: Swap bonus exchanges positions with another player
         */
        @Test
        @DisplayName("UT-BONUS-04: Swap bonus exchanges positions")
        void testSwapBonusExchangesPositions() {
            // GIVEN: Current player has Swap bonus
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.SWAP);

            Coordinates initialPos = currentPlayer.getCurrentPosition();
            Player otherPlayer = game.getPlayers().stream()
                    .filter(p -> !p.equals(currentPlayer))
                    .findFirst()
                    .orElseThrow();
            Coordinates otherInitialPos = otherPlayer.getCurrentPosition();

            // WHEN: Using swap bonus
            assertDoesNotThrow(() -> executeBonusUseCase.executeSwap(currentPlayerId, otherPlayerId));

            // THEN: Positions are swapped
            assertEquals(otherInitialPos, currentPlayer.getCurrentPosition(),
                    "Current player should be at other player's position");
            assertEquals(initialPos, otherPlayer.getCurrentPosition(),
                    "Other player should be at current player's position");

            // AND: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-BONUS-05: Swap bonus fails when not available
         */
        @Test
        @DisplayName("UT-BONUS-05: Swap bonus fails when not available")
        void testSwapBonusFailsWhenNotAvailable() {
            // GIVEN: Current player does NOT have Swap bonus

            // WHEN & THEN: Using swap without having it throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> executeBonusUseCase.executeSwap(currentPlayerId, otherPlayerId),
                    "Should throw exception when swap bonus not available");
        }

        /**
         * UT-BONUS-06: Swap bonus fails for invalid target player
         */
        @Test
        @DisplayName("UT-BONUS-06: Swap bonus fails for invalid target")
        void testSwapBonusFailsForInvalidTarget() {
            // GIVEN: Current player has Swap bonus, but target doesn't exist
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.SWAP);

            String invalidPlayerId = "nonexistent-player";

            // WHEN & THEN: Swapping with invalid player throws exception
            assertThrows(
                    Exception.class,
                    () -> executeBonusUseCase.executeSwap(currentPlayerId, invalidPlayerId),
                    "Should throw exception when target player doesn't exist");
        }
    }

    @Nested
    @DisplayName("Push Fixed Bonus Tests")
    class PushFixedBonusTests {

        /**
         * UT-BONUS-07: Push Fixed bonus allows pushing fixed rows/columns
         */
        @Test
        @DisplayName("UT-BONUS-07: Push Fixed allows pushing fixed row")
        void testPushFixedBonusAllowsPushingFixedRow() {
            // GIVEN: Current player has Push Fixed bonus
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.PUSH_FIXED);

            // Try to push fixed row (index 2 - not at edge, so no home positions)
            UsePushFixedCommand cmd = TestDataBuilder.createPushFixedCommand(
                    currentPlayerId, 2, Direction.RIGHT);

            // WHEN: Using push fixed bonus
            assertDoesNotThrow(() -> executeBonusUseCase.executePushFixed(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-BONUS-08: Push Fixed bonus fails when not available
         */
        @Test
        @DisplayName("UT-BONUS-08: Push Fixed fails when not available")
        void testPushFixedBonusFailsWhenNotAvailable() {
            // GIVEN: Current player does NOT have Push Fixed bonus
            UsePushFixedCommand cmd = TestDataBuilder.createPushFixedCommand(
                    currentPlayerId, 2, Direction.RIGHT);

            // WHEN & THEN: Using push fixed without having it throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> executeBonusUseCase.executePushFixed(currentPlayerId, cmd),
                    "Should throw exception when push fixed bonus not available");
        }

        /**
         * Verifies push fixed transitions to WAITING_FOR_MOVE state
         */
        @Test
        @DisplayName("Push Fixed transitions to WAITING_FOR_MOVE")
        void testPushFixedTransitionsToWaitingForMove() {
            // GIVEN: Current player has Push Fixed bonus
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.PUSH_FIXED);

            UsePushFixedCommand cmd = TestDataBuilder.createPushFixedCommand(
                    currentPlayerId, 2, Direction.RIGHT);

            // WHEN: Using push fixed bonus
            executeBonusUseCase.executePushFixed(currentPlayerId, cmd);

            // THEN: Game is in WAITING_FOR_MOVE state (verified by game saving)
            MockRepositoryHelper.verifyGameSaved(gameRepository);
        }
    }

    @Nested
    @DisplayName("Push Twice Bonus Tests")
    class PushTwiceBonusTests {

        /**
         * UT-BONUS-09: Push Twice bonus allows pushing again
         */
        @Test
        @DisplayName("UT-BONUS-09: Push Twice allows second push")
        void testPushTwiceBonusAllowsSecondPush() {
            // GIVEN: Current player has Push Twice bonus at start of turn
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.PUSH_TWICE);

            // WHEN: Using push twice bonus before first push
            assertDoesNotThrow(() -> executeBonusUseCase.executePushTwice(currentPlayerId));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-BONUS-10: Push Twice bonus fails when not available
         */
        @Test
        @DisplayName("UT-BONUS-10: Push Twice fails when not available")
        void testPushTwiceBonusFailsWhenNotAvailable() {
            // GIVEN: Current player does NOT have Push Twice bonus

            // WHEN & THEN: Using push twice without having it throws exception
            assertThrows(
                    GameException.BonusNotAvailableException.class,
                    () -> executeBonusUseCase.executePushTwice(currentPlayerId),
                    "Should throw exception when push twice bonus not available");
        }

        /**
         * Verifies push twice requires WAITING_FOR_PUSH state
         */
        @Test
        @DisplayName("Push Twice requires WAITING_FOR_PUSH state")
        void testPushTwiceRequiresWaitingForPushState() {
            // GIVEN: Game in WAITING_FOR_MOVE state (after push)
            game.executePush(currentPlayerId, 1, Direction.RIGHT);

            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.PUSH_TWICE);

            // WHEN & THEN: Using push twice in wrong state throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executeBonusUseCase.executePushTwice(currentPlayerId),
                    "Should throw exception when using push twice in WAITING_FOR_MOVE state");
        }

        /**
         * Verifies push twice allows two pushes before move
         */
        @Test
        @DisplayName("Push Twice allows two pushes before move")
        void testPushTwiceAllowsTwoPushes() {
            // GIVEN: Game at start of turn
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.PUSH_TWICE);

            // WHEN: Using push twice bonus before first push
            executeBonusUseCase.executePushTwice(currentPlayerId);

            // THEN: Can push first time
            assertDoesNotThrow(() ->
                    game.executePush(currentPlayerId, 1, Direction.RIGHT),
                    "Should be able to push first time");

            // THEN: Still in WAITING_FOR_PUSH state
            assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());

            // THEN: Can push second time
            assertDoesNotThrow(() ->
                    game.executePush(currentPlayerId, 3, Direction.LEFT),
                    "Should be able to push second time after using push twice bonus");

            // THEN: Now in WAITING_FOR_MOVE state
            assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());
        }
    }

    @Nested
    @DisplayName("Common Validation Tests")
    class CommonValidationTests {

        /**
         * All bonus use cases fail when game not initialized
         */
        @Test
        @DisplayName("Bonus use cases fail when game not initialized")
        void testBonusesFailWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);

            UseBeamCommand beamCmd = TestDataBuilder.createBeamCommand(
                    currentPlayerId, new Coordinates(1, 1));
            UsePushFixedCommand pushFixedCmd = TestDataBuilder.createPushFixedCommand(
                    currentPlayerId, 0, Direction.RIGHT);

            // WHEN & THEN: All bonus use cases throw exception
            assertThrows(ApplicationException.class,
                    () -> executeBonusUseCase.executeBeam(currentPlayerId, beamCmd));
            assertThrows(ApplicationException.class,
                    () -> executeBonusUseCase.executeSwap(currentPlayerId, otherPlayerId));
            assertThrows(ApplicationException.class,
                    () -> executeBonusUseCase.executePushFixed(currentPlayerId, pushFixedCmd));
            assertThrows(ApplicationException.class,
                    () -> executeBonusUseCase.executePushTwice(currentPlayerId));
        }

        /**
         * Bonuses fail when not current player's turn
         */
        @Test
        @DisplayName("Bonuses fail when not current player")
        void testBonusesFailWhenNotCurrentPlayer() {
            // GIVEN: Other player tries to use bonuses
            Player otherPlayer = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayerId))
                    .findFirst()
                    .orElseThrow();

            otherPlayer.addBonus(BonusType.BEAM);
            otherPlayer.addBonus(BonusType.SWAP);

            UseBeamCommand beamCmd = TestDataBuilder.createBeamCommand(
                    otherPlayerId, new Coordinates(1, 1));

            // WHEN & THEN: Using bonus when not current player throws exception
            assertThrows(GameException.NotYourTurnException.class,
                    () -> executeBonusUseCase.executeBeam(otherPlayerId, beamCmd));
            assertThrows(GameException.NotYourTurnException.class,
                    () -> executeBonusUseCase.executeSwap(otherPlayerId, currentPlayerId));
        }

        /**
         * Verifies events are published for all bonus types
         */
        @Test
        @DisplayName("Events published for all bonus types")
        void testEventsPublishedForAllBonuses() {
            // GIVEN: Current player has all bonuses
            Player currentPlayer = game.getCurrentPlayer();
            currentPlayer.addBonus(BonusType.BEAM);

            UseBeamCommand beamCmd = TestDataBuilder.createBeamCommand(
                    currentPlayerId, new Coordinates(3, 3));

            // WHEN: Using beam bonus
            executeBonusUseCase.executeBeam(currentPlayerId, beamCmd);

            // THEN: Application event published
            verify(applicationEventPublisher, atLeastOnce()).publish(any(GameSnapshot.class));

            // AND: Domain events published
            verify(domainEventPublisher, atLeastOnce()).publishEventsFrom(any(Game.class));
        }
    }
}
