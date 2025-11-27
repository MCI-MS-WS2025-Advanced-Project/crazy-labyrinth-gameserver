# Quick Build & Run Guide

## ⚡ Quick Start (TL;DR)

```bash
# Build
./mvnw clean package -DskipTests

# Run
java -jar target/gameserver-0.0.1.jar
```

WebSocket endpoint: `ws://localhost:9000/game`

---

## 📋 Prerequisites Checklist

- [ ] JDK 21+ installed (`java -version`)
- [ ] Git installed (to clone repository)
- [ ] Port 9000 available (or configure different port)

---

## 🛠️ Build Commands

### Essential Commands

```bash
# Clean build (removes target/ and compiles)
./mvnw clean compile

# Create executable JAR
./mvnw package -DskipTests

# Run without building JAR
./mvnw spring-boot:run

# Format code
./mvnw spotless:apply
```

### Windows Users

Replace `./mvnw` with `mvnw.cmd`:

```cmd
mvnw.cmd clean package -DskipTests
```

---

## 🚀 Run Commands

### Option 1: Executable JAR (Production)

```bash
# Build first
./mvnw package -DskipTests

# Then run
java -jar target/gameserver-0.0.1.jar
```

### Option 2: Maven Plugin (Development)

```bash
./mvnw spring-boot:run
```

### Custom Port

```bash
java -jar target/gameserver-0.0.1.jar --game.server.websocket.port=8080
```

---

## 🔍 Verify Installation

### Check Java Version

```bash
java -version
# Should show: Java version 21 or higher
```

### Check Maven Wrapper

```bash
./mvnw --version
# Should show: Apache Maven 3.6.3+
```

### Test Build

```bash
./mvnw clean compile
# Should complete with: BUILD SUCCESS
```

---

## 📦 Build Artifacts

After running `./mvnw package`:

```
target/
├── gameserver-0.0.1.jar           # ✅ Executable JAR (use this)
├── gameserver-0.0.1.jar.original  # Thin JAR (don't use)
├── classes/                       # Compiled .class files
└── maven-archiver/                # Build metadata
```

---

## 🐛 Common Issues & Solutions

### Permission Denied on macOS/Linux

```bash
chmod +x mvnw
```

### JAVA_HOME Not Set

**macOS/Linux:**
```bash
export JAVA_HOME=$(/usr/libexec/java_home)
```

**Windows:**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

### Port Already in Use

Change the port:
```bash
java -jar target/gameserver-0.0.1.jar --game.server.websocket.port=8080
```

### Build Slow First Time

Normal! Maven is downloading dependencies. Cached in `~/.m2/repository/`

---

## 🎯 Application Endpoints

| Type | URL | Description |
|------|-----|-------------|
| WebSocket | `ws://localhost:9000/game` | Game connection endpoint |

---

## 📝 Notes

- **No need to install Maven** - Project includes Maven Wrapper (`mvnw`)
- **Dependencies auto-download** - First build downloads ~100MB
- **Executable JAR includes all dependencies** - Self-contained
- **Spring Boot auto-configures** - Minimal configuration needed

---

## 🔗 Full Documentation

See [README.md](README.md) for complete documentation.

