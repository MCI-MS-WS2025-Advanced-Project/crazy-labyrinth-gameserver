# API Guide

This guide provides practical examples and usage patterns for The Amazing Labyrinth WebSocket API. For the complete formal specification, see [gameserver-spec.yaml](websocket-protocol.yaml).

## API Overview

The game server uses a single WebSocket connection for all communication. Messages are JSON-formatted with a `type` field discriminator.

**Connection URL**: `ws://localhost:9000/game`  
**Protocol**: WebSocket  
**Format**: JSON  
**Versions**: 1.0.0

## Connection Flow

### 1. Establish WebSocket Connection

```javascript
const ws = new WebSocket('ws://localhost:9000/game');

ws.onopen = () => {
    console.log('Connected to game server');
};

ws.onmessage = (event) => {
    const message = JSON.parse(event.data);
    handleServerMessage(message);
};

ws.onerror = (error) => {
    console.error('WebSocket error:', error);
};

ws.onclose = (event) => {
    console.log('Connection closed:', event.code, event.reason);
};
```

### 2. Receive Server Info

First message from server after connection:

```json
{
  "type": "SERVER_INFO",
  "serverTime": "2026-01-03T10:30:00Z",
  "serverVersion": "1.0.0",
  "protocolVersion": "1.0.0",
  "motd": "Welcome to The Amazing Labyrinth!"
}
```

### 3. Join Lobby (New Player)

```json
{
  "type": "CONNECT",
  "username": "Player1"
}
```

**Response**: `CONNECT_ACK` event with your player ID:

```json
{
  "type": "CONNECT_ACK",
  "playerId": "player-abc123",
  "identifierToken": "reconnect-token-xyz789"
}
```

**Important**: Store the `identifierToken` for reconnection!

### 4. Lobby State Updates

After joining, receive current lobby state:

```json
{
  "type": "LOBBY_STATE",
  "players": [
    {
      "id": "player-abc123",
      "name": "Player1",
      "color": "RED",
      "isAdmin": true,
      "isAiControlled": false,
      "isConnected": true
    }
  ]
}
```

## Client Commands (Client → Server)

### CONNECT - Join or Reconnect

**New Player**:
```json
{
  "type": "CONNECT",
  "username": "Player1"
}
```

**Reconnecting Player**:
```json
{
  "type": "CONNECT",
  "username": "Player1",
  "identifierToken": "reconnect-token-xyz789"
}
```

**Success**: `CONNECT_ACK` + `LOBBY_STATE` events  
**Failure**: `ACTION_ERROR` with code `LOBBY_FULL` or `USERNAME_TAKEN`

---

### DISCONNECT - Leave Lobby

```json
{
  "type": "DISCONNECT"
}
```

**Response**: Connection closed, other players receive updated `LOBBY_STATE`

---

### START_GAME - Begin Game (Admin Only)

```json
{
  "type": "START_GAME",
  "boardSize": {
    "rows": 7,
    "cols": 7
  },
  "treasureCardCount": 24,
  "totalBonusCount": 4,
  "gameDurationInSeconds": 3600
}
```

**Parameters**:
- `boardSize`: Must be odd numbers, 3-11 range
- `treasureCardCount`: 2-24 cards
- `totalBonusCount`: 0-20 bonus items
- `gameDurationInSeconds`: 0 = unlimited

**Success**: `GAME_STARTED` event to all players  
**Failure**: `ACTION_ERROR` with code `NOT_ADMIN` or `INVALID_COMMAND`

---

### ROTATE_TILE - Rotate Spare Tile

```json
{
  "type": "ROTATE_TILE"
}
```

**Effect**: Rotates spare tile 90° clockwise  
**Phase**: Must be in `WAITING_FOR_PUSH` state  
**Response**: `GAME_STATE_UPDATE` with rotated tile

---

### PUSH_TILE - Insert Tile into Board

```json
{
  "type": "PUSH_TILE",
  "rowOrColIndex": 2,
  "direction": "RIGHT"
}
```

**Parameters**:
- `rowOrColIndex`: Row (for LEFT/RIGHT) or column (for UP/DOWN) index
- `direction`: `UP`, `DOWN`, `LEFT`, `RIGHT`

**Rules**:
- Only even rows/columns can be pushed
- Cannot push into the last pushed row/column
- Cannot push into border positions (fixed tiles)

**Success**: Advances turn state to `WAITING_FOR_MOVE`  
**Failure**: `ACTION_ERROR` with code `INVALID_PUSH`

---

### MOVE_PAWN - Move Player to Position

```json
{
  "type": "MOVE_PAWN",
  "targetCoordinates": {
    "row": 3,
    "column": 4
  }
}
```

**Rules**:
- Must be reachable via connected path
- Must be in `WAITING_FOR_MOVE` state
- Coordinates must be within board bounds

**Success**: Turn advances to next player  
**Failure**: `ACTION_ERROR` with code `INVALID_MOVE`

---

### TOGGLE_AI - Enable/Disable AI

```json
{
  "type": "TOGGLE_AI",
  "enabled": true
}
```

**Effect**: Enables or disables AI control for your player  
**When**: Can be toggled anytime during game  
**Response**: `PLAYER_UPDATED` event with new AI status

---

### USE_BEAM - Teleport Bonus

```json
{
  "type": "USE_BEAM",
  "targetCoordinates": {
    "row": 5,
    "column": 5
  }
}
```

**Effect**: Teleport to any board position  
**Cost**: Consumes one BEAM bonus  
**Timing**: Use during `WAITING_FOR_MOVE` phase  
**Failure**: `BONUS_NOT_AVAILABLE` if you don't have BEAM

---

### USE_SWAP - Position Swap Bonus

```json
{
  "type": "USE_SWAP",
  "targetPlayerId": "player-def456"
}
```

**Effect**: Swap positions with another player  
**Cost**: Consumes one SWAP bonus  
**Timing**: Use during `WAITING_FOR_MOVE` phase

---

### USE_PUSH_FIXED - Push Fixed Tile Bonus

```json
{
  "type": "USE_PUSH_FIXED",
  "rowOrColIndex": 3,
  "direction": "DOWN"
}
```

**Effect**: Push into normally fixed row/column (odd indexes)  
**Restriction**: Cannot push border tiles (home bases)  
**Cost**: Consumes one PUSH_FIXED bonus  
**Timing**: Use during `WAITING_FOR_PUSH` phase

---

### USE_PUSH_TWICE - Double Push Bonus

```json
{
  "type": "USE_PUSH_TWICE"
}
```

**Effect**: Allows pushing twice in one turn  
**Cost**: Consumes one PUSH_TWICE bonus  
**Timing**: Activate before first push  
**Behavior**: After moving, can push again

---

## Server Events (Server → Client)

### LOBBY_STATE - Player List Update

Broadcast when players join/leave:

```json
{
  "type": "LOBBY_STATE",
  "players": [
    {
      "id": "player-1",
      "name": "Alice",
      "color": "RED",
      "isAdmin": true,
      "isAiControlled": false,
      "isConnected": true
    },
    {
      "id": "player-2",
      "name": "Bob",
      "color": "BLUE",
      "isAdmin": false,
      "isAiControlled": false,
      "isConnected": true
    }
  ]
}
```

---

### GAME_STARTED / GAME_STATE_UPDATE - Full State

Sent at game start and after each action:

```json
{
  "type": "GAME_STATE_UPDATE",
  "board": {
    "rows": 7,
    "cols": 7,
    "tiles": [
      [ /* row 0 tiles */ ],
      [ /* row 1 tiles */ ]
    ],
    "spareTile": {
      "entrances": ["UP", "RIGHT"],
      "treasure": null,
      "bonus": "BEAM",
      "isFixed": false
    },
    "lastPush": {
      "rowOrColIndex": 2,
      "direction": "RIGHT"
    }
  },
  "players": [
    {
      "playerInfo": {
        "id": "player-1",
        "name": "Alice",
        "color": "RED",
        "isAdmin": true,
        "isAiControlled": false,
        "isConnected": true
      },
      "currentPosition": {"row": 0, "column": 0},
      "homePosition": {"row": 0, "column": 0},
      "treasuresFound": [],
      "remainingTreasureCount": 6,
      "achievements": [],
      "availableBonuses": ["BEAM"]
    }
  ],
  "currentTurnInfo": {
    "currentPlayerId": "player-1",
    "turnEndTime": "2026-01-03T10:31:00Z",
    "state": "WAITING_FOR_PUSH"
  },
  "gameEndTime": "2026-01-03T11:30:00Z"
}
```

---

### NEXT_TREASURE - Target Assignment

Unicast to player when they need a new treasure target:

```json
{
  "type": "NEXT_TREASURE",
  "treasure": {
    "id": 5,
    "name": "Dragon"
  }
}
```

**When**: 
- Game start (first treasure)
- After collecting current treasure

---

### PLAYER_UPDATED - Player Info Changed

Broadcast when player info changes (e.g., AI toggle):

```json
{
  "type": "PLAYER_UPDATED",
  "player": {
    "id": "player-1",
    "name": "Alice",
    "color": "RED",
    "isAdmin": true,
    "isAiControlled": true,
    "isConnected": true
  }
}
```

---

### ACHIEVEMENT_UNLOCKED - Achievement Earned

Broadcast when player unlocks achievement:

```json
{
  "type": "ACHIEVEMENT_UNLOCKED",
  "playerId": "player-1",
  "achievement": "RUNNER"
}
```

**Achievement Types**:
- `RUNNER`: Movement-based achievement
- `PUSHER`: Pushing-based achievement

---

### ACTION_ERROR - Command Failed

Unicast to player who sent invalid command:

```json
{
  "type": "ACTION_ERROR",
  "errorCode": "INVALID_MOVE",
  "message": "Target position is not reachable"
}
```

**Error Codes**:
- `GENERAL`: Unspecified error
- `INVALID_MOVE`: Move validation failed
- `NOT_YOUR_TURN`: Action attempted out of turn
- `INVALID_PUSH`: Push validation failed
- `BONUS_NOT_AVAILABLE`: Bonus not in inventory
- `LOBBY_FULL`: Cannot join (4 players already)
- `GAME_ALREADY_STARTED`: Cannot join ongoing game
- `NOT_ADMIN`: Non-admin tried admin action
- `INVALID_COMMAND`: Malformed command
- `USERNAME_TAKEN`: Username already in use
- `PLAYER_NOT_FOUND`: Invalid player ID
- `PLAYER_NOT_CONNECTED`: Player not connected

---

### GAME_OVER - Game Finished

Broadcast when game ends:

```json
{
  "type": "GAME_OVER",
  "winnerId": "player-1",
  "ranking": [
    {
      "playerId": "player-1",
      "rank": 1,
      "score": 6,
      "stats": {
        "stepsTaken": 45,
        "tilesPushed": 12,
        "treasuresCollected": 6
      }
    },
    {
      "playerId": "player-2",
      "rank": 2,
      "score": 4,
      "stats": {
        "stepsTaken": 38,
        "tilesPushed": 10,
        "treasuresCollected": 4
      }
    }
  ]
}
```

---

## Game Flow Example

### Complete Turn Sequence

**1. Your turn starts:**
```json
{
  "type": "GAME_STATE_UPDATE",
  "currentTurnInfo": {
    "currentPlayerId": "your-player-id",
    "state": "WAITING_FOR_PUSH"
  }
}
```

**2. Rotate spare tile (optional):**
```json
→ {"type": "ROTATE_TILE"}
← {"type": "GAME_STATE_UPDATE", "board": {...}}
```

**3. Push tile:**
```json
→ {
  "type": "PUSH_TILE",
  "rowOrColIndex": 2,
  "direction": "RIGHT"
}
← {
  "type": "GAME_STATE_UPDATE",
  "currentTurnInfo": {"state": "WAITING_FOR_MOVE"}
}
```

**4. Move pawn:**
```json
→ {
  "type": "MOVE_PAWN",
  "targetCoordinates": {"row": 3, "column": 4}
}
← {"type": "GAME_STATE_UPDATE", "currentTurnInfo": {"currentPlayerId": "next-player"}}
```

**5. If treasure collected:**
```json
← {"type": "NEXT_TREASURE", "treasure": {"id": 7, "name": "Crown"}}
```

---

## Client Implementation Examples

### JavaScript/TypeScript

```typescript
class GameClient {
  private ws: WebSocket;
  private playerId: string | null = null;
  private reconnectToken: string | null = null;

  connect(url: string) {
    this.ws = new WebSocket(url);
    this.ws.onmessage = (event) => this.handleMessage(event);
  }

  joinLobby(username: string) {
    this.send({
      type: 'CONNECT',
      username: username,
      ...(this.reconnectToken && { identifierToken: this.reconnectToken })
    });
  }

  pushTile(row: number, direction: string) {
    this.send({
      type: 'PUSH_TILE',
      rowOrColIndex: row,
      direction: direction
    });
  }

  movePawn(row: number, col: number) {
    this.send({
      type: 'MOVE_PAWN',
      targetCoordinates: { row, column: col }
    });
  }

  private handleMessage(event: MessageEvent) {
    const message = JSON.parse(event.data);
    
    switch (message.type) {
      case 'CONNECT_ACK':
        this.playerId = message.playerId;
        this.reconnectToken = message.identifierToken;
        break;
      case 'GAME_STATE_UPDATE':
        this.updateGameState(message);
        break;
      case 'ACTION_ERROR':
        this.handleError(message);
        break;
    }
  }

  private send(message: any) {
    this.ws.send(JSON.stringify(message));
  }
}
```

### Python

```python
import websocket
import json

class GameClient:
    def __init__(self, url):
        self.ws = websocket.WebSocketApp(
            url,
            on_message=self.on_message,
            on_error=self.on_error,
            on_close=self.on_close
        )
        self.player_id = None
        self.reconnect_token = None

    def connect(self):
        self.ws.run_forever()

    def join_lobby(self, username):
        message = {
            'type': 'CONNECT',
            'username': username
        }
        if self.reconnect_token:
            message['identifierToken'] = self.reconnect_token
        self.send(message)

    def push_tile(self, row_or_col, direction):
        self.send({
            'type': 'PUSH_TILE',
            'rowOrColIndex': row_or_col,
            'direction': direction
        })

    def on_message(self, ws, message):
        data = json.loads(message)
        msg_type = data.get('type')
        
        if msg_type == 'CONNECT_ACK':
            self.player_id = data.get('playerId')
            self.reconnect_token = data.get('identifierToken')
        elif msg_type == 'GAME_STATE_UPDATE':
            self.handle_game_state(data)

    def send(self, message):
        self.ws.send(json.dumps(message))
```

---

## Best Practices

### 1. Connection Management

- **Store reconnect token** persistently (localStorage, cookies)
- **Implement reconnection logic** with exponential backoff
- **Handle connection timeouts** gracefully
- **Ping/pong** for keep-alive (if needed)

### 2. State Management

- **Maintain local game state** from `GAME_STATE_UPDATE` events
- **Validate actions client-side** before sending (better UX)
- **Handle race conditions** (action sent but turn already changed)
- **Synchronize with server** state on reconnection

### 3. Error Handling

- **Display ACTION_ERROR messages** to user
- **Retry logic** for network failures
- **Graceful degradation** on WebSocket unavailability
- **Log errors** for debugging

### 4. Performance

- **Throttle/debounce** rapid user inputs
- **Efficient state updates** (diff/patch instead of full replace)
- **Web Workers** for heavy computations (pathfinding visualization)
- **Lazy load** game assets

### 5. Security

- **Validate all inputs** before sending
- **Never trust client state** alone
- **Use WSS (secure WebSocket)** in production
- **Sanitize user inputs** (usernames, etc.)

---

## Testing the API

### Using wscat (CLI)

```bash
# Install
npm install -g wscat

# Connect
wscat -c ws://localhost:9000/game

# Send commands interactively
> {"type":"CONNECT","username":"TestPlayer"}
< {"type":"SERVER_INFO",...}
< {"type":"CONNECT_ACK",...}
```

### Using Postman

1. Create new WebSocket Request
2. Enter URL: `ws://localhost:9000/game`
3. Connect
4. Send JSON messages
5. View responses

### Automated Testing

```javascript
// Example with Jest
test('should connect to lobby', async () => {
  const ws = new WebSocket('ws://localhost:9000/game');
  
  await new Promise((resolve) => {
    ws.onopen = resolve;
  });

  ws.send(JSON.stringify({
    type: 'CONNECT',
    username: 'TestPlayer'
  }));

  const response = await new Promise((resolve) => {
    ws.onmessage = (event) => {
      const msg = JSON.parse(event.data);
      if (msg.type === 'CONNECT_ACK') {
        resolve(msg);
      }
    };
  });

  expect(response.playerId).toBeDefined();
  expect(response.identifierToken).toBeDefined();
});
```

---

## Rate Limiting & Quotas

Current implementation has no explicit rate limiting, but:

- **Turn timers** prevent indefinite delays (default: 30s)
- **Connection timeout** for auth (default: 10s)
- **Reconnection window** expires (default: 30s)

For production, consider implementing:
- Commands per second limit
- Concurrent connection limit per IP
- WebSocket message size limit

---

## Versioning

**Current Version**: 1.0.0

Version is communicated in `SERVER_INFO` event:
```json
{
  "protocolVersion": "1.0.0"
}
```

Clients should verify compatibility and handle version mismatches gracefully.

---

## Further Reading

- [Complete AsyncAPI Specification](websocket-protocol.yaml)
- [Architecture Documentation](ARCHITECTURE.md)
- [Configuration Guide](CONFIGURATION.md)
- [WebSocket RFC 6455](https://tools.ietf.org/html/rfc6455)
- [JSON Schema](https://json-schema.org/)

