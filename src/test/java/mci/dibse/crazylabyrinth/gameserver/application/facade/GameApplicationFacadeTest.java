package mci.dibse.crazylabyrinth.gameserver.application.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.game.StartGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ConnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.DisconnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.DisconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.ReconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.TogglePlayerAiControlUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for GameApplicationFacade
 * Verifies correct delegation to use cases
 * Maps to test cases: UT-FACADE-01 through UT-FACADE-12
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameApplicationFacade Tests")
class GameApplicationFacadeTest {

    @Mock private ConnectPlayerLobbyUseCase connectPlayerLobbyUseCase;
    @Mock private ReconnectPlayerGameUseCase reconnectPlayerGameUseCase;
    @Mock private DisconnectPlayerLobbyUseCase disconnectPlayerLobbyUseCase;
    @Mock private StartGameUseCase startGameUseCase;
    @Mock private TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;
    @Mock private ExecuteRotateTileUseCase executeRotateTileUseCase;
    @Mock private ExecutePushTileUseCase executePushTileUseCase;
    @Mock private ExecuteMovePawnUseCase executeMovePawnUseCase;
    @Mock private ExecuteBonusUseCase executeBonusUseCase;
    @Mock private DisconnectPlayerGameUseCase disconnectPlayerGameUseCase;

    private GameApplicationFacade facade;

    @BeforeEach
    void setUp() {
        facade = new GameApplicationFacade(
                connectPlayerLobbyUseCase,
                reconnectPlayerGameUseCase,
                disconnectPlayerLobbyUseCase,
                startGameUseCase,
                togglePlayerAiControlUseCase,
                executeRotateTileUseCase,
                executePushTileUseCase,
                executeMovePawnUseCase,
                executeBonusUseCase,
                disconnectPlayerGameUseCase
        );
    }

    @Nested
    @DisplayName("Lobby Operations")
    class LobbyOperations {

        /**
         * UT-FACADE-01: Delegates connectPlayer to ConnectPlayerLobbyUseCase
         */
        @Test
        @DisplayName("UT-FACADE-01: Delegates connectPlayer correctly")
        void testConnectPlayerDelegation() {
            // GIVEN: Connect command
            ConnectCommand command = new ConnectCommand("testUser", "token123");
            when(connectPlayerLobbyUseCase.execute("player1", command)).thenReturn("player1");

            // WHEN: Connecting player
            String playerId = facade.connectPlayer("player1", command);

            // THEN: Use case is called
            verify(connectPlayerLobbyUseCase).execute("player1", command);
            assertEquals("player1", playerId);
        }

        /**
         * UT-FACADE-02: Delegates reconnectPlayer to ReconnectPlayerGameUseCase
         */
        @Test
        @DisplayName("UT-FACADE-02: Delegates reconnectPlayer correctly")
        void testReconnectPlayerDelegation() {
            // GIVEN: Identifier token
            String token = "reconnect-token";
            when(reconnectPlayerGameUseCase.execute(token)).thenReturn("player1");

            // WHEN: Reconnecting player
            String playerId = facade.reconnectPlayer(token);

            // THEN: Use case is called
            verify(reconnectPlayerGameUseCase).execute(token);
            assertEquals("player1", playerId);
        }

        /**
         * UT-FACADE-03: Delegates disconnectPlayer to both disconnect use cases
         */
        @Test
        @DisplayName("UT-FACADE-03: Delegates disconnectPlayer correctly")
        void testDisconnectPlayerDelegation() {
            // GIVEN: Disconnect command
            DisconnectCommand command = new DisconnectCommand("player1", true);

            // WHEN: Disconnecting player
            facade.disconnectPlayer(command);

            // THEN: Both use cases are called
            verify(disconnectPlayerLobbyUseCase).execute("player1");
            verify(disconnectPlayerGameUseCase).execute("player1", true);
        }
    }

    @Nested
    @DisplayName("Game Management Operations")
    class GameManagementOperations {

        /**
         * UT-FACADE-04: Delegates startGame to StartGameUseCase
         */
        @Test
        @DisplayName("UT-FACADE-04: Delegates startGame correctly")
        void testStartGameDelegation() {
            // GIVEN: Start game command
            StartGameCommand command = new StartGameCommand(
                    "player1",
                    new BoardSize(7, 7),
                    20,
                    8,
                    600
            );

            // WHEN: Starting game
            facade.startGame(command);

            // THEN: Use case is called
            verify(startGameUseCase).execute("player1", command);
        }

        /**
         * UT-FACADE-05: Delegates toggleAiControl to TogglePlayerAiControlUseCase
         */
        @Test
        @DisplayName("UT-FACADE-05: Delegates toggleAiControl correctly")
        void testToggleAiControlDelegation() {
            // GIVEN: Toggle AI command
            ToggleAICommand command = new ToggleAICommand("player1", true);

            // WHEN: Toggling AI control
            facade.toggleAiControl(command);

            // THEN: Use case is called
            verify(togglePlayerAiControlUseCase).execute("player1", true);
        }
    }

    @Nested
    @DisplayName("Gameplay Operations")
    class GameplayOperations {

        /**
         * UT-FACADE-06: Delegates rotateTile to ExecuteRotateTileUseCase
         */
        @Test
        @DisplayName("UT-FACADE-06: Delegates rotateTile correctly")
        void testRotateTileDelegation() {
            // GIVEN: Rotate tile command
            RotateTileCommand command = new RotateTileCommand("player1");

            // WHEN: Rotating tile
            facade.rotateTile(command);

            // THEN: Use case is called
            verify(executeRotateTileUseCase).execute("player1");
        }

        /**
         * UT-FACADE-07: Delegates pushTile to ExecutePushTileUseCase
         */
        @Test
        @DisplayName("UT-FACADE-07: Delegates pushTile correctly")
        void testPushTileDelegation() {
            // GIVEN: Push tile command
            PushTileCommand command = new PushTileCommand("player1", 1, Direction.RIGHT);

            // WHEN: Pushing tile
            facade.pushTile(command);

            // THEN: Use case is called
            verify(executePushTileUseCase).execute("player1", command);
        }

        /**
         * UT-FACADE-08: Delegates movePawn to ExecuteMovePawnUseCase
         */
        @Test
        @DisplayName("UT-FACADE-08: Delegates movePawn correctly")
        void testMovePawnDelegation() {
            // GIVEN: Move pawn command
            MovePawnCommand command = new MovePawnCommand("player1", new Coordinates(2, 3));

            // WHEN: Moving pawn
            facade.movePawn(command);

            // THEN: Use case is called
            verify(executeMovePawnUseCase).execute("player1", command);
        }
    }

    @Nested
    @DisplayName("Bonus Operations")
    class BonusOperations {

        /**
         * UT-FACADE-09: Delegates useBeamBonus to ExecuteBonusUseCase
         */
        @Test
        @DisplayName("UT-FACADE-09: Delegates useBeamBonus correctly")
        void testUseBeamBonusDelegation() {
            // GIVEN: Use beam command
            UseBeamCommand command = new UseBeamCommand("player1", new Coordinates(4, 5));

            // WHEN: Using beam bonus
            facade.useBeamBonus(command);

            // THEN: Use case is called
            verify(executeBonusUseCase).executeBeam("player1", command);
        }

        /**
         * UT-FACADE-10: Delegates useSwapBonus to ExecuteBonusUseCase
         */
        @Test
        @DisplayName("UT-FACADE-10: Delegates useSwapBonus correctly")
        void testUseSwapBonusDelegation() {
            // GIVEN: Use swap command
            UseSwapCommand command = new UseSwapCommand("player1", "player2");

            // WHEN: Using swap bonus
            facade.useSwapBonus(command);

            // THEN: Use case is called
            verify(executeBonusUseCase).executeSwap("player1", "player2");
        }

        /**
         * UT-FACADE-11: Delegates usePushFixedBonus to ExecuteBonusUseCase
         */
        @Test
        @DisplayName("UT-FACADE-11: Delegates usePushFixedBonus correctly")
        void testUsePushFixedBonusDelegation() {
            // GIVEN: Use push fixed command
            UsePushFixedCommand command = new UsePushFixedCommand("player1", 0, Direction.DOWN);

            // WHEN: Using push fixed bonus
            facade.usePushFixedBonus(command);

            // THEN: Use case is called
            verify(executeBonusUseCase).executePushFixed("player1", command);
        }

        /**
         * UT-FACADE-12: Delegates usePushTwiceBonus to ExecuteBonusUseCase
         */
        @Test
        @DisplayName("UT-FACADE-12: Delegates usePushTwiceBonus correctly")
        void testUsePushTwiceBonusDelegation() {
            // GIVEN: Use push twice command
            UsePushTwiceCommand command = new UsePushTwiceCommand("player1");

            // WHEN: Using push twice bonus
            facade.usePushTwiceBonus(command);

            // THEN: Use case is called
            verify(executeBonusUseCase).executePushTwice("player1");
        }
    }
}
