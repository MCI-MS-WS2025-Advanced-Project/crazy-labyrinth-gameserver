# Contributing Guide

Thank you for considering contributing to The Amazing Labyrinth game server! This guide will help you get started with contributing code, reporting issues, and improving documentation.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [Development Workflow](#development-workflow)
- [Code Standards](#code-standards)
- [Testing Guidelines](#testing-guidelines)
- [Submitting Changes](#submitting-changes)
- [Documentation](#documentation)
- [Architecture Guidelines](#architecture-guidelines)

## Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Focus on the problem, not the person
- Assume good intentions
- Help others learn and grow

## Getting Started

### Prerequisites

Before you begin, ensure you have:

- **Java 25** or higher
- **Maven 3.6+** (or use included wrapper)
- **Git** for version control
- **IDE** with Java support (IntelliJ IDEA, Eclipse, VS Code)
- Optional: **just** command runner

### Fork and Clone

1. Fork the repository on GitHub
2. Clone your fork locally:
   ```bash
   git clone https://github.com/MCI-MS-WS2025-Advanced-Project/crazy-labyrinth-gameserver.git
   cd crazy-labyrinth-gameserver
   ```
3. Add upstream remote:
   ```bash
   git remote add upstream https://github.com/MCI-MS-WS2025-Advanced-Project/crazy-labyrinth-gameserver.git
   ```

## Development Setup

### 1. Build the Project

```bash
./mvnw clean install
```

### 2. Run Tests

```bash
./mvnw test
```

### 3. Start the Server

```bash
./mvnw spring-boot:run
# or
just run
```

### 4. Verify Setup

```bash
# Test WebSocket connection
wscat -c ws://localhost:9000/game
```

### IDE Setup

#### IntelliJ IDEA

1. **Import Project**: File → Open → Select `pom.xml`
2. **Enable Annotation Processing**: 
   - Preferences → Build → Compiler → Annotation Processors
   - Check "Enable annotation processing"
3. **Code Style**:
   - Import Google Java Style from project settings
   - Preferences → Editor → Code Style → Java
   - Import Scheme → `google-java-format.xml` (if provided)
4. **Lombok Plugin**: Install if not already present

#### Eclipse

1. **Import**: File → Import → Maven → Existing Maven Projects
2. **Lombok**: Install from [projectlombok.org](https://projectlombok.org/)
3. **Format**: Import Google Java Style XML

#### VS Code

1. **Extensions**:
   - Java Extension Pack
   - Spring Boot Extension Pack
   - Lombok Annotations Support
2. **Settings**: Configure Java 25 path

## Development Workflow

### 1. Create a Branch

```bash
# Update main branch
git checkout main
git pull upstream main

# Create feature branch
git checkout -b feature/your-feature-name

# Or bugfix branch
git checkout -b fix/issue-description
```

**Branch Naming Conventions**:
- `feature/` - New features
- `fix/` - Bug fixes
- `refactor/` - Code refactoring
- `docs/` - Documentation changes
- `test/` - Test additions/fixes

### 2. Make Changes

- Write clean, readable code
- Follow existing patterns
- Add tests for new functionality
- Update documentation as needed

### 3. Commit Changes

```bash
git add .
git commit -m "Brief description of changes"
```

**Commit Message Format**:
```
[Type] Brief description (50 chars max)

Detailed explanation of what changed and why (if needed).
Can span multiple lines.

Fixes #123
```

**Types**:
- `[Feature]` - New feature
- `[Fix]` - Bug fix
- `[Refactor]` - Code restructuring
- `[Test]` - Test changes
- `[Docs]` - Documentation
- `[Style]` - Code formatting
- `[Chore]` - Maintenance tasks

**Example**:
```
[Feature] Add player reconnection timeout configuration

Allows operators to configure how long disconnected players
can reconnect before being removed from the game.

Fixes #45
```

### 4. Keep Branch Updated

```bash
# Fetch upstream changes
git fetch upstream

# Rebase on main
git rebase upstream/main

# Resolve conflicts if any
# Then continue
git rebase --continue
```

### 5. Push Changes

```bash
git push origin feature/your-feature-name
```

## Code Standards

### Java Code Style

This project uses **Google Java Format (AOSP style)** enforced by Spotless.

#### Check Formatting

```bash
./mvnw spotless:check
# or
just check
```

#### Apply Formatting

```bash
./mvnw spotless:apply
# or
just format
```

**Always run before committing!**

### Coding Conventions

#### Package Organization

```
mci.dibse.crazylabyrinth.gameserver
├── domain/              # Pure business logic
├── application/         # Use cases, services
├── infrastructure/      # Technical implementations
└── presentation/        # Web layer
```

#### Class Naming

- **Entities**: `Game`, `Player`, `Board`, `Tile`
- **Use Cases**: `*UseCase` (e.g., `StartPlayerTurnUseCase`)
- **Services**: `*Service` (e.g., `PathFindingService`)
- **Repositories**: `*Repository` or `*RepositoryPort`
- **DTOs**: `*DTO` (e.g., `ConnectCommandDTO`)
- **Events**: `*Event` (e.g., `PlayerMovedEvent`)
- **Commands**: `*Command` (e.g., `PushTileCommand`)
- **Mappers**: `*Mapper` (e.g., `CommandMapper`)

#### Method Naming

- **Predicates**: `is*`, `has*`, `can*`
  - `isValidMove()`, `hasWon()`, `canPush()`
- **Getters**: `get*` (or Lombok `@Getter`)
- **Actions**: Verb-based
  - `execute()`, `handle()`, `process()`
- **Factory methods**: `create*`, `build*`
- **Validation**: `validate*`, `check*`

#### Variable Naming

- **Descriptive names**: `currentPlayer` not `cp`
- **Constants**: `UPPER_SNAKE_CASE`
- **Private fields**: `camelCase` (no prefix)
- **Method parameters**: `camelCase`

### Documentation Standards

#### Javadoc

- **Classes**: Purpose and responsibilities
- **Public methods**: What they do (not how)
- **Complex logic**: Explain why, not what

**Example**:
```java
/**
 * Handles WebSocket connections for the game server.
 * 
 * <p>Manages session lifecycle, command parsing, and error handling.
 * Serves as the entry point for all client interactions.
 */
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {
    
    /**
     * Processes incoming text messages from WebSocket clients.
     * 
     * @param session the WebSocket session
     * @param message the received text message
     * @throws IOException if message processing fails
     */
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Implementation
    }
}
```

#### Avoid Over-Documentation

❌ Bad (obvious):
```java
/**
 * Gets the player ID.
 * @return the player ID
 */
public String getPlayerId() {
    return playerId;
}
```

✅ Good (adds value):
```java
/**
 * Returns the unique identifier assigned when the player joined.
 * Used for reconnection and session management.
 */
public String getPlayerId() {
    return playerId;
}
```

### Architectural Guidelines

#### Dependency Rules

- **Domain** has NO dependencies
- **Application** depends ONLY on Domain
- **Infrastructure** implements Domain/Application ports
- **Presentation** depends on Application

#### Use Case Pattern

Each use case should:
1. Have a single public `execute()` method
2. Take command/parameters as input
3. Coordinate domain operations
4. Publish events
5. Return results (if needed)

**Example**:
```java
@Service
public class ExecuteMovePawnUseCase {
    
    public void execute(MovePawnCommand command) {
        // 1. Validate
        // 2. Get domain objects
        // 3. Execute domain logic
        // 4. Persist changes
        // 5. Publish events
    }
}
```

#### Event Publishing

- **Domain events**: Published by aggregates
- **Application events**: Published by use cases
- **Immutable**: Use records for events

```java
// Domain event
public record PlayerMoved(
    String playerId,
    Coordinates from,
    Coordinates to
) implements DomainEvent {}

// Publish in domain
this.publishEvent(new PlayerMoved(playerId, oldPos, newPos));
```

## Testing Guidelines

### Test Coverage Requirements

- **Domain Layer**: 90%+ (critical business logic)
- **Application Layer**: 80%+
- **Presentation Layer**: 70%+
- **New Features**: Must include tests

### Test Structure

```java
@Test
void shouldPerformExpectedBehaviorWhenConditionMet() {
    // Given (Arrange)
    Game game = TestDataBuilder.createStartedGame();
    String playerId = game.getCurrentTurnPlayerId();
    
    // When (Act)
    game.movePawn(playerId, new Coordinates(1, 1));
    
    // Then (Assert)
    assertEquals(new Coordinates(1, 1), game.getPlayerPosition(playerId));
}
```

### Test Naming

Use descriptive names:
- `should[ExpectedBehavior]When[Condition]()`
- `shouldThrow[Exception]When[InvalidCondition]()`

### Use Test Helpers

```java
// Use TestDataBuilder
Game game = TestDataBuilder.createStartedGame();

// Not
Game game = new Game(...);
Board board = new Board(...);
// ... lots of setup
```

### Test One Thing

Each test should verify a single behavior:

❌ Bad:
```java
@Test
void testCompleteGameFlow() {
    game.pushTile(...);
    game.movePawn(...);
    game.collectTreasure(...);
    game.endGame();
}
```

✅ Good:
```java
@Test
void shouldAdvanceTurnAfterMovePawn() {
    String initialPlayer = game.getCurrentTurnPlayerId();
    game.movePawn(initialPlayer, target);
    assertNotEquals(initialPlayer, game.getCurrentTurnPlayerId());
}
```

### Running Tests

```bash
# All tests
./mvnw test

# Specific test
./mvnw test -Dtest=GameMoveValidationTest

# With coverage (if configured)
./mvnw clean test jacoco:report
```

## Submitting Changes

### Before Submitting

1. **Run tests**: `./mvnw test`
2. **Check formatting**: `just check` or `./mvnw spotless:check`
3. **Apply formatting**: `just format` or `./mvnw spotless:apply`
4. **Build successfully**: `./mvnw clean install`
5. **Update documentation**: If API or behavior changed
6. **Rebase on main**: `git rebase upstream/main`

### Create Pull Request

1. Push your branch to your fork
2. Go to original repository on GitHub
3. Click "New Pull Request"
4. Select your branch
5. Fill in PR template:

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Changes Made
- Added X
- Modified Y
- Fixed Z

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing performed

## Checklist
- [ ] Code follows project style guide
- [ ] Self-review completed
- [ ] Tests pass locally
- [ ] Documentation updated
- [ ] No new warnings

## Related Issues
Fixes #123
```

### PR Review Process

1. **Automated checks** run (CI/CD)
2. **Code review** by maintainers
3. **Feedback addressed** in additional commits
4. **Approval** from at least one maintainer
5. **Merge** into main branch

### Addressing Feedback

```bash
# Make requested changes
git add .
git commit -m "Address review feedback"
git push origin feature/your-feature-name
```

## Documentation

### Updating Documentation

When making changes that affect:

- **API**: Update `doc/gameserver-spec.yaml` and `docs/API.md`
- **Configuration**: Update `docs/CONFIGURATION.md`
- **Architecture**: Update `docs/ARCHITECTURE.md`
- **Usage**: Update `README.md`

### Documentation Style

- **Clear and concise**: Avoid jargon
- **Examples**: Provide code snippets
- **Up-to-date**: Reflect current implementation
- **Organized**: Use headings and lists
- **Tested**: Verify code examples work

## Issue Reporting

### Bug Reports

Include:

1. **Description**: What happened?
2. **Expected behavior**: What should happen?
3. **Steps to reproduce**: Detailed sequence
4. **Environment**:
   - OS
   - Java version
   - Server version
5. **Logs**: Relevant error messages
6. **Screenshots**: If applicable

### Feature Requests

Include:

1. **Problem**: What problem does this solve?
2. **Proposed solution**: How should it work?
3. **Alternatives**: Other approaches considered
4. **Use cases**: Real-world examples

## Release Process

(For maintainers)

1. Update version in `pom.xml`
2. Update CHANGELOG
3. Tag release: `git tag -a v1.0.0 -m "Release 1.0.0"`
4. Push tag: `git push upstream v1.0.0`
5. Create GitHub release
6. Build and publish artifacts

## Getting Help

- **Documentation**: Check `docs/` folder
- **Issues**: Search existing issues
- **Discussions**: Use GitHub Discussions
- **Contact**: Reach out to maintainers