package mci.dibse.crazylabyrinth.gameserver.event;

import static org.junit.jupiter.api.Assertions.*;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerGameStats;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Unit tests for Event Structure
 * Tests that all events can be constructed and data accessed
 * Maps to test cases: UT-EVENT-01 through UT-EVENT-22
 * Requirements: S13.1.1 (Event Structure)
 */
@DisplayName("Event Structure Tests")
class EventStructureTest {

    @Nested
    @DisplayName("Domain Events")
    class DomainEventTests {

        @Test
        @DisplayName("UT-EVENT-01: GameStartedEvent structure")
        void testGameStartedEvent() {
            // WHEN: Create event
            GameStartedEvent event = new GameStartedEvent("game-1");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-02: GameFinishedEvent structure")
        void testGameFinishedEvent() {
            // WHEN: Create event
            GameFinishedEvent event = new GameFinishedEvent("game-1", "player-1");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getWinnerId());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-03: GameCancelledEvent structure")
        void testGameCancelledEvent() {
            // WHEN: Create event
            GameCancelledEvent event = new GameCancelledEvent("game-1", "Player disconnected");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-04: BoardShiftedEvent structure")
        void testBoardShiftedEvent() {
            // WHEN: Create event
            BoardShiftedEvent event = new BoardShiftedEvent("game-1", "player-1", 1, Direction.UP);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(Direction.UP, event.getDirection());
            assertEquals(1, event.getRowOrColIndex());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-05: PlayerMovedEvent structure")
        void testPlayerMovedEvent() {
            // WHEN: Create event
            Coordinates from = new Coordinates(0, 0);
            Coordinates to = new Coordinates(1, 1);
            PlayerMovedEvent event = new PlayerMovedEvent("game-1", "player-1", from, to);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(from, event.getFrom());
            assertEquals(to, event.getTo());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-06: TreasureCollectedEvent structure")
        void testTreasureCollectedEvent() {
            // WHEN: Create event
            Treasure treasure = new Treasure(5, "Treasure 5");
            TreasureCollectedEvent event = new TreasureCollectedEvent("game-1", "player-1", treasure);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(treasure, event.getTreasure());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-07: BonusCollectedEvent structure")
        void testBonusCollectedEvent() {
            // WHEN: Create event
            BonusCollectedEvent event = new BonusCollectedEvent("game-1", "player-1", BonusType.BEAM);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(BonusType.BEAM, event.getBonusType());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-08: BonusUsedEvent structure")
        void testBonusUsedEvent() {
            // WHEN: Create event
            BonusUsedEvent event = new BonusUsedEvent("game-1", "player-1", BonusType.SWAP);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(BonusType.SWAP, event.getBonusType());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-09: TurnAdvancedEvent structure")
        void testTurnAdvancedEvent() {
            // WHEN: Create event
            TurnAdvancedEvent event = new TurnAdvancedEvent("game-1", "player-1", "player-2");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-2", event.getCurrentPlayerId());
            assertTrue(event instanceof DomainEvent);
        }

        @Test
        @DisplayName("UT-EVENT-10: NextTreasureAssignedEvent structure")
        void testNextTreasureAssignedEvent() {
            // WHEN: Create event
            Treasure treasure = new Treasure(3, "Treasure 3");
            NextTreasureAssignedEvent event = new NextTreasureAssignedEvent("game-1", "player-1", treasure);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertEquals("player-1", event.getPlayerId());
            assertEquals(treasure, event.getNextTreasure());
            assertTrue(event instanceof DomainEvent);
        }
    }

    @Nested
    @DisplayName("Application Events")
    class ApplicationEventTests {

        @Test
        @DisplayName("UT-EVENT-11: GameStateChangedEvent structure")
        void testGameStateChangedEvent() {
            // WHEN: Create event
            GameStateChangedEvent event = new GameStateChangedEvent("game-1");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("game-1", event.getGameId());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-12: PlayerConnectedEvent structure")
        void testPlayerConnectedEvent() {
            // WHEN: Create event
            PlayerConnectedEvent event = new PlayerConnectedEvent("player-1", "token-123");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getNewPlayerId());
            assertEquals("token-123", event.getIdentifierToken());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-13: PlayerDisconnectedEvent structure")
        void testPlayerDisconnectedEvent() {
            // WHEN: Create event
            PlayerDisconnectedEvent event = new PlayerDisconnectedEvent("player-1");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getPlayerId());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-14: PlayerControlStrategyChangedEvent structure")
        void testPlayerControlStrategyChangedEvent() {
            // WHEN: Create event
            PlayerControlStrategyChangedEvent event = new PlayerControlStrategyChangedEvent(
                    "player-1", PlayerControlStrategy.AI);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getPlayerId());
            assertEquals(PlayerControlStrategy.AI, event.getNewStrategy());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-15: LobbyStateChangedEvent structure")
        void testLobbyStateChangedEvent() {
            // WHEN: Create event
            LobbyStateChangedEvent event = new LobbyStateChangedEvent(List.of());

            // THEN: Data accessible
            assertNotNull(event);
            assertNotNull(event.getPlayers());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-16: PlayerTurnStartedEvent structure")
        void testPlayerTurnStartedEvent() {
            // WHEN: Create event
            PlayerTurnStartedEvent event = new PlayerTurnStartedEvent(
                    "player-1", "Alice", null, 60);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getCurrentPlayerId());
            assertEquals("Alice", event.getCurrentPlayerName());
            assertEquals(60, event.getTurnTimeLimitSeconds());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-17: GameTimerExpiredEvent structure")
        void testGameTimerExpiredEvent() {
            // WHEN: Create event
            GameTimerExpiredEvent event = new GameTimerExpiredEvent();

            // THEN: Data accessible
            assertNotNull(event);
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-18: TurnTimerExpiredEvent structure")
        void testTurnTimerExpiredEvent() {
            // WHEN: Create event
            TurnTimerExpiredEvent event = new TurnTimerExpiredEvent("player-1");

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getPlayerId());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-19: GameOverNotificationEvent structure")
        void testGameOverNotificationEvent() {
            // WHEN: Create event
            PlayerGameStats stats = new PlayerGameStats();
            RankingEntry entry = new RankingEntry("player-1", 1, 100, stats);
            GameOverNotificationEvent event = new GameOverNotificationEvent(
                    "player-1", List.of(entry));

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getWinnerId());
            assertEquals(1, event.getRanking().size());
            assertTrue(event instanceof ApplicationEvent);
        }

        @Test
        @DisplayName("UT-EVENT-20: AchievementUnlockedEvent structure")
        void testAchievementUnlockedEvent() {
            // WHEN: Create event
            AchievementUnlockedEvent event = new AchievementUnlockedEvent(
                    "player-1", AchievementType.RUNNER);

            // THEN: Data accessible
            assertNotNull(event);
            assertEquals("player-1", event.getPlayerId());
            assertEquals(AchievementType.RUNNER, event.getAchievementType());
            assertTrue(event instanceof ApplicationEvent);
        }
    }

    @Nested
    @DisplayName("Event Inheritance")
    class EventInheritanceTests {

        @Test
        @DisplayName("UT-EVENT-21: All domain events extend DomainEvent")
        void testDomainEventInheritance() {
            // WHEN: Create various domain events
            DomainEvent[] events = {
                new GameStartedEvent("g1"),
                new GameFinishedEvent("g1", "p1"),
                new GameCancelledEvent("g1", "Reason"),
                new BoardShiftedEvent("g1", "p1", 1, Direction.UP),
                new PlayerMovedEvent("g1", "p1", new Coordinates(0,0), new Coordinates(1,1)),
                new TreasureCollectedEvent("g1", "p1", new Treasure(1, "T1")),
                new BonusCollectedEvent("g1", "p1", BonusType.BEAM),
                new BonusUsedEvent("g1", "p1", BonusType.BEAM),
                new TurnAdvancedEvent("g1", "p1", "p2"),
                new NextTreasureAssignedEvent("g1", "p1", new Treasure(2, "T2"))
            };

            // THEN: All are DomainEvent instances
            for (DomainEvent event : events) {
                assertNotNull(event);
                assertTrue(event instanceof DomainEvent);
            }
        }

        @Test
        @DisplayName("UT-EVENT-22: All application events extend ApplicationEvent")
        void testApplicationEventInheritance() {
            // WHEN: Create various application events
            PlayerGameStats stats = new PlayerGameStats();
            RankingEntry entry = new RankingEntry("p1", 1, 100, stats);

            ApplicationEvent[] events = {
                new GameStateChangedEvent("g1"),
                new PlayerConnectedEvent("p1", "token"),
                new PlayerDisconnectedEvent("p1"),
                new PlayerControlStrategyChangedEvent("p1", PlayerControlStrategy.AI),
                new LobbyStateChangedEvent(List.of()),
                new PlayerTurnStartedEvent("p1", "Alice", null, 60),
                new GameTimerExpiredEvent(),
                new TurnTimerExpiredEvent("p1"),
                new GameOverNotificationEvent("p1", List.of(entry)),
                new AchievementUnlockedEvent("p1", AchievementType.RUNNER)
            };

            // THEN: All are ApplicationEvent instances
            for (ApplicationEvent event : events) {
                assertNotNull(event);
                assertTrue(event instanceof ApplicationEvent);
            }
        }
    }
}
