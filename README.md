# The Amazing Labyrinth - Game Server

A real-time multiplayer game server implementation of "The Amazing Labyrinth" board game using WebSocket communication. Built with Spring Boot and following Clean Architecture principles.

## 📋 Overview

This game server manages multiplayer game sessions of The Amazing Labyrinth, handling lobby management, game state synchronization, turn-based gameplay, AI players, bonus mechanics, and achievements. All communication happens over a single WebSocket connection using a type-discriminated message protocol.

## 🚀 Quick Start

### Prerequisites

- **Java 25** or higher
- **Maven 3.6+** (wrapper included)
- Optional: [just](https://github.com/casey/just) command runner

### Running the Server

Using Maven wrapper:
```bash
./mvnw spring-boot:run
```

Using just (recommended):
```bash
just run
```

The server will start on `ws://localhost:9000/game` by default.

### Building

```bash
# With Maven
./mvnw clean install

# With just
just build
```

### Testing

```bash
# Run all tests
./mvnw test

# With just
just test
```

### Code Quality

This project uses Spotless with Google Java Format (AOSP style):

```bash
# Check formatting
just check

# Apply formatting
just format
```

## 🎮 Game Features

- **Lobby System**: Up to 4 players per game with admin controls
- **Real-time Gameplay**: Turn-based with configurable time limits
- **AI Players**: Toggle AI control for any player during the game
- **Bonus Items**: Special abilities (Beam, Swap, Push Fixed, Push Twice)
- **Achievements**: Track player accomplishments (Runner, Pusher)
- **Reconnection**: Players can reconnect during active games
- **Configurable Board**: Flexible board sizes and treasure counts
- **Management Integration**: Optional registration with management server

## ⚙️ Configuration

Configuration is managed via `application.properties`. Key settings:

### Server Configuration
```properties
game.server.websocket.port=9000
game.server.websocket.endpoint=/game
game.server.websocket.allowed-origins=*
```

### Game Settings
```properties
game.lobby.max-players=4
game.player-timeout.seconds=30
```

### AI Player Settings
```properties
game.ai.push-delay-ms=1000
game.ai.move-delay-ms=2000
```

### Connection Management
```properties
game.connection.auth-timeout.seconds=10
game.connection.reconnect-timeout.seconds=30
```

### Management Server Integration (Optional)
```properties
management.server.url=https://mgmt.dvl.spalx.dev
management.server.auto-register=true
management.server.name=Group 05 | LOCAL
management.server.heartbeat.interval.seconds=5
management.server.request.timeout.milliseconds=5000
management.server.uri=
management.server.use-public-ip=false
```

See [Configuration Guide](docs/CONFIGURATION.md) for detailed options.

## 🏗️ Architecture

This project follows **Hexagonal Architecture** (Ports and Adapters) with clear separation of concerns:

```
├── domain/          # Core business logic (entities, services, events)
├── application/     # Use cases, commands, application services
├── infrastructure/  # External adapters (persistence, timers, connections)
└── presentation/    # WebSocket handler, DTOs, mappers
```

Key architectural decisions:
- **Domain-Driven Design**: Rich domain models with business logic
- **Event-Driven**: Domain and application events for decoupling
- **CQRS-lite**: Command objects for write operations
- **Dependency Inversion**: Domain defines ports, infrastructure implements

See [Architecture Documentation](docs/ARCHITECTURE.md) for detailed design decisions.

## 📡 API Protocol

The server implements a WebSocket-based API with JSON messages. All messages use a `type` field as discriminator.

### Client → Server (Commands)
- `CONNECT` - Join lobby or reconnect
- `START_GAME` - Admin starts the game
- `ROTATE_TILE` - Rotate spare tile
- `PUSH_TILE` - Push tile into board
- `MOVE_PAWN` - Move player pawn
- `USE_*` - Activate bonus abilities
- `TOGGLE_AI` - Enable/disable AI control

### Server → Client (Events)
- `SERVER_INFO` - Server metadata on connection
- `CONNECT_ACK` - Connection confirmation with player ID
- `LOBBY_STATE` - Player list updates
- `GAME_STARTED` - Game initialization
- `GAME_STATE_UPDATE` - Full state synchronization
- `NEXT_TREASURE` - Target assignment
- `ACTION_ERROR` - Command failures
- `GAME_OVER` - Final results

Full API specification: [gameserver-spec.yaml](docs/messaging-spec.yaml) (AsyncAPI 2.6.0)

## 🧪 Testing

The project includes comprehensive test coverage:

- **Unit Tests**: Domain logic, services, use cases
- **Integration Tests**: WebSocket handlers, repositories
- **Event Structure Tests**: Verify event consistency

See [Testing Guide](docs/TESTING.md) for testing strategies and examples.

## 📦 Project Structure

```
crazy-labyrinth-gameserver/
├── doc/                       # API specifications
├── docs/                      # Additional documentation
├── src/
│   ├── main/
│   │   ├── java/.../gameserver/
│   │   │   ├── application/   # Use cases, commands, facades
│   │   │   ├── domain/        # Core business logic
│   │   │   ├── infrastructure/# External adapters
│   │   │   └── presentation/  # WebSocket layer
│   │   └── resources/
│   │       └── application.properties
│   └── test/                  # Test suite
├── justfile                   # Task runner commands
├── pom.xml                    # Maven configuration
└── README.md
```

## 🔧 Development

### Available Commands (just)

```bash
just build      # Clean build with tests
just run        # Start the server
just test       # Run test suite
just check      # Check code formatting
just format     # Apply code formatting
just clean      # Clean build artifacts
```

### Development Workflow

1. Make changes to source code
2. Run `just format` to apply code style
3. Run `just test` to verify tests pass
4. Run `just build` for full verification
5. Run `just run` to test locally

## 📚 Additional Documentation

- [Architecture & Design](docs/ARCHITECTURE.md) - Detailed architecture, patterns, and decisions
- [Configuration Guide](docs/CONFIGURATION.md) - Complete configuration reference
- [Testing Guide](docs/TESTING.md) - Testing strategies and best practices
- [API Specification](docs/messaging-spec.yaml) - Complete WebSocket API documentation
- [Deployment Guide](docs/DEPLOYMENT.md) - Production deployment instructions

## 🤝 Contributing

1. Ensure code follows Google Java Format (AOSP style)
2. Write tests for new features
3. Update documentation for API changes
4. Run `just check` before committing

## 📄 License

This project is part of the MCI DiBSE Master (Digital Business & Software Engineering) course project at MCI | The Entrepreneurial School®.

**Academic Use Only** - This software is developed as part of academic coursework and is not licensed for commercial use or redistribution without explicit permission from the authors and MCI.

## 🆘 Support & Troubleshooting

### Common Issues

**Server won't start**
- Check if port 9000 is available
- Verify Java 25 is installed
- Review logs in console output

**WebSocket connection fails**
- Verify correct URL: `ws://localhost:9000/game`
- Check firewall settings
- Ensure allowed origins in configuration

**Tests fail**
- Run `just clean` before `just build`
- Ensure no other instance is running

See [Troubleshooting Guide](docs/TROUBLESHOOTING.md) for more details.

---

**Version**: 1.0.0  
**Protocol Version**: 1.0.0  
**Spring Boot**: 3.5.7  
**Java**: 25

