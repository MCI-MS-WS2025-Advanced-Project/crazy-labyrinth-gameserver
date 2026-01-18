package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.*;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BoardSizeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for CommandMapper
 * Verifies correct mapping from presentation DTOs to application commands
 * Maps to test cases: UT-MAPPER-01 through UT-MAPPER-10
 */
@DisplayName("CommandMapper Tests")
class CommandMapperTest {

    private CommandMapper commandMapper;

    @BeforeEach
    void setUp() {
        commandMapper = new CommandMapper();
    }

    @Nested
    @DisplayName("ConnectCommand Mapping")
    class ConnectCommandMapping {

        /**
         * UT-MAPPER-01: Maps ConnectCommandDTO to ConnectCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-01: Maps ConnectCommandDTO correctly")
        void testMapConnectCommand() {
            // GIVEN: ConnectCommandDTO
            var dto = new ConnectCommandDTO("testUser", "token123");

            // WHEN: Mapping to command
            ConnectCommand command = commandMapper.toCommand(dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals("testUser", command.username());
            assertEquals("token123", command.identifierToken());
        }

        @Test
        @DisplayName("Maps ConnectCommandDTO with empty token")
        void testMapConnectCommandWithEmptyToken() {
            // GIVEN: ConnectCommandDTO with empty token
            var dto = new ConnectCommandDTO("testUser", "");

            // WHEN: Mapping to command
            ConnectCommand command = commandMapper.toCommand(dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals("testUser", command.username());
            assertEquals("", command.identifierToken());
        }
    }

    @Nested
    @DisplayName("StartGameCommand Mapping")
    class StartGameCommandMapping {

        /**
         * UT-MAPPER-02: Maps StartGameCommandDTO to StartGameCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-02: Maps StartGameCommandDTO correctly")
        void testMapStartGameCommand() {
            // GIVEN: StartGameCommandDTO
            var boardSizeDto = new BoardSizeDTO(7, 7);
            var dto = new StartGameCommandDTO(boardSizeDto, 20, 8, 600);
            String playerId = "player123";

            // WHEN: Mapping to command
            StartGameCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.adminPlayerId());
            assertNotNull(command.boardSize());
            assertEquals(7, command.boardSize().rows());
            assertEquals(7, command.boardSize().cols());
            assertEquals(20, command.treasureCardCount());
            assertEquals(8, command.totalBonusCount());
            assertEquals(600, command.gameDurationInSeconds());
        }

        @Test
        @DisplayName("Maps StartGameCommandDTO with different board sizes")
        void testMapStartGameCommandWithDifferentBoardSizes() {
            // GIVEN: StartGameCommandDTO with 5x5 board
            var boardSizeDto = new BoardSizeDTO(5, 5);
            var dto = new StartGameCommandDTO(boardSizeDto, 10, 4, 300);
            String playerId = "player123";

            // WHEN: Mapping to command
            StartGameCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct board size
            assertEquals(5, command.boardSize().rows());
            assertEquals(5, command.boardSize().cols());
        }
    }

    @Nested
    @DisplayName("ToggleAICommand Mapping")
    class ToggleAICommandMapping {

        /**
         * UT-MAPPER-03: Maps ToggleAICommandDTO to ToggleAICommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-03: Maps ToggleAICommandDTO correctly")
        void testMapToggleAICommand() {
            // GIVEN: ToggleAICommandDTO
            var dto = new ToggleAICommandDTO(true);
            String playerId = "player123";

            // WHEN: Mapping to command
            ToggleAICommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertTrue(command.enabled());
        }

        @Test
        @DisplayName("Maps ToggleAICommandDTO with disabled state")
        void testMapToggleAICommandDisabled() {
            // GIVEN: ToggleAICommandDTO with disabled
            var dto = new ToggleAICommandDTO(false);
            String playerId = "player123";

            // WHEN: Mapping to command
            ToggleAICommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertFalse(command.enabled());
        }
    }

    @Nested
    @DisplayName("PushTileCommand Mapping")
    class PushTileCommandMapping {

        /**
         * UT-MAPPER-04: Maps PushTileCommandDTO to PushTileCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-04: Maps PushTileCommandDTO correctly")
        void testMapPushTileCommand() {
            // GIVEN: PushTileCommandDTO
            var dto = new PushTileCommandDTO(1, Direction.RIGHT);
            String playerId = "player123";

            // WHEN: Mapping to command
            PushTileCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertEquals(1, command.rowOrColIndex());
            assertEquals(Direction.RIGHT, command.direction());
        }

        @Test
        @DisplayName("Maps PushTileCommandDTO with all directions")
        void testMapPushTileCommandAllDirections() {
            String playerId = "player123";

            // Test all directions
            for (Direction direction : Direction.values()) {
                var dto = new PushTileCommandDTO(3, direction);
                PushTileCommand command = commandMapper.toCommand(playerId, dto);
                assertEquals(direction, command.direction());
            }
        }
    }

    @Nested
    @DisplayName("MovePawnCommand Mapping")
    class MovePawnCommandMapping {

        /**
         * UT-MAPPER-05: Maps MovePawnCommandDTO to MovePawnCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-05: Maps MovePawnCommandDTO correctly")
        void testMapMovePawnCommand() {
            // GIVEN: MovePawnCommandDTO
            var coordinatesDto = new CoordinatesDTO(2, 3);
            var dto = new MovePawnCommandDTO(coordinatesDto);
            String playerId = "player123";

            // WHEN: Mapping to command
            MovePawnCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertNotNull(command.targetCoordinates());
            assertEquals(2, command.targetCoordinates().row());
            assertEquals(3, command.targetCoordinates().column());
        }

        @Test
        @DisplayName("Maps MovePawnCommandDTO with different coordinates")
        void testMapMovePawnCommandDifferentCoordinates() {
            // GIVEN: MovePawnCommandDTO with different coordinates
            var coordinatesDto = new CoordinatesDTO(0, 0);
            var dto = new MovePawnCommandDTO(coordinatesDto);
            String playerId = "player123";

            // WHEN: Mapping to command
            MovePawnCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct coordinates
            assertEquals(0, command.targetCoordinates().row());
            assertEquals(0, command.targetCoordinates().column());
        }
    }

    @Nested
    @DisplayName("UseBeamCommand Mapping")
    class UseBeamCommandMapping {

        /**
         * UT-MAPPER-06: Maps UseBeamCommandDTO to UseBeamCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-06: Maps UseBeamCommandDTO correctly")
        void testMapUseBeamCommand() {
            // GIVEN: UseBeamCommandDTO
            var coordinatesDto = new CoordinatesDTO(4, 5);
            var dto = new UseBeamCommandDTO(coordinatesDto);
            String playerId = "player123";

            // WHEN: Mapping to command
            UseBeamCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertNotNull(command.targetCoordinates());
            assertEquals(4, command.targetCoordinates().row());
            assertEquals(5, command.targetCoordinates().column());
        }
    }

    @Nested
    @DisplayName("UseSwapCommand Mapping")
    class UseSwapCommandMapping {

        /**
         * UT-MAPPER-07: Maps UseSwapCommandDTO to UseSwapCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-07: Maps UseSwapCommandDTO correctly")
        void testMapUseSwapCommand() {
            // GIVEN: UseSwapCommandDTO
            var dto = new UseSwapCommandDTO("targetPlayer456");
            String playerId = "player123";

            // WHEN: Mapping to command
            UseSwapCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertEquals("targetPlayer456", command.targetPlayerId());
        }
    }

    @Nested
    @DisplayName("UsePushFixedCommand Mapping")
    class UsePushFixedCommandMapping {

        /**
         * UT-MAPPER-08: Maps UsePushFixedCommandDTO to UsePushFixedCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-08: Maps UsePushFixedCommandDTO correctly")
        void testMapUsePushFixedCommand() {
            // GIVEN: UsePushFixedCommandDTO
            var dto = new UsePushFixedCommandDTO(0, Direction.DOWN);
            String playerId = "player123";

            // WHEN: Mapping to command
            UsePushFixedCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
            assertEquals(0, command.rowOrColIndex());
            assertEquals(Direction.DOWN, command.direction());
        }
    }

    @Nested
    @DisplayName("UsePushTwiceCommand Mapping")
    class UsePushTwiceCommandMapping {

        /**
         * UT-MAPPER-09: Maps UsePushTwiceCommandDTO to UsePushTwiceCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-09: Maps UsePushTwiceCommandDTO correctly")
        void testMapUsePushTwiceCommand() {
            // GIVEN: UsePushTwiceCommandDTO
            var dto = new UsePushTwiceCommandDTO();
            String playerId = "player123";

            // WHEN: Mapping to command
            UsePushTwiceCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
        }
    }

    @Nested
    @DisplayName("RotateTileCommand Mapping")
    class RotateTileCommandMapping {

        /**
         * UT-MAPPER-10: Maps RotateTileCommandDTO to RotateTileCommand correctly
         */
        @Test
        @DisplayName("UT-MAPPER-10: Maps RotateTileCommandDTO correctly")
        void testMapRotateTileCommand() {
            // GIVEN: RotateTileCommandDTO
            var dto = new RotateTileCommandDTO();
            String playerId = "player123";

            // WHEN: Mapping to command
            RotateTileCommand command = commandMapper.toCommand(playerId, dto);

            // THEN: Command has correct values
            assertNotNull(command);
            assertEquals(playerId, command.playerId());
        }
    }
}
