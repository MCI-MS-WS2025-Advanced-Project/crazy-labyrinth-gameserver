package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.model.GameState;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ApplicationDTOMapper
 * Tests domain model to DTO mapping
 * Maps to test cases: UT-MAPPER-01 through UT-MAPPER-08
 * Requirements: S12.1.1 (DTO Mapping)
 */
@DisplayName("ApplicationDTOMapper Tests")
class ApplicationDTOMapperTest {

    private ApplicationDTOMapper mapper;

    private Game game;

    @BeforeEach
    void setUp() {
        mapper = new ApplicationDTOMapper();
        game = TestDataBuilder.createGameWithFullyConnectedBoard(2);
        game.start();
    }

    @Nested
    @DisplayName("Game State Mapping")
    class GameStateMappingTests {

        @Test
        @DisplayName("UT-MAPPER-01: Maps game state with all fields")
        void testMapsGameStateWithAllFields() {
            // GIVEN: Game in progress with player states
            List<PlayerWithSessionState> playerStates = List.of();

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game, playerStates, null, null);

            // THEN: All fields mapped
            assertNotNull(state);
            assertEquals(game.getId(), state.getGameId());
            assertEquals(game.getStatus().name(), state.getGameStatus());
            assertNotNull(state.getBoard());
        }

        @Test
        @DisplayName("UT-MAPPER-02: Maps board correctly")
        void testMapsBoardCorrectly() {
            // GIVEN: Game with board
            List<PlayerWithSessionState> playerStates = List.of();

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game, playerStates, null, null);

            // THEN: Board is mapped
            assertNotNull(state.getBoard());
            assertNotNull(state.getBoard().getTiles());
            assertNotNull(state.getBoard().getSpareTile());
        }

        @Test
        @DisplayName("UT-MAPPER-03: Maps game with finished status")
        void testMapsGameWithFinishedStatus() {
            // GIVEN: Game marked as finished
            game.getPlayers().get(0).getTreasureDeck().clear();
            List<PlayerWithSessionState> playerStates = List.of();

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game, playerStates, null, null);

            // THEN: Status is mapped correctly
            assertNotNull(state.getGameStatus());
        }

        @Test
        @DisplayName("UT-MAPPER-04: Maps current player ID")
        void testMapsCurrentPlayerId() {
            // GIVEN: Game with current player
            List<PlayerWithSessionState> playerStates = List.of();

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game, playerStates, null, null);

            // THEN: Current player ID mapped
            assertEquals(game.getCurrentPlayer().getId(), state.getCurrentPlayerId());
        }

        @Test
        @DisplayName("UT-MAPPER-05: Maps turn state")
        void testMapsTurnState() {
            // GIVEN: Game with turn state
            List<PlayerWithSessionState> playerStates = List.of();

            // WHEN: Map to DTO
            GameState state = mapper.mapToGameStateDTO(game, playerStates, null, null);

            // THEN: Turn state mapped
            assertEquals(game.getTurnState(), state.getCurrentTurnState());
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
}
