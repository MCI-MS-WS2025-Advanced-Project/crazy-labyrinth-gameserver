# Configuration Guide

This document provides a comprehensive reference for all configuration options available in The Amazing Labyrinth game server.

## Configuration File

All configuration is managed through `src/main/resources/application.properties`. The server uses Spring Boot's configuration system, supporting multiple configuration sources and profiles.

## Core Server Configuration

### Application Identity

```properties
spring.application.name=amazing-labyrinth-gameserver
```
- **Description**: Application name used in logging and monitoring
- **Type**: String
- **Default**: `amazing-labyrinth-gameserver`

### Server Version Information

```properties
game.server.version=1.0.0
game.server.protocol-version=1.0.0
game.server.motd=Welcome to The Amazing Labyrinth!
```

- **`game.server.version`**: Server software version
  - **Type**: Semantic version string
  - **Usage**: Sent to clients in `SERVER_INFO` event
  
- **`game.server.protocol-version`**: API protocol version
  - **Type**: Semantic version string
  - **Usage**: Clients can verify compatibility
  
- **`game.server.motd`**: Message of the day
  - **Type**: String
  - **Usage**: Welcome message sent to connecting clients

## WebSocket Configuration

### Endpoint Settings

```properties
game.server.websocket.endpoint=/game
game.server.websocket.port=9000
game.server.websocket.allowed-origins=*
```

- **`game.server.websocket.endpoint`**: WebSocket path
  - **Type**: String (path)
  - **Default**: `/game`
  - **Example**: Clients connect to `ws://host:9000/game`
  
- **`game.server.websocket.port`**: Server port
  - **Type**: Integer
  - **Default**: `9000`
  - **Range**: `1024-65535` (use unprivileged ports)
  - **Note**: Also configures `server.port` for Spring Boot
  
- **`game.server.websocket.allowed-origins`**: CORS policy
  - **Type**: String (comma-separated) or wildcard
  - **Default**: `*` (allow all origins)
  - **Production**: Set specific origins, e.g., `https://yourdomain.com,https://app.yourdomain.com`
  - **Security**: Wildcard `*` is acceptable for public game servers but restricts in sensitive deployments

### Spring Boot Server Port

```properties
server.port=${game.server.websocket.port:9000}
```
- Automatically mirrors the WebSocket port
- Can be overridden independently if needed
- Default fallback: `9000`

### Proxy and Load Balancer Configuration

```properties
server.forward-headers-strategy=native
```

- **Description**: Strategy for handling forwarded headers from proxies/load balancers
- **Type**: String enum
- **Default**: `native`
- **Values**:
  - `native`: Use native support (Spring Boot 3.x default)
  - `framework`: Use Spring's ForwardedHeaderFilter
  - `none`: Disable forwarded header processing
- **Use Case**: Required when behind reverse proxy (Nginx, Apache) or load balancer to correctly detect client IP and protocol
- **Headers Processed**: `X-Forwarded-For`, `X-Forwarded-Proto`, `X-Forwarded-Host`, `X-Forwarded-Port`
- **Security**: Only enable if server is actually behind a trusted proxy

## Game Rules Configuration

### Lobby Settings

```properties
game.lobby.max-players=4
```

- **Description**: Maximum number of players per game
- **Type**: Integer
- **Default**: `4`
- **Range**: `1-4` (game designed for up to 4 players)
- **Note**: Players beyond this limit receive `LOBBY_FULL` error

### Turn Timeout

```properties
game.player-timeout.seconds=30
```

- **Description**: Time limit for each turn phase
- **Type**: Integer (seconds)
- **Default**: `30`
- **Range**: `10-300` recommended
- **Behavior**: 
  - When exceeded, turn automatically advances
  - AI players act immediately if controlled
  - Sent to clients in `CurrentTurnInfo.turnEndTime`

## Connection Management

### Authentication Timeout

```properties
game.connection.auth-timeout.seconds=10
```

- **Description**: Maximum time for new connections to send `CONNECT` command
- **Type**: Integer (seconds)
- **Default**: `10`
- **Range**: `5-60` recommended
- **Behavior**: Connection closed if no `CONNECT` received within timeout
- **Purpose**: Prevent resource exhaustion from idle connections

### Reconnection Window

```properties
game.connection.reconnect-timeout.seconds=30
```

- **Description**: Time window for disconnected players to reconnect
- **Type**: Integer (seconds)
- **Default**: `30`
- **Range**: `30-300` recommended
- **Behavior**:
  - Player identity token remains valid for this duration
  - After timeout, player is removed from game
  - AI takes over automatically if enabled
- **Note**: Applies only during active games, not in lobby

## AI Player Configuration

The game server supports AI-controlled players that can automatically execute turns. The timing of AI actions can be configured to provide visual clarity in the UI.

### AI Execution Delays

```properties
game.ai.push-delay-ms=1000
game.ai.move-delay-ms=2000
```

#### `game.ai.push-delay-ms`
- **Description**: Delay before AI executes push or bonus phase
- **Type**: Integer (milliseconds)
- **Default**: `1000`
- **Range**: `0-5000` recommended
- **Purpose**: 
  - Allows UI to display rotation phase before proceeding
  - Provides visual separation between turn phases
  - Improves game flow comprehension for human players
- **Behavior**: 
  - Applied after rotation phase completes
  - Used for standard pushes, bonus executions (BEAM, SWAP, PUSH_FIXED), and PUSH_TWICE bonus
  - Set to `0` for instant execution (useful for testing)

#### `game.ai.move-delay-ms`
- **Description**: Delay before AI executes move phase
- **Type**: Integer (milliseconds)
- **Default**: `2000`
- **Range**: `0-5000` recommended
- **Purpose**: 
  - Allows UI to display board changes from push phase
  - Provides time for players to observe tile movements
  - Enhances turn visibility and game aesthetics
- **Behavior**: 
  - Applied after push/bonus phase completes
  - AI pawn movement executes after this delay
  - Set to `0` for instant execution (useful for testing)

### AI Strategy

AI players use an intelligent strategy system that:
- Prioritizes reaching current treasure target
- Evaluates offensive moves (blocking opponents)
- Utilizes bonus items strategically
- Adapts to BEAM and SWAP position changes mid-turn

AI behavior is deterministic based on game state and does not use randomness.

## Management Server Integration

The server can optionally register with an external management/monitoring server.

### Management Server Settings

```properties
management.server.url=https://mgmt.dvl.spalx.dev
management.server.auto-register=true
management.server.name=Group 05 | LOCAL
management.server.heartbeat.interval.seconds=5
management.server.request.timeout.milliseconds=5000
management.server.uri=
management.server.use-public-ip=false
```

#### `management.server.url`
- **Description**: URL of the management server
- **Type**: String (HTTP/HTTPS URL)
- **Default**: `https://mgmt.dvl.spalx.dev`
- **To Disable**: Leave empty or omit
- **Example**: `https://monitor.yourdomain.com`

#### `management.server.auto-register`
- **Description**: Register with management server on startup
- **Type**: Boolean
- **Default**: `true`
- **Requires**: `management.server.url` must be set
- **Behavior**: Sends registration request at application startup

#### `management.server.name`
- **Description**: Display name in management dashboard
- **Type**: String
- **Default**: `Group 05 | LOCAL`
- **Usage**: Identifies this instance in multi-server deployments

#### `management.server.heartbeat.interval.seconds`
- **Description**: Frequency of health check pings
- **Type**: Integer (seconds)
- **Default**: `5`
- **Range**: `5-60` recommended
- **Purpose**: Keep-alive mechanism for monitoring

#### `management.server.request.timeout.milliseconds`
- **Description**: HTTP request timeout for management calls
- **Type**: Integer (milliseconds)
- **Default**: `5000`
- **Range**: `1000-30000`
- **Note**: Prevents hanging on unresponsive management server

#### `management.server.uri`
- **Description**: WebSocket URI advertised to clients
- **Type**: String (WebSocket URL)
- **Default**: Empty (auto-detect)
- **Auto-Detection**: Server determines local IP and constructs `ws://<ip>:<port><endpoint>`
- **Manual Override**: `ws://your-domain.com:9000/game` for public DNS
- **Use Case**: Required when behind proxy or NAT

#### `management.server.use-public-ip`
- **Description**: IP detection strategy for auto-constructing server URI
- **Type**: Boolean
- **Default**: `false`
- **Values**:
  - `true`: Use public IP detection via external services (e.g., https://api.ipify.org)
  - `false`: Use local network IP detection (recommended for LAN/internal networks)
- **Behavior**: Only applies when `management.server.uri` is empty
- **Note**: Falls back to local IP if public IP detection fails

## Logging Configuration

### Log Levels

```properties
logging.level.mci.dibse.crazylabyrinth=DEBUG
logging.level.org.springframework.web.socket=DEBUG
```

- **Application Logs**: `logging.level.mci.dibse.crazylabyrinth`
  - **Options**: `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`
  - **Development**: `DEBUG`
  - **Production**: `INFO` or `WARN`
  
- **WebSocket Logs**: `logging.level.org.springframework.web.socket`
  - **Options**: Same as above
  - **Development**: `DEBUG` (see connection/disconnection)
  - **Production**: `WARN` (reduce noise)

### Additional Logging Categories

You can configure specific package logging:

```properties
# Domain logic
logging.level.mci.dibse.crazylabyrinth.gameserver.domain=INFO

# Application use cases
logging.level.mci.dibse.crazylabyrinth.gameserver.application=DEBUG

# Infrastructure adapters
logging.level.mci.dibse.crazylabyrinth.gameserver.infrastructure=INFO

# WebSocket handler
logging.level.mci.dibse.crazylabyrinth.gameserver.presentation=DEBUG
```

## Environment-Specific Configuration

### Using Profiles

Create additional property files for different environments:

- `application-dev.properties` - Development
- `application-test.properties` - Testing
- `application-prod.properties` - Production

Activate via:
```bash
./mvnw spring-boot:run -Dspring.profiles.active=prod
```

### Test Configuration

The project includes `src/test/resources/application-test.properties` for test execution. Test profile is automatically activated during `./mvnw test`.

## Configuration Examples

### Development Setup

```properties
# application-dev.properties
game.server.websocket.port=9000
game.server.websocket.allowed-origins=*
game.player-timeout.seconds=60
game.connection.reconnect-timeout.seconds=120
logging.level.mci.dibse.crazylabyrinth=DEBUG
logging.level.org.springframework.web.socket=DEBUG
management.server.url=https://mgmt.dvl.spalx.dev
management.server.auto-register=true
management.server.name=Group 05 | DEV
management.server.use-public-ip=false
```

### Production Setup

```properties
# application-prod.properties
game.server.websocket.port=9000
game.server.websocket.allowed-origins=https://yourdomain.com
game.player-timeout.seconds=30
game.connection.auth-timeout.seconds=10
game.connection.reconnect-timeout.seconds=30
logging.level.mci.dibse.crazylabyrinth=INFO
logging.level.org.springframework.web.socket=WARN
management.server.url=https://mgmt.dvl.spalx.dev
management.server.auto-register=true
management.server.name=Group 05 | PROD
management.server.uri=wss://game.yourdomain.com/game
management.server.use-public-ip=true
server.forward-headers-strategy=native
```

### Testing Setup

```properties
# application-test.properties
game.server.websocket.port=0
game.player-timeout.seconds=5
game.connection.auth-timeout.seconds=2
game.connection.reconnect-timeout.seconds=5
logging.level.mci.dibse.crazylabyrinth=WARN
management.server.url=
```

## Environment Variables

All properties can be overridden using environment variables:

```bash
# Property: game.server.websocket.port
# Environment Variable: GAME_SERVER_WEBSOCKET_PORT
export GAME_SERVER_WEBSOCKET_PORT=8080

# Property: game.player-timeout.seconds
# Environment Variable: GAME_PLAYER_TIMEOUT_SECONDS
export GAME_PLAYER_TIMEOUT_SECONDS=45

# Run with environment variables
./mvnw spring-boot:run
```

**Conversion Rule**: 
- Replace `.` with `_`
- Convert to uppercase
- Spring Boot automatically maps them

## Command Line Arguments

Override properties at runtime:

```bash
./mvnw spring-boot:run \
  -Dspring-boot.run.arguments="\
  --game.server.websocket.port=8080,\
  --game.player-timeout.seconds=45,\
  --logging.level.mci.dibse.crazylabyrinth=INFO"
```

## Configuration Validation

The application validates critical configuration on startup:
- Port availability
- Timeout value ranges
- Management server URL format (if provided)

Invalid configuration triggers startup failure with descriptive error messages.

## Security Considerations

### Production Checklist

- [ ] Set specific `allowed-origins` (remove wildcard `*`)
- [ ] Use WSS (secure WebSocket) if handling sensitive data
- [ ] Set appropriate timeout values (prevent resource exhaustion)
- [ ] Reduce log verbosity (`INFO` or `WARN`)
- [ ] Configure management server authentication (if supported)
- [ ] Use environment variables for sensitive values
- [ ] Review and restrict `management.server.uri` exposure

### Secure Configuration Example

```properties
# Restrict origins
game.server.websocket.allowed-origins=https://trusted-client.com

# Shorter timeouts to prevent abuse
game.connection.auth-timeout.seconds=10
game.player-timeout.seconds=30

# Production logging
logging.level.root=WARN
logging.level.mci.dibse.crazylabyrinth=INFO

# Management with auth (if supported)
management.server.url=https://monitor.internal:8443
management.server.auth.token=${MANAGEMENT_TOKEN}
```

## Troubleshooting

### Port Already in Use

**Symptom**: Server fails to start with "Address already in use"

**Solution**:
1. Change port: `game.server.websocket.port=9001`
2. Or kill process using the port:
   ```bash
   lsof -ti:9000 | xargs kill -9
   ```

### CORS Issues

**Symptom**: Browser clients can't connect due to CORS policy

**Solution**:
```properties
game.server.websocket.allowed-origins=http://localhost:3000,https://app.domain.com
```

### Connection Timeouts Too Aggressive

**Symptom**: Players frequently disconnected

**Solution**: Increase timeout values:
```properties
game.player-timeout.seconds=60
game.connection.reconnect-timeout.seconds=120
```

### Management Server Unreachable

**Symptom**: Warning logs about failed registration/heartbeat

**Solution**:
- Verify `management.server.url` is correct
- Check network connectivity
- Disable if not needed: `management.server.url=`

## Advanced Configuration

### Custom Board Sizes

While not directly configurable, game start command accepts board size. To set defaults, implement a custom configuration bean that validates or suggests board dimensions.

### Custom AI Behavior

AI decision-making is code-based. To adjust AI difficulty or strategy, modify the `AIPlayerService` implementation (not configurable via properties).

## Configuration Reference Summary

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `game.server.websocket.port` | Integer | `9000` | WebSocket server port |
| `game.server.websocket.endpoint` | String | `/game` | WebSocket path |
| `game.server.websocket.allowed-origins` | String | `*` | CORS allowed origins |
| `game.lobby.max-players` | Integer | `4` | Max players per game |
| `game.player-timeout.seconds` | Integer | `30` | Turn time limit |
| `game.connection.auth-timeout.seconds` | Integer | `10` | Connect timeout |
| `game.connection.reconnect-timeout.seconds` | Integer | `30` | Reconnect window |
| `management.server.url` | String | `https://mgmt.dvl.spalx.dev` | Management server URL |
| `management.server.auto-register` | Boolean | `true` | Auto-register on start |
| `management.server.name` | String | `Group 05 \| LOCAL` | Server display name |
| `management.server.heartbeat.interval.seconds` | Integer | `5` | Heartbeat frequency |
| `management.server.request.timeout.milliseconds` | Integer | `5000` | Request timeout |
| `management.server.uri` | String | _(empty)_ | WebSocket URI override |
| `management.server.use-public-ip` | Boolean | `false` | Use public IP detection |
| `server.forward-headers-strategy` | String | `native` | Proxy header handling |
| `logging.level.mci.dibse.crazylabyrinth` | String | `DEBUG` | Application log level |

## Further Reading

- [Spring Boot Configuration Documentation](https://docs.spring.io/spring-boot/reference/features/external-config.html)
- [Spring Boot Common Application Properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html)
- [WebSocket CORS Configuration](https://docs.spring.io/spring-framework/reference/web/websocket/server.html#websocket-server-allowed-origins)

