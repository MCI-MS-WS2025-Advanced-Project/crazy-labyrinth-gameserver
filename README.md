# Crazy Labyrinth - Game Server

Das verrückte Labyrinth - A multiplayer WebSocket-based game server built with Spring Boot.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Project Setup](#project-setup)
- [Building the Application](#building-the-application)
- [Running the Application](#running-the-application)
- [Development](#development)
- [Project Information](#project-information)
- [Application Properties](#application-properties)

---

## Prerequisites

Before you can build and run this application, ensure you have the following installed:

### Required

- **Java Development Kit (JDK) 21 or higher**
  - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [Adoptium](https://adoptium.net/)
  - Verify installation: `java -version`
  - Should show version 21 or higher

### Optional

- **Maven 3.6.3+** (Optional - the project includes Maven Wrapper)
  - The project includes `mvnw` (Maven Wrapper) scripts, so you don't need to install Maven separately
  - If you prefer to use your own Maven installation, ensure it's version 3.6.3 or higher

### Operating System Support

- ✅ macOS
- ✅ Linux
- ✅ Windows

---

## Project Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd crazy-labyrinth-gameserver
```

### 2. Make Maven Wrapper Executable (macOS/Linux only)

```bash
chmod +column mvnw
```

This step is automatically done if you follow the build instructions below.

### 3. Verify Maven Wrapper

Test that Maven Wrapper is working correctly:

```bash
./mvnw --version
```

**Expected output:**
```
Apache Maven 3.6.3 (or higher)
Maven home: ...
Java version: 21 (or higher)
```

**Windows users:** Use `mvnw.cmd` instead of `./mvnw`

---

## Building the Application

### Clean Build

Remove previous build artifacts and compile from scratch:

```bash
./mvnw clean compile
```

**What this does:**
- Deletes the `target/` directory
- Downloads all required dependencies (first time only)
- Compiles 52 Java source files
- Places compiled `.class` files in `target/classes/`

**Build time:** ~1-2 seconds (after initial dependency download)

---

### Create Executable JAR

Build a complete, executable JAR file with all dependencies included:

```bash
./mvnw package -DskipTests
```

**What this does:**
- Runs `clean` and `compile` phases
- Packages the application into an executable JAR
- Includes all Spring Boot dependencies
- Creates: `target/gameserver-0.0.1.jar`

**Build time:** ~3-4 seconds (after initial dependency download)

**Output files:**
- `target/gameserver-0.0.1.jar` - Executable Spring Boot JAR (main artifact)
- `target/gameserver-0.0.1.jar.original` - Thin JAR without dependencies

---

### Build with Tests

Run all tests during the build:

```bash
./mvnw package
```

**Note:** Currently, there are no test classes in the project, so this behaves the same as `-DskipTests`.

---

## Running the Application

### Method 1: Run the JAR File (Recommended for Production)

After building the JAR file:

```bash
java -jar target/gameserver-0.0.1.jar
```

### Method 2: Run with Maven (Development)

Run directly without creating a JAR:

```bash
./mvnw spring-boot:run
```

### Verify Application is Running

When the application starts successfully, you should see:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.5.7)

...
Tomcat started on port 9000 (http) with context path '/'
Started GameServerApplication in X.XXX seconds
```

**Server details:**
- **HTTP Port:** 9000
- **WebSocket Endpoint:** `ws://localhost:9000/game`
- **Health Check:** `http://localhost:9000/actuator/health` (if actuator is enabled)

### Stop the Application

Press `Ctrl+C` in the terminal where the application is running.

---

## Development

### Architecture & Project Structure

The project follows Clean Architecture principles, separating concerns into strict layers:

```
crazy-labyrinth-gameserver/
├── src/main/java/mci/dibse/crazylabyrinth/gameserver/
│   ├── GameServerApplication.java    # Main entry point
│   │
│   ├── application/                  # [LAYER] Use Cases & Ports (Orchestration)
│   │   ├── dto/                      # Data Transfer Objects (API Contracts)
│   │   │   ├── message/              # WebSocket Commands & Events
│   │   │   └── model/                # API-specific models
│   │   └── service/                  # Application Services (Gameplay, Lobby, etc.)
│   │
│   ├── domain/                       # [LAYER] Business Logic (The Core)
│   │   ├── exception/                # Domain-specific exceptions
│   │   ├── factory/                  # Factories for complex object creation
│   │   ├── model/                    # Rich Entities (Game, Board, Player)
│   │   ├── repository/               # Repository Interfaces (Ports)
│   │   └── service/                  # Domain Services (Algorithms like PathFinding)
│   │
│   ├── infrastructure/               # [LAYER] Adapters & Implementations
│   │   ├── ai/                       # AI Bot Implementations
│   │   ├── config/                   # Spring Configuration (Beans, Wiring)
│   │   ├── management/               # Management Server Client (HTTP)
│   │   ├── messaging/                # WebSocket Output Adapters
│   │   ├── persistence/              # In-Memory Storage Implementation
│   │   ├── scheduling/               # Timer/TaskScheduler Implementation
│   │   └── websocket/                # Raw WebSocket Session Management
│   │
│   ├── presentation/                 # [LAYER] Entry Points (Controllers)
│   │   └── GameWebSocketHandler.java # WebSocket Controller & Dispatcher
│   │
│   └── shared/                       # [KERNEL] Shared Enums & Value Objects
│       └── model/                    # Coordinates, Direction, Color, etc.
```

### Code Formatting

This project uses [Spotless](https://github.com/diffplug/spotless) with Google Java Format (AOSP style).

**Apply code formatting:**
```bash
./mvnw spotless:apply
```

**Check code formatting:**
```bash
./mvnw spotless:check
```

**Formatting rules:**
- Google Java Format v1.32.0
- AOSP (Android Open Source Project) style
- Long strings are reflowed
- Javadoc formatting is disabled

---

### Common Maven Commands

| Command | Description |
|---------|-------------|
| `./mvnw clean` | Delete build artifacts |
| `./mvnw compile` | Compile source code |
| `./mvnw test` | Run tests |
| `./mvnw package` | Create JAR file |
| `./mvnw spring-boot:run` | Run application |
| `./mvnw spotless:apply` | Format code |
| `./mvnw spotless:check` | Check formatting |
| `./mvnw dependency:tree` | Show dependency tree |
| `./mvnw clean install` | Build and install to local Maven repo |

---

## Project Information

### Technology Stack

- **Framework:** Spring Boot 3.5.7
- **Java Version:** 21
- **Build Tool:** Maven 3.6.3+
- **WebSocket Support:** Spring WebSocket
- **JSON Processing:** Jackson
- **Web Server:** Embedded Tomcat

### Dependencies

**Core Dependencies:**
- `spring-boot-starter` - Core Spring Boot functionality
- `spring-boot-starter-websocket` - WebSocket support
- `spring-boot-starter-web` - Web and REST functionality
- `jackson-databind` - JSON serialization/deserialization
- `lombok` - Reduces boilerplate code for Java classes (getters, setters, constructors, etc.)

**Test Dependencies:**
- `spring-boot-starter-test` - Testing framework

**Build Plugins:**
- `spring-boot-maven-plugin` - Creates executable JAR
- `spotless-maven-plugin` - Code formatting

### Maven Coordinates

```xml
<groupId>mci.dibse.crazylabyrinth</groupId>
<artifactId>gameserver</artifactId>
<version>0.0.1</version>
```

---

## Troubleshooting

### Issue: `Permission denied: ./mvnw`

**Solution (macOS/Linux):**
```bash
chmod +column mvnw
```

### Issue: `JAVA_HOME not set`

**Solution (macOS/Linux):**
```bash
export JAVA_HOME=$(/usr/libexec/java_home)
```

**Solution (Windows):**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

### Issue: Build fails with "Unsupported class file major version"

**Cause:** Using an older Java version than required (JDK 21+)

**Solution:** Install JDK 21 or higher and ensure `JAVA_HOME` points to it.

### Issue: Port 9000 already in use

**Solution:** Either stop the process using port 9000, or change the port:
```bash
java -jar target/gameserver-0.0.1.jar --game.server.websocket.port=8080
```

### Issue: Build takes a long time on first run

**Cause:** Maven is downloading all dependencies for the first time.

**Solution:** This is normal. Subsequent builds will be much faster as dependencies are cached in `~/.m2/repository/`

---

## Quick Start Summary

```bash
# 1. Clone and navigate to project
cd crazy-labyrinth-gameserver

# 2. Make wrapper executable (macOS/Linux)
chmod +column mvnw

# 3. Build the application
./mvnw clean package -DskipTests

# 4. Run the application
java -jar target/gameserver-0.0.1.jar

# 5. Connect to WebSocket
# ws://localhost:9000/game
```

---

## Application Properties

The following properties can be configured in `src/main/resources/application.properties` to customize the behavior of the Amazing Labyrinth Game Server:

### Application Name
```
spring.application.name=amazing-labyrinth-gameserver
```

### GameServer Configuration
```
game.server.version=1.0.0
game.server.protocol-version=1.0.0
game.server.motd=Welcome to The Amazing Labyrinth!
```

### WebSocket Configuration
```
game.server.websocket.endpoint=/game
game.server.websocket.port=9000
game.server.websocket.allowed-origins=*
```

### Spring Boot Configuration
```
server.port=${game.server.websocket.port:9000}
```

### Game Settings
```
game.lobby.max-players=4
game.player-timeout.seconds=30
game.default.board-size.rows=7
game.default.board-size.cols=7
game.default.treasure-count=8
game.default.bonus-count=3
game.default.game-duration.seconds=1800
```

### Logging
```
logging.level.mci.dibse.crazylabyrinth=DEBUG
logging.level.org.springframework.web.socket=DEBUG
```
> **Note:** Logging configuration can be adjusted for debugging and monitoring purposes.

### Management Server Configuration
```
# Set the URL of the management server (leave empty to disable)
management.server.url=
# Auto-register on startup (requires management.server.url to be set)
management.server.auto-register=true
# Server name to display in the management server
management.server.name=Amazing Labyrinth Game Server by Group 5
management.server.heartbeat.interval.seconds=15
management.server.request.timeout.milliseconds=5000
# WebSocket URI that clients should use to connect (e.g., ws://your-server.com:9000/game)
# If left empty, the server will auto-detect its IP address and construct the URI
# Auto-detection format: ws://<detected-ip>:<game.server.websocket.port><game.server.websocket.allowed-origins>
management.server.uri=
```

Add these properties to your `application.properties` file to configure the server as needed.

To override properties at runtime:

```bash
java -jar target/gameserver-0.0.1.jar --game.server.websocket.port=8080
```

Or with Maven:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--game.server.websocket.port=8080"
```

---

## License

[TODO]

## Contributors

[ATODO]
