package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.model.GameState;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for ApplicationDTOMapper
 * Tests domain model to DTO mapping
 * Maps to test cases: UT-MAPPER-01 through UT-MAPPER-08
 * Requirements: S12.1.1 (DTO Mapping)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationDTOMapper Tests")
class ApplicationDTOMapperTest {

    @Mock
    private PlayerContextService playerContextService;

    private ApplicationDTOMapper mapper;

    private Game game;

    @BeforeEach
    void setUp() {
        mapper = new ApplicationDTOMapper(playerContextService);
        game = TestDataBuilder.createGameWithFullyConnectedBoard(2);
        game.start();
    }

    @Nested
    @DisplayName("Game State Mapping")
    class GameStateMappingTests {

        @Test
        @DisplayName("UT-MAPPER-01: Maps game state with all fields")
        void testMapsGameStateWithAllFields() {
            // GIVEN: Game in progress
            when(playerContextService.isAdmin(any())).thenReturn(false);
            when(playerContextService.isAiControlled(any())).thenReturn(false);

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game);

            // THEN: All fields mapped
            assertNotNull(state);
            assertEquals(game.getId(), state.getGameId());
            assertEquals(game.getStatus().name(), state.getGameStatus());
            assertNotNull(state.getBoard());
            assertNotNull(state.getPlayers());
            assertEquals(2, state.getPlayers().size());
        }

        @Test
        @DisplayName("UT-MAPPER-02: Maps player admin status")
        void testMapsPlayerAdminStatus() {
            // GIVEN: First player is admin, second is not
            String player1Id = game.getPlayers().get(0).getId();
            String player2Id = game.getPlayers().get(1).getId();
            when(playerContextService.isAdmin(player1Id)).thenReturn(true);
            when(playerContextService.isAdmin(player2Id)).thenReturn(false);
            when(playerContextService.isAiControlled(player1Id)).thenReturn(false);
            when(playerContextService.isAiControlled(player2Id)).thenReturn(false);

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game);

            // THEN: Admin status in DTO
            verify(playerContextService).isAdmin(player1Id);
        }

        @Test
        @DisplayName("UT-MAPPER-03: Maps player AI control status")
        void testMapsPlayerAiControlStatus() {
            // GIVEN: Second player is AI controlled, first is not
            String player1Id = game.getPlayers().get(0).getId();
            String player2Id = game.getPlayers().get(1).getId();
            when(playerContextService.isAdmin(player1Id)).thenReturn(false);
            when(playerContextService.isAdmin(player2Id)).thenReturn(false);
            when(playerContextService.isAiControlled(player1Id)).thenReturn(false);
            when(playerContextService.isAiControlled(player2Id)).thenReturn(true);

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game);

            // THEN: AI control status queried
            verify(playerContextService).isAiControlled(player2Id);
        }

        @Test
        @DisplayName("UT-MAPPER-04: Maps current player ID")
        void testMapsCurrentPlayerId() {
            // GIVEN: Game with current player
            when(playerContextService.isAdmin(any())).thenReturn(false);
            when(playerContextService.isAiControlled(any())).thenReturn(false);

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game);

            // THEN: Current player ID mapped
            assertEquals(game.getCurrentPlayer().getId(), state.getCurrentPlayerId());
        }

        @Test
        @DisplayName("UT-MAPPER-05: Maps turn state")
        void testMapsTurnState() {
            // GIVEN: Game with turn state
            when(playerContextService.isAdmin(any())).thenReturn(false);
            when(playerContextService.isAiControlled(any())).thenReturn(false);

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game);

            // THEN: Turn state mapped
            assertEquals(game.getTurnState().name(), state.getCurrentTurnState());
        }
    }

    @Nested
    @DisplayName("Tile Mapping")
    class TileMappingTests {

        @Test
        @DisplayName("UT-MAPPER-06: Maps tile DTO")
        void testMapsTileDTO() {
            // GIVEN: Tile from board
            Tile tile = game.getBoard().getSpareTile();

            // WHEN: Map to DTO
            var tileDto = mapper.mapToTileDTO(tile);

            // THEN: Tile mapped
            assertNotNull(tileDto);
        }
    }

    @Nested
    @DisplayName("Player With Session State")
    class PlayerSessionMappingTests {

        @Test
        @DisplayName("UT-MAPPER-07: Gets player with session state")
        void testGetsPlayerWithSessionState() {
            // GIVEN: Game with players
            when(playerContextService.isAdmin(any())).thenReturn(false);
            when(playerContextService.isAiControlled(any())).thenReturn(false);

            // WHEN: Get player with session state
            var players = mapper.getPlayerWithSessionState(game);

            // THEN: Players returned
            assertNotNull(players);
            assertEquals(2, players.size());
        }

        @Test
        @DisplayName("UT-MAPPER-08: Queries session state for all players")
        void testQueriesSessionStateForAllPlayers() {
            // GIVEN: Game with 2 players
            when(playerContextService.isAdmin(any())).thenReturn(false);
            when(playerContextService.isAiControlled(any())).thenReturn(false);

            // WHEN: Get player with session state
            mapper.getPlayerWithSessionState(game);

            // THEN: Session state queried for each player
            verify(playerContextService, times(2)).isAdmin(any());
            verify(playerContextService, times(2)).isAiControlled(any());
        }
    }
}
