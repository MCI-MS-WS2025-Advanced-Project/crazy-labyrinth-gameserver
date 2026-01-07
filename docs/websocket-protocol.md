# Crazy Labyrinth WebSocket Protocol Specification

This document provides a comprehensive specification of the WebSocket communication protocol, including all commands, events, state machines, and broadcast rules.

## Table of Contents

1. [Connection Lifecycle](#connection-lifecycle)
2. [Game State Machine](#game-state-machine)
3. [Turn State Machine](#turn-state-machine)
4. [Command Reference](#command-reference)
5. [Event Reference](#event-reference)
6. [Complete Flow Diagrams](#complete-flow-diagrams)

---

## Connection Lifecycle

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server

    Note over C,S: WebSocket Connection Established
    S->>C: SERVER_INFO (automatic)

    Note over C,S: Authentication Phase (timeout applies)
    C->>S: CONNECT {username} or {identifierToken}

    alt New Player
        S->>C: CONNECT_ACK {playerId, identifierToken}
        S-->>C: LOBBY_STATE (broadcast to all)
    else Reconnecting Player (game in progress)
        S->>C: CONNECT_ACK {playerId, identifierToken}
        S->>C: GAME_STATE_UPDATE (to reconnecting player only)
        S-->>C: PLAYER_UPDATED (broadcast to all)
    else Error
        S->>C: ACTION_ERROR {errorCode, message}
    end

    Note over C,S: Session Active - Commands Allowed

    C->>S: DISCONNECT
    Note over C,S: WebSocket Connection Closed
```

---

## Game State Machine

```mermaid
stateDiagram-v2
    [*] --> LOBBY: First player connects

    LOBBY --> LOBBY: Player connects/disconnects
    LOBBY --> IN_PROGRESS: START_GAME (admin only, 2+ players)

    IN_PROGRESS --> IN_PROGRESS: Gameplay commands
    IN_PROGRESS --> LOBBY: Game ends (winner/timer)
    IN_PROGRESS --> LOBBY: All players disconnect

    note right of LOBBY
        Allowed Commands:
        - CONNECT (new players)
        - DISCONNECT
        - TOGGLE_AI
        - START_GAME (admin only)
    end note

    note right of IN_PROGRESS
        Allowed Commands:
        - DISCONNECT
        - TOGGLE_AI
        - ROTATE_TILE
        - PUSH_TILE
        - MOVE_PAWN
        - USE_BEAM
        - USE_SWAP
        - USE_PUSH_FIXED
        - USE_PUSH_TWICE
    end note
```

---

## Turn State Machine

```mermaid
stateDiagram-v2
    [*] --> WAITING_FOR_PUSH: Game starts / Turn begins

    WAITING_FOR_PUSH --> WAITING_FOR_PUSH: ROTATE_TILE
    WAITING_FOR_PUSH --> WAITING_FOR_MOVE: PUSH_TILE
    WAITING_FOR_PUSH --> WAITING_FOR_MOVE: USE_PUSH_FIXED (bonus)
    WAITING_FOR_PUSH --> WAITING_FOR_MOVE: USE_BEAM (bonus, may win)
    WAITING_FOR_PUSH --> WAITING_FOR_MOVE: USE_SWAP (bonus, may win)

    WAITING_FOR_MOVE --> WAITING_FOR_PUSH: USE_PUSH_TWICE (bonus)
    WAITING_FOR_MOVE --> WAITING_FOR_PUSH: MOVE_PAWN → next turn
    WAITING_FOR_MOVE --> [*]: MOVE_PAWN → player wins

    note right of WAITING_FOR_PUSH
        Current Player Can:
        - ROTATE_TILE (unlimited)
        - PUSH_TILE (required)
        - USE_BEAM (optional)
        - USE_SWAP (optional)
        - USE_PUSH_FIXED (optional)
    end note

    note right of WAITING_FOR_MOVE
        Current Player Can:
        - MOVE_PAWN (required)
        - USE_PUSH_TWICE (optional)
    end note
```

---

## Command Reference

### Command Validity Matrix

```mermaid
flowchart TB
    subgraph "Pre-Authentication"
        CONNECT[CONNECT]
    end

    subgraph "Lobby Phase (GameStatus = LOBBY)"
        DISCONNECT_L[DISCONNECT]
        TOGGLE_AI_L[TOGGLE_AI]
        START_GAME[START_GAME]
    end

    subgraph "In-Game Phase (GameStatus = IN_PROGRESS)"
        DISCONNECT_G[DISCONNECT]
        TOGGLE_AI_G[TOGGLE_AI]

        subgraph "WAITING_FOR_PUSH (Current Player Only)"
            ROTATE[ROTATE_TILE]
            PUSH[PUSH_TILE]
            BEAM[USE_BEAM]
            SWAP[USE_SWAP]
            PUSH_FIXED[USE_PUSH_FIXED]
        end

        subgraph "WAITING_FOR_MOVE (Current Player Only)"
            MOVE[MOVE_PAWN]
            PUSH_TWICE[USE_PUSH_TWICE]
        end
    end

    CONNECT --> |Success| DISCONNECT_L
    CONNECT --> |Reconnect| DISCONNECT_G
```

### Detailed Command Specifications

#### CONNECT
```
Allowed: Before authentication (within auth timeout)
Blocked: Already authenticated, lobby full, game in progress (without token)
Triggers: CONNECT_ACK (to sender), LOBBY_STATE (broadcast)
```

#### DISCONNECT
```
Allowed: Always (when authenticated)
Blocked: Never
Triggers (Lobby): LOBBY_STATE (broadcast to remaining)
Triggers (Game): PLAYER_UPDATED (broadcast - player marked as AI-controlled)
```

#### START_GAME
```
Allowed: GameStatus=LOBBY, sender is admin, 2+ players
Blocked: Not admin, <2 players, game already started
Triggers: GAME_STARTED (broadcast), NEXT_TREASURE (to each player)
```

#### TOGGLE_AI
```
Allowed: Always (when authenticated and game exists)
Blocked: Game not initialized
Triggers: PLAYER_UPDATED (broadcast) OR LOBBY_STATE (broadcast in lobby)
```

#### ROTATE_TILE
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_PUSH, sender is current player
Blocked: Not your turn, wrong phase, game not started
Triggers: GAME_STATE_UPDATE (broadcast)
```

#### PUSH_TILE
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_PUSH, sender is current player
Blocked: Not your turn, wrong phase, invalid row/col, game not started
Triggers: GAME_STATE_UPDATE (broadcast)
State Change: TurnState → WAITING_FOR_MOVE
```

#### MOVE_PAWN
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_MOVE, sender is current player
Blocked: Not your turn, wrong phase, invalid path, position occupied
Triggers: GAME_STATE_UPDATE (broadcast), optionally NEXT_TREASURE (to player)
State Change: TurnState → WAITING_FOR_PUSH (next player's turn)
Special: If player wins → GAME_STATE_UPDATE, GAME_OVER (broadcast), LOBBY_STATE (broadcast)
```

#### USE_BEAM
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_PUSH, sender has BEAM bonus
Blocked: Not your turn, wrong phase, no bonus, target occupied
Triggers: GAME_STATE_UPDATE (broadcast), optionally NEXT_TREASURE
State Change: TurnState → WAITING_FOR_MOVE
Special: If player wins → GAME_OVER flow
```

#### USE_SWAP
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_PUSH, sender has SWAP bonus
Blocked: Not your turn, wrong phase, no bonus, invalid target player
Triggers: GAME_STATE_UPDATE (broadcast), optionally NEXT_TREASURE
State Change: TurnState → WAITING_FOR_MOVE
Special: If player wins → GAME_OVER flow
```

#### USE_PUSH_FIXED
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_PUSH, sender has PUSH_FIXED bonus
Blocked: Not your turn, wrong phase, no bonus
Triggers: GAME_STATE_UPDATE (broadcast)
State Change: TurnState → WAITING_FOR_MOVE
```

#### USE_PUSH_TWICE
```
Allowed: GameStatus=IN_PROGRESS, TurnState=WAITING_FOR_MOVE, sender has PUSH_TWICE bonus
Blocked: Not your turn, wrong phase, no bonus
Triggers: GAME_STATE_UPDATE (broadcast)
State Change: TurnState → WAITING_FOR_PUSH
```

---

## Event Reference

### Event Distribution Matrix

| Event | Trigger | Recipients |
|-------|---------|------------|
| SERVER_INFO | WebSocket connected | Connecting client only |
| CONNECT_ACK | CONNECT success | Connecting client only |
| LOBBY_STATE | Player join/leave lobby, return from game | All connected clients |
| GAME_STARTED | START_GAME success | All connected clients |
| GAME_STATE_UPDATE | Any gameplay action | All connected clients |
| PLAYER_UPDATED | AI toggle, disconnect during game | All connected clients |
| NEXT_TREASURE | Treasure collected | Affected player only |
| ACHIEVEMENT_UNLOCKED | Achievement earned | All connected clients |
| GAME_OVER | Game ends (win/timer) | All connected clients |
| ACTION_ERROR | Command validation fails | Requesting client only |

### Event Flow Diagram

```mermaid
flowchart LR
    subgraph "Unicast Events (Single Client)"
        SERVER_INFO
        CONNECT_ACK
        NEXT_TREASURE
        ACTION_ERROR
        GAME_STATE_RECONNECT[GAME_STATE_UPDATE<br/>on reconnect]
    end

    subgraph "Broadcast Events (All Clients)"
        LOBBY_STATE
        GAME_STARTED
        GAME_STATE_UPDATE
        PLAYER_UPDATED
        ACHIEVEMENT_UNLOCKED
        GAME_OVER
    end
```

---

## Complete Flow Diagrams

### Lobby to Game Start Flow

```mermaid
sequenceDiagram
    participant P1 as Player 1 (Admin)
    participant P2 as Player 2
    participant S as Server
    participant All as All Clients

    Note over P1,All: Lobby Phase

    P1->>S: CONNECT {username: "Alice"}
    S->>P1: CONNECT_ACK {playerId, token}
    S-->>All: LOBBY_STATE [{Alice, admin=true}]

    P2->>S: CONNECT {username: "Bob"}
    S->>P2: CONNECT_ACK {playerId, token}
    S-->>All: LOBBY_STATE [{Alice, admin=true}, {Bob}]

    P1->>S: START_GAME {config}
    S-->>All: GAME_STARTED {board, players, currentPlayer, turnState=WAITING_FOR_PUSH}
    S->>P1: NEXT_TREASURE {treasure}
    S->>P2: NEXT_TREASURE {treasure}

    Note over P1,All: Game In Progress
```

### Complete Turn Flow

```mermaid
sequenceDiagram
    participant CP as Current Player
    participant OP as Other Players
    participant S as Server
    participant All as All Clients

    Note over CP,All: Turn Start (WAITING_FOR_PUSH)

    rect rgb(240, 248, 255)
        Note over CP,S: Optional: Rotate tile(s)
        CP->>S: ROTATE_TILE
        S-->>All: GAME_STATE_UPDATE {spareTile rotated}
    end

    rect rgb(255, 248, 240)
        Note over CP,S: Required: Push tile
        CP->>S: PUSH_TILE {row/col, direction}
        S-->>All: GAME_STATE_UPDATE {board shifted, turnState=WAITING_FOR_MOVE}
    end

    Note over CP,All: Phase Changed (WAITING_FOR_MOVE)

    rect rgb(240, 255, 240)
        Note over CP,S: Required: Move pawn
        CP->>S: MOVE_PAWN {targetCoordinates}

        alt Treasure Collected
            S->>CP: NEXT_TREASURE {nextTreasure}
        end

        alt Player Wins
            S-->>All: GAME_STATE_UPDATE
            S-->>All: GAME_OVER {winner, rankings}
            S-->>All: LOBBY_STATE (return to lobby)
        else Continue Game
            S-->>All: GAME_STATE_UPDATE {nextPlayer, turnState=WAITING_FOR_PUSH}
        end
    end
```

### Bonus Usage Flows

```mermaid
sequenceDiagram
    participant CP as Current Player
    participant S as Server
    participant All as All Clients

    Note over CP,All: Bonus: BEAM (teleport anywhere)
    rect rgb(230, 230, 250)
        Note right of CP: Phase: WAITING_FOR_PUSH
        CP->>S: USE_BEAM {targetCoordinates}
        S-->>All: GAME_STATE_UPDATE {player moved, turnState=WAITING_FOR_MOVE}
        Note right of CP: Phase: WAITING_FOR_MOVE
    end

    Note over CP,All: Bonus: SWAP (swap with another player)
    rect rgb(255, 230, 230)
        Note right of CP: Phase: WAITING_FOR_PUSH
        CP->>S: USE_SWAP {targetPlayerId}
        S-->>All: GAME_STATE_UPDATE {positions swapped, turnState=WAITING_FOR_MOVE}
        Note right of CP: Phase: WAITING_FOR_MOVE
    end

    Note over CP,All: Bonus: PUSH_FIXED (push immovable row/col)
    rect rgb(230, 255, 230)
        Note right of CP: Phase: WAITING_FOR_PUSH
        CP->>S: USE_PUSH_FIXED {row/col, direction}
        S-->>All: GAME_STATE_UPDATE {board shifted, turnState=WAITING_FOR_MOVE}
        Note right of CP: Phase: WAITING_FOR_MOVE
    end

    Note over CP,All: Bonus: PUSH_TWICE (push again after moving)
    rect rgb(255, 255, 230)
        Note right of CP: Phase: WAITING_FOR_MOVE
        CP->>S: USE_PUSH_TWICE
        S-->>All: GAME_STATE_UPDATE {turnState=WAITING_FOR_PUSH}
        Note right of CP: Phase: WAITING_FOR_PUSH (can push again!)
    end
```

### Lobby Disconnection Flow

```mermaid
sequenceDiagram
    participant P1 as Player 1 (Admin)
    participant P2 as Player 2
    participant P3 as Player 3
    participant S as Server
    participant All as All Clients

    Note over P1,All: Lobby with 3 players

    rect rgb(255, 240, 240)
        Note over P2,S: Non-Admin Player Disconnects
        P2--xS: Connection Lost / DISCONNECT
        S-->>All: LOBBY_STATE [{P1: admin}, {P3}]
        Note over S: Player removed from lobby
        Note over S: Token invalidated
    end

    rect rgb(255, 230, 200)
        Note over P1,S: Admin Player Disconnects
        P1--xS: Connection Lost / DISCONNECT
        Note over S: Reassign admin to next player
        S-->>All: LOBBY_STATE [{P3: admin}]
        Note over S: P3 is now admin
    end

    rect rgb(255, 200, 200)
        Note over P3,S: Last Player Disconnects
        P3--xS: Connection Lost / DISCONNECT
        Note over S: Lobby destroyed
        Note over S: No events sent (no recipients)
    end
```

### In-Game Disconnection and Reconnection Flow

```mermaid
sequenceDiagram
    participant P as Player
    participant S as Server
    participant All as All Clients

    Note over P,All: During Game - Player Disconnects
    P--xS: Connection Lost
    S-->>All: PLAYER_UPDATED {player: AI-controlled, disconnected}
    Note over S: Start reconnection timeout
    Note over S: AI takes over player's turns

    rect rgb(200, 255, 200)
        Note over P,All: Player Reconnects (within timeout)
        P->>S: CONNECT {identifierToken}
        S->>P: CONNECT_ACK {playerId, token}
        S->>P: GAME_STATE_UPDATE (full game state)
        S-->>All: PLAYER_UPDATED {player: human-controlled, connected}
        Note over S: Cancel reconnection timeout
    end

    rect rgb(255, 200, 200)
        Note over P,All: Timeout Expires (player didn't reconnect)
        Note over S: Invalidate player's token
        Note over S: Player remains AI-controlled for game duration
    end
```

### Disconnection Comparison

| Aspect | Lobby Phase | In-Game Phase |
|--------|-------------|---------------|
| Player removed? | Yes | No (stays in game) |
| AI takeover? | N/A | Yes |
| Reconnection possible? | No (must rejoin as new player) | Yes (with identifierToken) |
| Reconnection timeout? | No | Yes |
| Token invalidated? | Immediately | After timeout expires |
| Admin reassignment? | Yes (if admin left) | No (admin role not relevant) |
| Event broadcast | LOBBY_STATE | PLAYER_UPDATED |

### Game End Flows

```mermaid
flowchart TB
    subgraph "Win Condition"
        A[Player collects all treasures] --> B[Player returns to start]
        B --> C[GAME_STATE_UPDATE broadcast]
        C --> D[GAME_OVER broadcast with rankings]
        D --> E[LOBBY_STATE broadcast]
    end

    subgraph "Timer Expiration"
        F[Game timer expires] --> G[GAME_STATE_UPDATE broadcast]
        G --> H[Determine winner by most treasures]
        H --> I[GAME_OVER broadcast with rankings]
        I --> J[LOBBY_STATE broadcast]
    end

    subgraph "All Players Disconnect"
        K[Last player disconnects] --> L[Game cancelled]
        L --> M[Cleanup - no events sent]
    end
```

---

## Error Handling

### Error Codes

| Error Code | Trigger Condition |
|------------|-------------------|
| INVALID_COMMAND | Malformed JSON, unknown command type |
| PLAYER_NOT_CONNECTED | Command sent before CONNECT |
| NOT_YOUR_TURN | Gameplay command from non-current player |
| INVALID_MOVE | Invalid path, occupied destination |
| INVALID_PUSH | Invalid row/col index, direction |
| BONUS_NOT_AVAILABLE | Bonus command without required bonus |
| LOBBY_FULL | CONNECT when lobby at max capacity |
| GAME_ALREADY_STARTED | CONNECT without token when game in progress |
| NOT_ADMIN | START_GAME from non-admin player |
| USERNAME_TAKEN | CONNECT with duplicate username |
| PLAYER_NOT_FOUND | Invalid player reference |
| GENERAL | Unexpected server error |

### Error Response Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server

    C->>S: Invalid Command
    S->>C: ACTION_ERROR {errorCode, message}
    Note over C: Command rejected, state unchanged
    Note over S: No broadcast to other clients
```

---

## State Summary Table

| Game State | Turn State | Valid Commands (Current Player) | Valid Commands (Any Player) |
|------------|------------|--------------------------------|----------------------------|
| LOBBY | N/A | START_GAME (admin) | CONNECT, DISCONNECT, TOGGLE_AI |
| IN_PROGRESS | WAITING_FOR_PUSH | ROTATE_TILE, PUSH_TILE, USE_BEAM, USE_SWAP, USE_PUSH_FIXED | DISCONNECT, TOGGLE_AI |
| IN_PROGRESS | WAITING_FOR_MOVE | MOVE_PAWN, USE_PUSH_TWICE | DISCONNECT, TOGGLE_AI |

---

## Timer Events (Server-Initiated)

```mermaid
flowchart LR
    subgraph "Auth Timeout"
        AT[Connection established] --> ATC{Auth timeout}
        ATC -->|No CONNECT| ATD[Connection closed]
    end

    subgraph "Turn Timer"
        TT[Turn starts] --> TTC{Turn timeout}
        TTC -->|No action| TTD[Player disconnected]
        TTD --> TTE[AI takes over]
    end

    subgraph "Game Timer"
        GT[Game starts] --> GTC{Game timeout}
        GTC -->|Time up| GTD[Game ends early]
        GTD --> GTE[Winner by most treasures]
    end
```
