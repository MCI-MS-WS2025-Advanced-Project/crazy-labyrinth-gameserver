# Testing Guide

This document describes the testing strategy, conventions, and best practices for The Amazing Labyrinth game server.

## Testing Philosophy

The project follows a **test pyramid** approach with emphasis on:
1. **Unit Tests**: Fast, isolated tests for business logic
2. **Integration Tests**: Component interaction verification
3. **End-to-End Tests**: Full system behavior validation

Tests are organized to mirror the hexagonal architecture, ensuring each layer is tested appropriately.

## Test Structure

```
src/test/java/mci/dibse/crazylabyrinth/gameserver/
├── domain/              # Domain layer tests
│   ├── model/           # Entity and aggregate tests
│   ├── service/         # Domain service tests
│   └── factory/         # Factory tests
├── application/         # Application layer tests
│   └── usecase/         # Use case tests
├── presentation/        # Presentation layer tests
├── infrastructure/      # Infrastructure tests
│   └── adapter/         # Adapter implementation tests
├── event/               # Event structure tests
├── TestDataBuilder.java # Test data factory
├── MockRepositoryHelper.java
├── EventVerificationHelper.java
└── WebSocketTestHelper.java
```

## Running Tests

### Run All Tests
```bash
./mvnw test
# or
just test
```

### Run Specific Test Class
```bash
./mvnw test -Dtest=GameMoveValidationTest
```

### Run Tests with Coverage (if configured)
```bash
./mvnw clean test jacoco:report
```

### Run Tests in IDE
- IntelliJ IDEA: Right-click test class/method → Run
- All major IDEs support JUnit 5

## Test Frameworks & Libraries

### Core Testing Stack
- **JUnit 5**: Test framework
- **Mockito**: Mocking framework
- **AssertJ**: Fluent assertions (via Spring Boot)
- **Spring Boot Test**: Integration test support

### Dependencies
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
```

## Testing Strategy by Layer

### Domain Layer Testing

**Goal**: Verify business rules without any framework dependencies.

#### Characteristics
- Pure unit tests
- No mocking needed (except domain services)
- Fast execution
- Test all edge cases and business rules

#### Example: Entity Testing

```java
@Test
void shouldMovePawnToValidPosition() {
    // Given
    Game game = TestDataBuilder.createStartedGame();
    String playerId = game.getCurrentTurnPlayerId();
    Coordinates validTarget = new Coordinates(1, 1);
    
    // When
    game.movePawn(playerId, validTarget);
    
    // Then
    assertEquals(validTarget, game.getPlayerPosition(playerId));
}

@Test
void shouldThrowExceptionWhenMovingToUnreachablePosition() {
    // Given
    Game game = TestDataBuilder.createStartedGame();
    String playerId = game.getCurrentTurnPlayerId();
    Coordinates unreachable = new Coordinates(6, 6);
    
    // When & Then
    assertThrows(GameException.class, () -> 
        game.movePawn(playerId, unreachable)
    );
}
```

#### Domain Test Examples

**`GameMoveValidationTest.java`**: 
- Tests pathfinding and move validation
- Verifies reachability calculations
- Tests blocked paths and obstacles

**`BoardTest.java`**:
- Tests tile shifting mechanics
- Validates push operations
- Tests board construction

**`PathFindingServiceTest.java`**:
- BFS pathfinding algorithm tests
- Path validation
- Edge case handling

### Application Layer Testing

**Goal**: Verify use case orchestration and workflow.

#### Characteristics
- Mock repositories and ports
- Test coordination logic
- Verify event publishing
- Test transaction boundaries

#### Example: Use Case Testing

```java
@Test
void shouldExecutePlayerTurnAndPublishEvents() {
    // Given
    GameRepositoryPort gameRepository = mock(GameRepositoryPort.class);
    TimerServicePort timerService = mock(TimerServicePort.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    
    Game game = TestDataBuilder.createStartedGame();
    String playerId = game.getCurrentTurnPlayerId();
    
    when(gameRepository.getGame()).thenReturn(game);
    
    StartPlayerTurnUseCase useCase = new StartPlayerTurnUseCase(
        gameRepository, timerService, aiService, playerContext, eventPublisher
    );
    
    // When
    useCase.execute(playerId);
    
    // Then
    verify(timerService).startTurnTimer(playerId);
    verify(eventPublisher).publish(any(GameSnapshot.class));
}
```

#### Application Test Examples

**`ReconnectPlayerGameUseCaseTest.java`**:
- Tests reconnection logic
- Verifies session restoration
- Tests token validation

### Presentation Layer Testing

**Goal**: Verify WebSocket protocol handling and DTO mapping.

#### Characteristics
- Mock application facade
- Test JSON serialization/deserialization
- Verify validation rules
- Test error handling

#### Example: WebSocket Handler Testing

```java
@Test
void shouldHandleValidConnectCommand() throws Exception {
    // Given
    WebSocketSession session = mock(WebSocketSession.class);
    when(session.getId()).thenReturn("session-123");
    
    String connectJson = """
        {
            "type": "CONNECT",
            "username": "TestPlayer"
        }
        """;
    
    // When
    handler.handleTextMessage(session, new TextMessage(connectJson));
    
    // Then
    verify(facade).connect(any(ConnectCommand.class));
}
```

#### Presentation Test Examples

**`GameWebSocketHandlerTest.java`**:
- Command parsing
- Validation error handling
- Session management

### Infrastructure Layer Testing

**Goal**: Verify adapter implementations and external integrations.

#### Characteristics
- Test actual implementations
- May use Spring context
- Test side effects
- Integration tests

#### Example: Repository Testing

```java
@Test
void shouldStoreAndRetrieveGame() {
    // Given
    InMemoryGameRepositoryAdapter repository = new InMemoryGameRepositoryAdapter();
    Game game = TestDataBuilder.createStartedGame();
    
    // When
    repository.saveGame(game);
    Game retrieved = repository.getGame();
    
    // Then
    assertNotNull(retrieved);
    assertEquals(game.getId(), retrieved.getId());
}
```

### Event Structure Testing

**Goal**: Ensure event consistency and proper inheritance.

#### Characteristics
- Test event hierarchy
- Verify immutability
- Test serialization

#### Example: Event Testing

```java
@Test
void domainEventsShouldBeImmutable() {
    PlayerMoved event = new PlayerMoved(
        "player1", 
        new Coordinates(0, 0), 
        new Coordinates(1, 1)
    );
    
    // Events are records, immutable by design
    assertNotNull(event.playerId());
    assertNotNull(event.from());
    assertNotNull(event.to());
}
```

## Test Helpers & Utilities

### TestDataBuilder

Central factory for creating test fixtures:

```java
public class TestDataBuilder {
    public static Game createStartedGame() {
        // Creates a fully initialized game ready for testing
    }
    
    public static Game createGameWithCustomBoard(int rows, int cols) {
        // Creates game with specific board size
    }
    
    public static Player createPlayer(String name, PlayerColor color) {
        // Creates test player
    }
    
    public static Board createSimpleBoard() {
        // Creates minimal test board
    }
}
```

**Usage**: Use for consistent test data across all tests.

### MockRepositoryHelper

Helper for creating pre-configured repository mocks:

```java
public class MockRepositoryHelper {
    public static GameRepositoryPort createMockWithGame(Game game) {
        GameRepositoryPort mock = mock(GameRepositoryPort.class);
        when(mock.getGame()).thenReturn(game);
        return mock;
    }
}
```

### EventVerificationHelper

Helper for verifying event publishing:

```java
public class EventVerificationHelper {
    public static void verifyEventPublished(
        ApplicationEventPublisher publisher, 
        Class<?> eventType
    ) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, atLeastOnce()).publish(captor.capture());
        
        boolean found = captor.getAllValues().stream()
            .anyMatch(e -> eventType.isInstance(e));
        
        assertTrue(found, "Expected event " + eventType + " was not published");
    }
}
```

### WebSocketTestHelper

Helper for WebSocket testing scenarios:

```java
public class WebSocketTestHelper {
    public static WebSocketSession createMockSession(String sessionId) {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(sessionId);
        when(session.isOpen()).thenReturn(true);
        return session;
    }
    
    public static TextMessage createCommandMessage(String type, Object payload) {
        // Creates properly formatted WebSocket message
    }
}
```

## Testing Best Practices

### 1. Test Naming Conventions

Use descriptive names following the pattern:
```java
@Test
void should[ExpectedBehavior]When[StateOrCondition]()
```

Examples:
```java
void shouldMovePawnWhenTargetIsReachable()
void shouldThrowExceptionWhenPushingIntoLastPushedRow()
void shouldPublishTurnAdvancedEventWhenTurnCompletes()
```

### 2. Arrange-Act-Assert Pattern

Structure tests clearly:
```java
@Test
void shouldProcessValidCommand() {
    // Arrange (Given)
    Game game = TestDataBuilder.createStartedGame();
    String playerId = game.getCurrentTurnPlayerId();
    
    // Act (When)
    game.executeAction(playerId, action);
    
    // Assert (Then)
    assertEquals(expectedState, game.getState());
}
```

### 3. Test One Thing at a Time

Each test should verify a single behavior:

❌ Bad:
```java
@Test
void testGameFlow() {
    game.pushTile(...);
    game.movePawn(...);
    game.collectTreasure(...);
    // Testing too much
}
```

✅ Good:
```java
@Test
void shouldPushTileSuccessfully() {
    // Only tests tile pushing
}

@Test
void shouldMovePawnAfterPush() {
    // Only tests pawn movement
}
```

### 4. Use Test Fixtures Wisely

Create reusable test data:
```java
class GameTest {
    private Game game;
    
    @BeforeEach
    void setUp() {
        game = TestDataBuilder.createStartedGame();
    }
    
    @Test
    void test1() {
        // Use game
    }
    
    @Test
    void test2() {
        // Use game
    }
}
```

### 5. Test Edge Cases and Boundaries

Always test:
- Null inputs
- Empty collections
- Boundary values (min/max)
- Invalid states
- Concurrent scenarios (if applicable)

Example:
```java
@Test
void shouldHandleNullPlayerId() {
    assertThrows(IllegalArgumentException.class, () -> 
        game.movePawn(null, coordinates)
    );
}

@Test
void shouldHandleBoardBoundaries() {
    Coordinates outOfBounds = new Coordinates(-1, -1);
    assertThrows(GameException.class, () -> 
        game.movePawn(playerId, outOfBounds)
    );
}
```

### 6. Mock Sparingly in Domain Tests

Domain tests should test real objects:

❌ Bad:
```java
@Test
void testDomainLogic() {
    Player player = mock(Player.class);  // Don't mock domain entities
    when(player.getName()).thenReturn("Test");
}
```

✅ Good:
```java
@Test
void testDomainLogic() {
    Player player = new Player("Test", PlayerColor.RED);  // Use real objects
}
```

### 7. Use Meaningful Assertions

Provide context in assertions:
```java
// Good
assertEquals(
    expectedPosition, 
    actualPosition, 
    "Player should be at start position after game initialization"
);

// Better with AssertJ
assertThat(actualPosition)
    .as("Player position after initialization")
    .isEqualTo(expectedPosition);
```

### 8. Test Error Cases

Don't just test happy paths:
```java
@Test
void shouldRejectPushWhenNotYourTurn() {
    String otherPlayer = "not-current-player";
    
    assertThrows(GameException.class, () -> 
        game.pushTile(otherPlayer, 0, Direction.DOWN)
    );
}
```

## Test Coverage Goals

### Recommended Coverage Levels

- **Domain Layer**: 90%+ (critical business logic)
- **Application Layer**: 80%+ (use case orchestration)
- **Presentation Layer**: 70%+ (protocol handling)
- **Infrastructure Layer**: 60%+ (adapters, config)

**Note**: Coverage is a metric, not a goal. Focus on meaningful tests over percentage.

### Critical Areas Requiring High Coverage

1. Game rules and validation
2. Board mechanics (shifting, pathfinding)
3. Turn management
4. Event publishing
5. Error handling

## Common Testing Patterns

### Testing Domain Events

```java
@Test
void shouldPublishPlayerMovedEvent() {
    List<DomainEvent> events = new ArrayList<>();
    game.registerEventHandler(events::add);
    
    game.movePawn(playerId, target);
    
    assertTrue(events.stream()
        .anyMatch(e -> e instanceof PlayerMoved)
    );
}
```

### Testing State Transitions

```java
@Test
void shouldTransitionFromPushToMoveState() {
    assertEquals(TurnState.WAITING_FOR_PUSH, game.getTurnState());
    
    game.pushTile(playerId, 0, Direction.DOWN);
    
    assertEquals(TurnState.WAITING_FOR_MOVE, game.getTurnState());
}
```

### Testing Validation Logic

```java
@ParameterizedTest
@ValueSource(ints = {0, 2, 4, 6})
void shouldAllowPushingIntoEvenRows(int row) {
    assertDoesNotThrow(() -> 
        game.pushTile(playerId, row, Direction.RIGHT)
    );
}

@ParameterizedTest
@ValueSource(ints = {1, 3, 5})
void shouldRejectPushingIntoOddRows(int row) {
    assertThrows(GameException.class, () -> 
        game.pushTile(playerId, row, Direction.RIGHT)
    );
}
```

### Testing Async Operations

```java
@Test
void shouldHandleTimerExpiration() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    
    timerService.startTurnTimer(playerId);
    timerService.onTimeout(() -> latch.countDown());
    
    assertTrue(latch.await(5, TimeUnit.SECONDS));
}
```

## Debugging Tests

### Enable Test Logging

In `application-test.properties`:
```properties
logging.level.mci.dibse.crazylabyrinth=DEBUG
```

### Run Single Test with Debug Logging

```bash
./mvnw test -Dtest=MyTest -Dlogging.level.root=DEBUG
```

### Use IntelliJ Debug Mode

1. Set breakpoints in test code
2. Right-click test → Debug
3. Step through execution

### Print Game State

```java
@Test
void debugTest() {
    System.out.println("Game state: " + game);
    System.out.println("Board: " + game.getBoard());
    // ... test logic
}
```

## Continuous Integration

### GitHub Actions Example

```yaml
name: Test

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '25'
      - run: ./mvnw test
```

### Pre-commit Hook

Create `.git/hooks/pre-commit`:
```bash
#!/bin/bash
./mvnw test
if [ $? -ne 0 ]; then
    echo "Tests failed. Commit aborted."
    exit 1
fi
```

## Test Maintenance

### When to Update Tests

- After changing business rules
- When fixing bugs (add regression test)
- When refactoring (ensure tests still pass)
- When API changes

### Refactoring Tests

- Extract common setup to `@BeforeEach`
- Use `TestDataBuilder` for fixtures
- Group related tests in nested classes
- Remove duplicate test logic

### Dealing with Flaky Tests

1. Identify non-deterministic behavior
2. Add appropriate waits/timeouts
3. Fix race conditions
4. Use proper mocking

## Performance Testing

While not included by default, consider:

- **Load Testing**: Simulate multiple concurrent games
- **Stress Testing**: Push system limits
- **Benchmark Tests**: Measure critical operations

### Example Load Test Concept

```java
@Test
void shouldHandle100ConcurrentPlayers() {
    ExecutorService executor = Executors.newFixedThreadPool(100);
    List<Future<?>> futures = new ArrayList<>();
    
    for (int i = 0; i < 100; i++) {
        futures.add(executor.submit(() -> {
            // Simulate player actions
        }));
    }
    
    // Wait for all and verify no exceptions
}
```

## Further Reading

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html)
- [Test-Driven Development (Kent Beck)](https://www.oreilly.com/library/view/test-driven-development/0321146530/)
- [Growing Object-Oriented Software, Guided by Tests](https://www.oreilly.com/library/view/growing-object-oriented-software/9780321574442/)

