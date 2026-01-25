# Troubleshooting Guide

This guide helps diagnose and resolve common issues with The Amazing Labyrinth game server.

## Quick Diagnostics

### Check Server Status

```bash
# If running as systemd service
sudo systemctl status labyrinth-gameserver

# If running in Docker
docker ps | grep labyrinth-gameserver

# Check if port is listening
lsof -i :9000
# or
netstat -tulpn | grep 9000
```

### View Logs

```bash
# Systemd service logs
sudo journalctl -u labyrinth-gameserver -f

# Docker logs
docker logs -f labyrinth-gameserver

# Application log file (if configured)
tail -f /var/log/labyrinth-gameserver/application.log

# Maven run (development)
# Logs printed to console
```

### Test WebSocket Connection

```bash
# Using wscat (install: npm install -g wscat)
wscat -c ws://localhost:9000/game

# Send test message
{"type":"CONNECT","username":"TestPlayer"}
```

## Common Issues

### 1. Server Won't Start

#### Symptom
```
Error: Could not bind to port 9000
Address already in use
```

#### Diagnosis
Port 9000 is already occupied.

#### Solutions

**Option 1: Find and kill the process**
```bash
# Find process using port
lsof -ti:9000

# Kill the process
kill -9 $(lsof -ti:9000)

# Or on Linux
sudo fuser -k 9000/tcp
```

**Option 2: Change port**
```properties
# In application.properties
game.server.websocket.port=9001
```

Or via command line:
```bash
java -jar gameserver-0.0.1.jar --game.server.websocket.port=9001
```

---

#### Symptom
```
Error: A JNI error has occurred
UnsupportedClassVersionError
```

#### Diagnosis
Wrong Java version installed.

#### Solution
```bash
# Check Java version
java -version

# Should show: openjdk version "25" or higher
# If not, install Java 25

# Ubuntu/Debian
sudo apt install openjdk-25-jdk

# macOS (using Homebrew)
brew install openjdk@25

# Set JAVA_HOME
export JAVA_HOME=/path/to/java-25
```

---

#### Symptom
```
Error creating bean with name 'gameWebSocketHandler'
NoSuchBeanDefinitionException
```

#### Diagnosis
Spring configuration issue or missing dependencies.

#### Solution
```bash
# Clean rebuild
./mvnw clean install

# Check for compilation errors
./mvnw compile

# Verify all dependencies
./mvnw dependency:tree
```

---

### 2. WebSocket Connection Issues

#### Symptom
Client cannot connect to WebSocket endpoint.

#### Diagnosis Steps

**1. Verify server is running**
```bash
curl http://localhost:9000
# Should return something (not connection refused)
```

**2. Check WebSocket endpoint**
```bash
# Test with wscat
wscat -c ws://localhost:9000/game
```

**3. Check CORS configuration**
```properties
# In application.properties
game.server.websocket.allowed-origins=*
```

#### Solutions

**If connection refused:**
- Server not running → Start the server
- Wrong port → Verify configuration
- Firewall blocking → Check firewall rules

**If connection timeout:**
- Network issue → Check connectivity
- Proxy interference → Configure proxy
- SSL/TLS issue → Check certificates

**If CORS error (browser):**
```properties
# Allow specific origins
game.server.websocket.allowed-origins=http://localhost:3000,https://yourdomain.com

# Or allow all (development only)
game.server.websocket.allowed-origins=*
```

**If handshake error:**
- Wrong endpoint path → Use `/game`
- Protocol mismatch → Use `ws://` or `wss://`
- Server overloaded → Check resources

---

### 3. Connection Drops / Disconnections

#### Symptom
WebSocket connections drop unexpectedly.

#### Diagnosis

Check logs for:
```
Connection timeout
Session closed: GOING_AWAY
Timer expired
```

#### Solutions

**Increase timeouts:**
```properties
# In application.properties
game.connection.auth-timeout.seconds=20
game.connection.reconnect-timeout.seconds=60
game.player-timeout.seconds=60
```

**Client-side keep-alive:**
Implement ping/pong or periodic dummy messages.

**Check network stability:**
```bash
# Ping server
ping -c 100 your-server.com

# Check packet loss
```

**Proxy timeout:**
If behind Nginx/Apache, increase proxy timeout:
```nginx
# Nginx
proxy_read_timeout 3600s;
proxy_send_timeout 3600s;
```

---

### 4. Player Cannot Reconnect

#### Symptom
```
Player not found
Invalid identifier token
```

#### Diagnosis
Reconnection window expired or token invalid.

#### Solutions

**Check reconnection timeout:**
```properties
game.connection.reconnect-timeout.seconds=60
```

**Verify client sends correct token:**
```json
{
  "type": "CONNECT",
  "username": "PlayerName",
  "identifierToken": "token-received-from-CONNECT_ACK"
}
```

**Clear game state (development):**
Restart server to reset all game state.

---

### 5. Game Actions Fail

#### Symptom
```
ACTION_ERROR event received
errorCode: INVALID_MOVE / NOT_YOUR_TURN / INVALID_PUSH
```

#### Diagnosis

Check error message and code in `ACTION_ERROR` event.

#### Common Causes & Solutions

**NOT_YOUR_TURN:**
- Player trying to act when it's not their turn
- Solution: Wait for `GAME_STATE_UPDATE` with your player as current turn

**INVALID_MOVE:**
- Trying to move to unreachable position
- Solution: Only move to positions in same connected component

**INVALID_PUSH:**
- Pushing into fixed row/column
- Pushing into the same row/column just pushed
- Solution: Only push into valid rows/columns

**BONUS_NOT_AVAILABLE:**
- Trying to use bonus not in inventory
- Solution: Check `availableBonuses` in player state

**LOBBY_FULL:**
- Trying to join when 4 players already connected
- Solution: Wait for player to leave or start another game

**GAME_ALREADY_STARTED:**
- Trying to join after game started
- Solution: Use reconnection with identifier token

---

### 6. AI Player Not Working

#### Symptom
AI-controlled player doesn't take actions.

#### Diagnosis

Check logs for:
```
AI player turn started
Executing AI action
```

#### Solutions

**Verify AI is enabled:**
```json
{
  "type": "TOGGLE_AI",
  "enabled": true
}
```

**Check player state:**
```json
{
  "playerInfo": {
    "isAiControlled": true
  }
}
```

**AI execution errors:**
Review server logs for exceptions during AI turn execution.

---

### 7. Turn Timer Issues

#### Symptom
Turn doesn't advance when timer expires.

#### Diagnosis

Check logs:
```
Timer expired for player X
Turn advanced due to timeout
```

#### Solutions

**Verify timer service:**
Timer should start at turn beginning.

**Check timeout configuration:**
```properties
game.player-timeout.seconds=30
```

**Server clock issues:**
Ensure server time is synchronized (NTP).

---

### 8. Memory Issues

#### Symptom
```
OutOfMemoryError: Java heap space
GC overhead limit exceeded
```

#### Diagnosis

```bash
# Check memory usage
jps -l
jmap -heap <PID>

# Monitor GC
jstat -gc <PID> 1000
```

#### Solutions

**Increase heap size:**
```bash
java -Xms1g -Xmx2g -jar gameserver-0.0.1.jar
```

**Enable GC logging:**
```bash
-Xlog:gc*:file=gc.log:time,uptime
```

**Memory leak investigation:**
```bash
# Heap dump
jmap -dump:live,format=b,file=heap.bin <PID>

# Analyze with Eclipse MAT or VisualVM
```

**Optimize configuration:**
Reduce reconnection timeout if many players disconnect:
```properties
game.connection.reconnect-timeout.seconds=30
```

---

### 9. Performance Issues

#### Symptom
Slow response times, lagging game updates.

#### Diagnosis

**Check CPU usage:**
```bash
top -p $(pgrof -f labyrinth-gameserver)
```

**Check thread count:**
```bash
jstack <PID> | grep "^Thread" | wc -l
```

**Profile application:**
Use JProfiler, YourKit, or VisualVM.

#### Solutions

**Optimize JVM:**
```bash
# Use G1GC for low latency
-XX:+UseG1GC -XX:MaxGCPauseMillis=200

# Or ZGC for ultra-low latency (Java 25)
-XX:+UseZGC
```

**Reduce logging:**
```properties
logging.level.mci.dibse.crazylabyrinth=INFO
logging.level.org.springframework.web.socket=WARN
```

**Check pathfinding performance:**
Large boards may slow down pathfinding. Consider optimizations if using boards larger than 11x11.

---

### 10. Management Server Integration Issues

#### Symptom
```
Failed to register with management server
Connection refused: https://mgmt.dvl.spalx.dev
```

#### Diagnosis

Management server not reachable.

#### Solutions

**Disable if not needed:**
```properties
management.server.url=
```

**Verify management server is running:**
```bash
curl https://mgmt.dvl.spalx.dev/health
```

**Check network connectivity:**
```bash
# For HTTPS
curl -I https://mgmt.dvl.spalx.dev

# Or use telnet for port check
telnet mgmt.dvl.spalx.dev 443
```

**Increase timeout:**
```properties
management.server.request.timeout.milliseconds=10000
```

---

### 11. SSL/TLS Issues

#### Symptom
```
SSLHandshakeException
Certificate validation failed
```

#### Diagnosis

SSL certificate issue.

#### Solutions

**Use valid certificate:**
```bash
# Let's Encrypt
certbot certonly --standalone -d game.yourdomain.com
```

**Update client URL:**
```
# Change from ws:// to wss://
wss://game.yourdomain.com/game
```

**Trust self-signed certificate (development only):**
```bash
keytool -import -alias gameserver -file cert.pem -keystore $JAVA_HOME/lib/security/cacerts
```

---

### 12. Docker-Specific Issues

#### Symptom
Container exits immediately.

#### Diagnosis
```bash
# Check container logs
docker logs labyrinth-gameserver

# Check exit code
docker inspect labyrinth-gameserver --format='{{.State.ExitCode}}'
```

#### Solutions

**Port mapping:**
```bash
# Ensure port is mapped
docker run -p 9000:9000 labyrinth-gameserver:1.0.0
```

**Environment variables:**
```bash
docker run -e GAME_SERVER_WEBSOCKET_PORT=9000 labyrinth-gameserver:1.0.0
```

**Volume mount for config:**
```bash
docker run -v $(pwd)/application.properties:/app/config/application.properties labyrinth-gameserver:1.0.0
```

**Resource limits:**
```bash
# Increase memory if OOM
docker run --memory=1g labyrinth-gameserver:1.0.0
```

---

## Debugging Techniques

### Enable Debug Logging

```properties
# In application.properties
logging.level.mci.dibse.crazylabyrinth.gameserver=DEBUG
logging.level.org.springframework.web.socket=DEBUG
```

### Remote Debugging

```bash
# Start with debug agent
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 \
  -jar gameserver-0.0.1.jar

# Connect from IDE to localhost:5005
```

### Thread Dump Analysis

```bash
# Generate thread dump
jstack <PID> > thread-dump.txt

# Look for:
# - Deadlocks
# - Blocked threads
# - High CPU threads
```

### Heap Dump Analysis

```bash
# Generate heap dump
jmap -dump:live,format=b,file=heap.bin <PID>

# Analyze with Eclipse MAT
# Look for:
# - Memory leaks
# - Large object retentions
# - Excessive collections
```

### Network Debugging

```bash
# Capture WebSocket traffic
tcpdump -i any -s 65535 -w capture.pcap port 9000

# Analyze with Wireshark
wireshark capture.pcap
```

### Load Testing

```bash
# Using Artillery
npm install -g artillery

# Create load-test.yml
artillery quick --count 10 --num 50 ws://localhost:9000/game
```

---

## Log Interpretation

### Successful Startup

```
INFO  GameServerApplication - Starting GameServerApplication
INFO  WebSocketConfig - WebSocket endpoint configured: /game
INFO  InMemoryGameRepositoryAdapter - Game repository initialized
INFO  GameServerApplication - Started GameServerApplication in 2.345 seconds
```

### Player Connection

```
INFO  GameWebSocketHandler - New WebSocket connection: session-abc123
DEBUG GameWebSocketHandler - Received CONNECT command: username=Player1
INFO  ConnectPlayerLobbyUseCase - Player connected: Player1 (id: player-xyz)
```

### Game Start

```
INFO  StartGameUseCase - Starting game with board size 7x7
INFO  GameInitializationService - Board created with 49 tiles
INFO  GameInitializationService - 24 treasure cards distributed
INFO  StartGameUseCase - Game started successfully
```

### Error Examples

```
ERROR GameWebSocketHandler - Failed to process command: Invalid move
WARN  ConnectionTimeoutService - Connection timeout for session: session-abc123
ERROR ExecuteMovePawnUseCase - Player not found: invalid-player-id
```

---

## Getting Help

### Information to Provide

When reporting issues, include:

1. **Server version**: Check `pom.xml` or logs
2. **Java version**: `java -version`
3. **Operating System**: `uname -a` (Linux/Mac) or `ver` (Windows)
4. **Configuration**: Relevant `application.properties` settings
5. **Logs**: Last 50-100 lines before error
6. **Steps to reproduce**: Detailed sequence
7. **Expected vs actual behavior**

### Log Collection Script

```bash
#!/bin/bash
# collect-diagnostics.sh

echo "=== System Info ==="
uname -a
java -version

echo "=== Server Status ==="
sudo systemctl status labyrinth-gameserver

echo "=== Port Status ==="
lsof -i :9000

echo "=== Recent Logs ==="
sudo journalctl -u labyrinth-gameserver -n 100

echo "=== Memory Usage ==="
free -h

echo "=== Disk Usage ==="
df -h

echo "=== Java Processes ==="
jps -lv
```

Run and share output:
```bash
chmod +x collect-diagnostics.sh
./collect-diagnostics.sh > diagnostics.txt
```

---

## Preventive Measures

### Health Monitoring

```bash
# Cron job to check health
*/5 * * * * curl -f http://localhost:9000/actuator/health || systemctl restart labyrinth-gameserver
```

### Resource Monitoring

```bash
# Monitor memory usage
watch -n 5 'free -h'

# Monitor logs for errors
tail -f /var/log/labyrinth-gameserver/application.log | grep ERROR
```

### Automated Restarts

```ini
# In systemd service
Restart=on-failure
RestartSec=10
```

### Regular Maintenance

- Update Java runtime
- Review and rotate logs
- Monitor disk space
- Check for security updates
- Review performance metrics

---

## Advanced Troubleshooting

### Class Loading Issues

```bash
# Verbose class loading
java -verbose:class -jar gameserver-0.0.1.jar

# Check JAR integrity
jar tf gameserver-0.0.1.jar | grep GameServerApplication
```

### Spring Boot Actuator

Add actuator for diagnostics:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Endpoints:
```bash
# Health check
curl http://localhost:9000/actuator/health

# Metrics
curl http://localhost:9000/actuator/metrics

# Thread dump
curl http://localhost:9000/actuator/threaddump
```

### Performance Profiling

```bash
# Using async-profiler
./profiler.sh -d 60 -f flamegraph.html <PID>
```

---

## Emergency Procedures

### Complete Reset (Development)

```bash
# Stop server
sudo systemctl stop labyrinth-gameserver

# Clear logs
sudo rm -rf /var/log/labyrinth-gameserver/*

# Restart
sudo systemctl start labyrinth-gameserver
```

### Rollback Deployment

See [Deployment Guide - Rollback Procedure](DEPLOYMENT.md#rollback-procedure)

### Data Recovery

Current implementation is in-memory (no persistence). For production:
- Implement persistent storage
- Regular backups
- Point-in-time recovery

---

## Reference

### Exit Codes

- `0`: Normal shutdown
- `1`: Generic error
- `130`: Terminated by Ctrl+C (SIGINT)
- `137`: Killed (SIGKILL)
- `143`: Terminated (SIGTERM)

### WebSocket Close Codes

- `1000`: Normal closure
- `1001`: Going away
- `1002`: Protocol error
- `1006`: Abnormal closure
- `1008`: Policy violation
- `1011`: Server error

### HTTP Status Codes

- `101`: Switching Protocols (WebSocket upgrade)
- `400`: Bad Request
- `401`: Unauthorized
- `403`: Forbidden
- `404`: Not Found
- `500`: Internal Server Error
- `502`: Bad Gateway
- `503`: Service Unavailable

---

## Still Having Issues?

1. Review the [Architecture Documentation](ARCHITECTURE.md)
2. Check the [Configuration Guide](CONFIGURATION.md)
3. Consult the [API Specification](messaging-spec.yaml)
4. Review [Testing Guide](TESTING.md) for test examples
5. Check GitHub Issues (if applicable)
6. Contact the development team

**Remember**: Most issues are configuration-related. Always start by verifying your `application.properties` settings!

