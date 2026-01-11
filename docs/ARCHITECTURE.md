# Architecture Documentation

## Overview

The Amazing Labyrinth game server is built using **Hexagonal Architecture** (also known as Ports and Adapters), ensuring clear separation of concerns, testability, and maintainability. The architecture enforces strict dependency rules and enables the business logic to remain independent of technical implementation details.

## Architectural Principles

### 1. Hexagonal Architecture (Ports & Adapters)

The application is structured in concentric layers with dependencies pointing inward:

```
┌─────────────────────────────────────────────┐
│         Infrastructure Layer                │
│  (Adapters: WebSocket, Timers, Storage)    │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│         Presentation Layer                  │
│  (WebSocket Handler, DTOs, Mappers)        │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│         Application Layer                   │
│  (Use Cases, Commands, Facades, Ports)     │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│         Domain Layer                        │
│  (Entities, Value Objects, Domain Logic)   │
└─────────────────────────────────────────────┘
```

### 2. Domain-Driven Design (DDD)

- **Aggregates**: `Game` is the main aggregate root controlling all game state
- **Entities**: Rich domain models with behavior, not anemic data containers
- **Value Objects**: Immutable objects like `Coordinates`, `BoardSize`
- **Domain Events**: Published when significant domain occurrences happen
- **Domain Services**: Complex logic that doesn't belong to a single entity (e.g., `PathFindingService`)

### 3. CQRS-lite Pattern

Commands represent intent and encapsulate write operations:
- Commands are validated and mapped from DTOs
- Use cases execute commands and coordinate domain operations
- Events broadcast state changes to interested parties

### 4. Event-Driven Architecture

Two distinct event types:
- **Domain Events**: Published by domain entities when business rules are satisfied
- **Application Events**: Published by use cases for cross-cutting concerns

Event flow:
```
Domain → Domain Event → Application Event Handler → Application Event → Infrastructure
```

## Layer Responsibilities

### Domain Layer (`domain/`)

**Pure business logic with zero external dependencies.**

#### Components:
- **`model/`**: Aggregate roots, entities, value objects, enums
  - `Game`: Main aggregate root orchestrating game state
  - `Board`: Manages tile placement and shifting
  - `Player`: Player state and progress tracking
  - `Tile`: Individual board tile with connections
  
- **`service/`**: Domain services for complex operations
  - `PathFindingService`: BFS-based reachability calculation
  - `GameInitializationService`: Game setup orchestration
  
- **`event/`**: Domain events signaling state changes
  - `PlayerMoved`, `TreasureCollected`, `TurnAdvanced`, etc.
  
- **`repository/`**: Repository interfaces (ports)
  - `GameRepositoryPort`: Abstraction for game persistence
  
- **`exception/`**: Domain-specific exceptions
  - `GameException`: Base exception for business rule violations

**Key Principles**:
- No Spring annotations (except `@Service` on domain services)
- No external framework dependencies
- Pure Java business logic
- Domain events are immutable records

### Application Layer (`application/`)

**Orchestrates use cases and coordinates domain operations.**

#### Components:
- **`usecase/`**: One use case per business operation
  - Organized by concern: `game/`, `lobby/`, `player/`, `gameplay/`
  - Each use case is a single public `execute()` method
  
- **`command/`**: Command objects representing user intent
  - Immutable data structures
  - Validated at presentation layer
  
- **`facade/`**: Single entry point for presentation layer
  - `GameApplicationFacade`: Unified API for all use cases
  
- **`port/`**: Outbound port interfaces
  - `TimerServicePort`, `EventBroadcastPort`, etc.
  
- **`service/`**: Application-level services
  - `PlayerContextService`: Player state queries
  - `AIPlayerService`: AI player automation
  
- **`event/`**: Application events for infrastructure
  - `GameSnapshot`: Serializable game state for broadcasting
  
- **`mapper/`**: Domain ↔ Application mappings
  
- **`exception/`**: Application-level exceptions

**Key Principles**:
- Transaction boundaries
- Use case composition
- Port definitions
- Event publishing

### Presentation Layer (`presentation/`)

**WebSocket interface and protocol handling.**

#### Components:
- **`GameWebSocketHandler`**: Main WebSocket handler
  - Session lifecycle management
  - JSON parsing and validation
  - Error handling and response formatting
  
- **`dto/`**: Data Transfer Objects for wire format
  - `command/`: Inbound command DTOs
  - `event/`: Outbound event DTOs
  - `enums/`: Protocol-level enumerations
  
- **`mapper/`**: DTO ↔ Command/Model mappings
  - `CommandMapper`: DTO to command objects
  - `EventMapper`: Domain/Application models to DTOs
  - `SafeStringValidator`: Validator rejecting injection attacks
  - `@SafeString`: Custom Jakarta Validation annotation
- **`validation/`**: Custom input validation (Security)

  
- **`exception/`**: Presentation-level exceptions

**Key Principles**:
- Protocol version handling
- Input validation (Jakarta Validation)
- Session management
- Error code mapping

### Infrastructure Layer (`infrastructure/`)

**Technical implementations and external integrations.**

#### Components:
- **`adapter/`**: Implements domain/application ports
  - `InMemoryGameRepositoryAdapter`: Game state storage
  - `InMemoryTimerServiceAdapter`: Turn timer management
  - `WebSocketBroadcastAdapter`: Event broadcasting via WebSocket
  
- **`config/`**: Spring configuration
  - `WebSocketConfig`: WebSocket endpoint setup
  - Bean definitions and dependency wiring
  
- **`connection/`**: Connection lifecycle management
  - `WebSocketConnectionManager`: Session ↔ Player mapping
  - `ConnectionTimeoutService`: Timeout enforcement
  - `PlayerIdentifierService`: Player identity management
  
- **`management/`**: Management server integration
  - `ManagementServerClient`: Registration and heartbeat
  - `ManagementServerConfig`: Management server settings
  
- **`mapper/`**: Infrastructure-specific mappings

**Key Principles**:
- Implements inbound/outbound ports
- Technology-specific concerns
- External service integration
- Configuration management

## Key Architectural Patterns

### 1. Use Case Pattern

Each business operation is encapsulated in a dedicated use case class:

```java
@Service
public class StartPlayerTurnUseCase {
    public void execute(String playerId) {
        // 1. Retrieve state
        // 2. Execute domain logic
        // 3. Persist changes
        // 4. Publish events
        // 5. Trigger side effects (AI, timers)
    }
}
```

**Benefits**:
- Single Responsibility Principle
- Easy to test in isolation
- Clear transaction boundaries
- Explicit dependencies

### 2. Facade Pattern

`GameApplicationFacade` provides a single, stable entry point:

```java
@Component
public class GameApplicationFacade {
    public ConnectResponse connect(ConnectCommand command) { }
    public void startGame(StartGameCommand command) { }
    public void pushTile(PushTileCommand command) { }
    // ... all use cases
}
```

**Benefits**:
- Stable API for presentation layer
- Easy to version
- Simplifies testing
- Clear application boundary

### 3. Repository Pattern

Domain defines the interface, infrastructure provides implementation:

```java
// Domain port
public interface GameRepositoryPort {
    Game getGame();
    void saveGame(Game game);
}

// Infrastructure adapter
@Component
public class InMemoryGameRepositoryAdapter implements GameRepositoryPort {
    // Implementation details
}
```

**Benefits**:
- Domain independence
- Swappable implementations
- Easy mocking for tests

### 4. Event Sourcing (Lite)

Domain entities publish events for state changes:

```java
public class Game {
    public void movePawn(String playerId, Coordinates target) {
        // Business logic
        publishEvent(new PlayerMoved(playerId, oldPos, target));
    }
}
```

**Benefits**:
- Audit trail
- Loose coupling
- Reactive side effects
- Event-driven integrations

### 5. Command Pattern

User actions are represented as command objects:

```java
public record PushTileCommand(
    String playerId,
    int rowOrColIndex,
    Direction direction
) implements Command { }
```

**Benefits**:
- Type safety
- Immutability
- Easy serialization
- Clear intent

## Dependency Flow

### Strict Dependency Rules

```
Infrastructure → Application → Domain
Presentation → Application → Domain
```

- Domain has NO dependencies (except domain services)
- Application depends ONLY on Domain
- Presentation depends on Application (via Facade)
- Infrastructure implements ports from Domain/Application

### Dependency Inversion

Ports (interfaces) are defined by inner layers, implemented by outer layers:

```
Domain defines → GameRepositoryPort
Infrastructure implements → InMemoryGameRepositoryAdapter

Application defines → TimerServicePort  
Infrastructure implements → InMemoryTimerServiceAdapter
```

## State Management

### Game State

- **Single Source of Truth**: `Game` aggregate in repository
- **In-Memory**: Current implementation uses in-memory storage
- **Concurrent Access**: Repository provides synchronized access
- **State Transitions**: Managed by domain logic

### Session State

- **Connection Manager**: Maps WebSocket sessions to player IDs
- **Player Context**: Tracks connection status and AI control
- **Timeout Management**: Enforces connection and turn timeouts

### Timer State

- **Turn Timers**: Scheduled tasks for turn timeout
- **Connection Timers**: Authentication and reconnection windows
- **Heartbeat**: Management server health checks

## Event Architecture

### Event Flow

```
1. Domain Action
   ↓
2. Domain Event (PlayerMoved)
   ↓
3. Application Event Handler (Domain Event Subscriber)
   ↓
4. Application Event (GameSnapshot)
   ↓
5. Infrastructure Event Handler (Application Event Subscriber)
   ↓
6. WebSocket Broadcast
```

### Event Types

**Domain Events** (records):
- Immutable
- Business-focused
- Published by aggregates
- Handled within application layer

**Application Events** (records):
- Include full state snapshots
- Broadcast-ready
- Handled by infrastructure
- Converted to DTOs for wire protocol

### Event Handling

Spring's `ApplicationEventPublisher` is used for both event types:
- Domain events trigger application logic
- Application events trigger infrastructure side effects

## Testing Strategy

### Domain Layer
- Pure unit tests
- No mocking required (except domain services)
- Test business rules exhaustively

### Application Layer
- Mock domain repositories and ports
- Test use case orchestration
- Verify event publishing

### Presentation Layer
- Mock application facade
- Test WebSocket protocol handling
- Verify DTO mapping

### Infrastructure Layer
- Integration tests for adapters
- Test Spring configuration
- Verify external integrations

## Design Decisions

### Why Hexagonal Architecture?

1. **Testability**: Core logic testable without infrastructure
2. **Flexibility**: Easy to swap implementations (in-memory → database)
3. **Maintainability**: Clear boundaries and responsibilities
4. **Independence**: Business logic free from framework coupling

### Why Domain-Driven Design?

1. **Rich Models**: Business logic in domain entities, not services
2. **Ubiquitous Language**: Code reflects game terminology
3. **Encapsulation**: Invariants enforced by aggregates
4. **Events**: State changes are explicit and observable

### Why CQRS-lite?

1. **Clarity**: Commands vs Queries distinction
2. **Validation**: Commands validated before execution
3. **Audit**: Commands represent user intent
4. **Type Safety**: Compile-time verification of operations

### Why In-Memory Storage?

Current implementation uses in-memory storage for simplicity:
- Single game instance per server
- Fast state access
- No persistence overhead
- Easy to extend to database later (via repository pattern)

## Extension Points

### Adding New Features

1. **New Command**: Create command record → Add use case → Wire to facade
2. **New Domain Logic**: Add to aggregate → Publish domain event
3. **New Infrastructure**: Implement port interface → Configure Spring bean
4. **New Protocol Message**: Add DTO → Update mapper → Handle in WebSocketHandler

### Migration Paths

**To Persistent Storage**:
1. Implement `GameRepositoryPort` with database adapter
2. Configure Spring to use new implementation
3. No domain/application changes required

**To Multiple Game Instances**:
1. Add game ID to commands
2. Update repository to manage multiple games
3. Update WebSocket handler for game routing

**To Microservices**:
1. Split use cases into services
2. Replace in-process events with message queue
3. Add REST API for command handling

## Performance Considerations

### Current Optimizations

- In-memory state for fast access
- Event-driven for non-blocking operations
- Timer service for async scheduling
- Connection pooling handled by Spring WebSocket

### Scalability Notes

Current architecture supports:
- 4 players per game
- ~30 second turns
- Real-time state synchronization
- AI player computation

For horizontal scaling, consider:
- Sticky sessions or shared state
- Distributed event bus
- Database-backed persistence

## Security Considerations

### Current Implementation

- Connection timeout enforcement
- Player identity via tokens
- Session management
- Input validation

### Production Enhancements

- Add authentication/authorization
- Encrypt WebSocket connections (WSS)
- Rate limiting
- Input sanitization
- Secure token generation

## Monitoring & Observability

### Management Server Integration

- Auto-registration on startup
- Heartbeat mechanism
- Server metadata broadcast
- Optional external monitoring

### Logging

- SLF4J with Logback
- Configurable log levels
- Structured logging for events
- Error tracking with stack traces

## Further Reading

- [Clean Architecture (Robert C. Martin)](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)
- [Domain-Driven Design (Eric Evans)](https://www.domainlanguage.com/ddd/)
- [Spring WebSocket Documentation](https://docs.spring.io/spring-framework/reference/web/websocket.html)

