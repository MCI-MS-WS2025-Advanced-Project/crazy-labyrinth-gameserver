# Testing Guide for Crazy Labyrinth Game Server

This document describes the testing setup for the game server and provides guidance on completing the test implementations.

## Test Structure

The test suite is organized into two main categories:

### 1. WebSocket Connection Tests
Located in `src/test/java/mci/dibse/crazylabyrinth/gameserver/websocket/`

#### GameWebSocketHandlerConnectionTest
Tests WebSocket lifecycle management:
- **Connection Establishment**: Tests for `afterConnectionEstablished()`
  - Single and multiple connections
  - Error handling during connection setup
  - Session registration verification
  
- **Connection Closure**: Tests for `afterConnectionClosed()`
  - Normal closure
  - Various close status codes (GOING_AWAY, SERVER_ERROR, etc.)
  - Error handling during closure
  
- **Transport Errors**: Tests for `handleTransportError()`
  - Error logging and handling
  - Null exception handling

#### GameWebSocketHandlerMessageTest
Tests message parsing and handling:
- Valid message parsing and delegation to command handler
- Invalid JSON error handling
- Empty payload handling
- Command handler exception handling

### 2. Command Business Logic Tests
Located in `src/test/java/mci/dibse/crazylabyrinth/gameserver/service/`

Each command has its own test class with three nested test categories:

#### Test Files Created:
1. **CommandHandlerConnectCommandTest** - CONNECT command
2. **CommandHandlerDisconnectCommandTest** - DISCONNECT command
3. **CommandHandlerStartGameCommandTest** - START_GAME command
4. **CommandHandlerPushTileCommandTest** - PUSH_TILE command
5. **CommandHandlerMovePawnCommandTest** - MOVE_PAWN command
6. **CommandHandlerToggleAICommandTest** - TOGGLE_AI command
7. **CommandHandlerUseBeamCommandTest** - USE_BEAM bonus
8. **CommandHandlerUseSwapCommandTest** - USE_SWAP bonus
9. **CommandHandlerUsePushFixedCommandTest** - USE_PUSH_FIXED bonus
10. **CommandHandlerUsePushTwiceCommandTest** - USE_PUSH_TWICE bonus

#### Test Organization Pattern:
Each command test class follows this structure:

```java
@Nested
@DisplayName("Success Cases")
class SuccessCases {
    // Tests for valid command execution
}

@Nested
@DisplayName("Error Cases")
class ErrorCases {
    // Tests for validation failures and error conditions
}

@Nested
@DisplayName("Edge Cases")
class EdgeCases {
    // Tests for boundary conditions and unusual scenarios
}
```

## Running Tests

### Run all tests:
```bash
./mvnw test
```

### Run specific test class:
```bash
./mvnw test -Dtest=GameWebSocketHandlerConnectionTest
```

### Run specific test method:
```bash
./mvnw test -Dtest=GameWebSocketHandlerConnectionTest#testAfterConnectionEstablished_Success
```

### Run with coverage:
```bash
./mvnw test jacoco:report
```

## Implementing Tests

The test files are created as **frameworks** with TODO comments indicating where to add assertions and mock configurations. Follow these steps to complete them:

### Step 1: Understand the Business Logic
Before implementing tests, ensure you understand:
- What the command should do
- What data it requires
- What validations are needed
- What events should be sent
- What state changes should occur

### Step 2: Configure Mocks
For each test, configure mock behaviors:
```java
// Example from CONNECT command
when(lobbyService.hasUsername("existingUser")).thenReturn(true);
```

### Step 3: Add Assertions
Verify expected outcomes:
```java
// Verify service calls
verify(lobbyService).addPlayer(any(PlayerInfo.class));
verify(messageService).sendToSession(eq(sessionId), any(ConnectAckEvent.class));

// Verify mock interactions
verify(sessionManager).associatePlayerWithSession(playerId, sessionId);
```

### Example: Implementing a Test

Here's a complete example for CONNECT command:

```java
@Test
@DisplayName("Should successfully handle valid CONNECT command with username and playerId")
void testHandleConnect_ValidCommand() {
    // Arrange
    String sessionId = "session-123";
    String username = "testPlayer";
    String playerId = "player-456";
    ConnectCommand command = new ConnectCommand(username, playerId);
    
    PlayerInfo expectedPlayer = new PlayerInfo(playerId, username, false);
    
    // Configure mocks
    when(lobbyService.hasUsername(username)).thenReturn(false);
    when(lobbyService.isFull()).thenReturn(false);

    // Act
    commandHandler.handleCommand(sessionId, command);

    // Assert
    verify(sessionManager).associatePlayerWithSession(playerId, sessionId);
    verify(lobbyService).addPlayer(argThat(player -> 
        player.getPlayerId().equals(playerId) && 
        player.getUsername().equals(username)
    ));
    verify(messageService).sendToSession(eq(sessionId), any(ConnectAckEvent.class));
    verify(messageService).broadcastToLobby(any(LobbyStateEvent.class));
}
```

## Test Dependencies

The following test dependencies are already configured in `pom.xml`:
- **JUnit 5** (Jupiter) - Test framework
- **Mockito** - Mocking framework
- **Spring Boot Test** - Spring testing utilities
- **AssertJ** (optional) - Fluent assertions

## Best Practices

1. **Isolation**: Each test should be independent and not rely on other tests
2. **Clear Names**: Use descriptive test method names that explain what is being tested
3. **AAA Pattern**: Structure tests with Arrange, Act, Assert sections
4. **One Assertion**: Each test should verify one specific behavior
5. **Mock Verification**: Always verify that expected service methods are called
6. **Edge Cases**: Don't forget to test boundary conditions and unusual inputs

## Test Coverage Goals

Aim for the following coverage:
- **Connection lifecycle**: 100% coverage (critical for stability)
- **Command validation**: 100% coverage (security and data integrity)
- **Business logic**: 80%+ coverage (main game flows)
- **Error handling**: 100% coverage (robustness)

## Adding New Tests

When adding new tests:
1. Follow the existing naming conventions
2. Use the nested class structure (Success/Error/Edge cases)
3. Add @DisplayName annotations for clarity
4. Document complex test scenarios with comments
5. Update this README if you add new test categories

## Common Testing Patterns

### Testing Error Responses
```java
ArgumentCaptor<ActionErrorEvent> eventCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
verify(messageService).sendToSession(eq(sessionId), eventCaptor.capture());

ActionErrorEvent errorEvent = eventCaptor.getValue();
assertEquals(ErrorCode.INVALID_USERNAME, errorEvent.getErrorCode());
```

### Testing Broadcast Messages
```java
ArgumentCaptor<Event> eventCaptor = ArgumentCaptor.forClass(Event.class);
verify(messageService).broadcastToAll(eventCaptor.capture());

assertTrue(eventCaptor.getValue() instanceof GameStateUpdateEvent);
```

### Testing State Changes
```java
verify(gameService).updatePlayerPosition(playerId, newCoordinates);
verify(gameService).advanceTurn();
```

## Troubleshooting

### Tests Not Found
- Ensure test files are in `src/test/java/` directory
- Check that test classes have `Test` suffix or appropriate annotations
- Run `./mvnw clean test` to refresh

### Mock Interactions Not Verified
- Ensure mocks are properly initialized with @Mock annotation
- Verify @ExtendWith(MockitoExtension.class) is present
- Check that you're verifying the correct mock instance

### Compilation Errors
- Ensure all required imports are present
- Check that command classes and events are properly defined
- Verify ObjectMapper configuration is correct

## Next Steps

1. Review the TODO comments in each test file
2. Implement the business logic in the service classes
3. Return to tests and complete the assertions
4. Run tests frequently during development
5. Aim for green tests before committing code

## Questions?

If you encounter issues or need clarification:
1. Check the Spring Boot testing documentation
2. Review Mockito documentation for advanced mocking
3. Look at similar existing tests for patterns
4. Consult the game specification document

