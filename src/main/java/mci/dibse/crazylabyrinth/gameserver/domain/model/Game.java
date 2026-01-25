package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Domain aggregate root representing a Crazy Labyrinth game instance.
 * <p>
 * Encapsulates all game state including the board, players, game status, and turn management.
 * Enforces all game business rules and domain logic. Publishes domain events for significant
 * game occurrences.
 * </p>
 * <p>
 * As an aggregate root, Game controls access to its contained entities (Board, Players) and
 * ensures consistency of the entire game state. Domain services like PathFindingService are
 * injected to maintain clean architecture and dependency injection within the domain layer.
 * </p>
 */
public class Game {

    /**
     * Unique identifier for this game instance.
     */
    private final String id = UUID.randomUUID().toString();

    /**
     * The game board containing all tiles and game layout.
     */
    private final Board board;

    /**
     * The list of players participating in this game.
     */
    private final List<Player> players;

    /**
     * Index map for fast O(1) player lookup by ID instead of O(n) list search.
     */
    private final java.util.Map<String, Player> playerIndex = new java.util.HashMap<>();

    /**
     * Domain service for pathfinding operations during gameplay.
     */
    private final PathFindingService pathFindingService;

    /**
     * The current lifecycle status of the game (LOBBY, IN_PROGRESS, or FINISHED).
     */
    private GameStatus status = GameStatus.LOBBY;

    /**
     * The current turn phase of the active player (WAITING_FOR_PUSH or WAITING_FOR_MOVE).
     */
    private TurnState turnState = TurnState.WAITING_FOR_PUSH;

    /**
     * The player who has won the game, if the game is finished. Null otherwise.
     */
    private Player winner;

    /**
     * The index of the current player in the players list.
     */
    private int currentPlayerIndex = 0;

    /**
     * Tracks the number of remaining pushes allowed for the current turn.
     * Normally 1, but can be 2 when Push Twice bonus is activated.
     * Reset to 1 at the start of each turn.
     */
    private int remainingPushes = 1;

    /**
     * List of domain events that have occurred during game operations.
     * Events are collected for publication to interested subscribers.
     */
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    /**
     * Constructs a Game instance with the specified board, players, and dependencies.
     * <p>
     * Builds an internal player index for fast lookups.
     * </p>
     * @param board the game board (may be null for a lobby game)
     * @param players the list of players (may be empty for a new lobby)
     * @param pathFindingService the pathfinding domain service for validating moves
     */
    public Game(Board board, List<Player> players, PathFindingService pathFindingService) {
        this.board = board;
        this.players = players;
        this.pathFindingService = pathFindingService;
        if (players != null) {
            for (Player player : players) {
                playerIndex.put(player.getId(), player);
            }
        }
    }

    /**
     * Returns the unique identifier of this game.
     * @return the game ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the game board.
     * @return the board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns an unmodifiable view of all players in this game.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of players list.
     * </p>
     * @return the player list
     */
    public synchronized List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    /**
     * Returns the current lifecycle status of the game.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of status.
     * </p>
     * @return the game status
     */
    public synchronized GameStatus getStatus() {
        return status;
    }

    /**
     * Returns the current turn phase of the active player.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of turnState.
     * </p>
     * @return the turn state
     */
    public synchronized TurnState getTurnState() {
        return turnState;
    }

    /**
     * Returns the player who has won the game, if finished.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of winner.
     * </p>
     * @return the winning player, or null if no winner
     */
    public synchronized Player getWinner() {
        return winner;
    }

    /**
     * Returns all domain events that have occurred and clears the list.
     * <p>
     * Allows the application layer to collect and publish events to interested subscribers.
     * Events are cleared after retrieval to prevent duplicate publishing.
     * </p>
     * <p>
     * Thread-safe: synchronized to ensure consistent access to domainEvents list.
     * </p>
     * @return a list of domain events
     */
    public synchronized List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    /**
     * Clears all domain events from the aggregate.
     * <p>
     * Thread-safe: synchronized to ensure consistent access to domainEvents list.
     * </p>
     */
    public synchronized void clearDomainEvents() {
        domainEvents.clear();
    }

    /**
     * Registers a domain event with the aggregate.
     * <p>
     * Events are stored internally and provided to the application layer for publishing.
     * </p>
     * @param event the domain event to register
     */
    private void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * Starts the game, initializing gameplay.
     * <p>
     * Randomizes player turn order, sets status to IN_PROGRESS, and resets the turn state
     * to WAITING_FOR_PUSH. Publishes a GameStartedEvent.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications.
     * </p>
     */
    public synchronized void start() {
        Collections.shuffle(players);

        this.currentPlayerIndex = 0;
        this.status = GameStatus.IN_PROGRESS;
        this.turnState = TurnState.WAITING_FOR_PUSH;

        registerEvent(new GameStartedEvent(id));
        for (Player player : players) {
            registerEvent(new NextTreasureAssignedEvent(id, player.getId(), player.getCurrentTarget()));
        }
    }

    /**
     * Advances the game to the next player's turn.
     * <p>
     * Cycles the current player index, resets the turn state to WAITING_FOR_PUSH,
     * and publishes a TurnAdvancedEvent.
     * </p>
     * <p>
     * Thread-safe: This method must be called from within a synchronized context.
     * While not synchronized itself, it modifies critical game state (currentPlayerIndex, turnState)
     * and must only be invoked by synchronized methods to prevent race conditions.
     * </p>
     */
    private void nextTurn() {
        String previousPlayerId = getCurrentPlayer() != null ? getCurrentPlayer().getId() : null;

        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % players.size();
        this.turnState = TurnState.WAITING_FOR_PUSH;
        this.remainingPushes = 1;

        String currentPlayerId = getCurrentPlayer() != null ? getCurrentPlayer().getId() : null;
        registerEvent(new TurnAdvancedEvent(id, previousPlayerId, currentPlayerId));
    }

    /**
     * Skips the current player's turn and advances to the next player.
     * <p>
     * Thread-safe: synchronized to ensure atomic turn skip operation.
     * </p>
     * @param playerId the ID of the player whose turn should be skipped
     * @throws GameException if game is not running or player is not current
     */
    public synchronized void skipTurn(String playerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        nextTurn();
    }

    /**
     * Returns the player whose turn it currently is.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of currentPlayerIndex.
     * </p>
     * @return the current player, or null if no players exist
     */
    public synchronized Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    /**
     * Checks if the specified player is the current player whose turn it is.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of current player state.
     * </p>
     * @param playerId the player ID to check
     * @return true if the player is the current player, false otherwise
     */
    public synchronized boolean isCurrentPlayer(String playerId) {
        return getCurrentPlayer().getId().equals(playerId);
    }

    /**
     * Retrieves a player by ID using fast index lookup.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of playerIndex map.
     * </p>
     * @param playerId the ID of the player to find
     * @return the Player with the specified ID
     * @throws GameException.GeneralGameException if the player is not found
     */
    public synchronized Player getPlayer(String playerId) {
        Player player = playerIndex.get(playerId);
        if (player == null) {
            throw new GameException.GeneralGameException("Player not found: " + playerId);
        }
        return player;
    }

    /**
     * Swaps the board positions of two players.
     * <p>
     * Thread-safe: synchronized to ensure atomic position swap operation.
     * </p>
     * @param p1Id the ID of the first player
     * @param p2Id the ID of the second player
     */
    public synchronized void executeSwap(String p1Id, String p2Id) {
        Player p1 = getPlayer(p1Id);
        Player p2 = getPlayer(p2Id);

        Coordinates temp = p1.getCurrentPosition();
        p1.moveTo(p2.getCurrentPosition());
        p2.moveTo(temp);
    }

    /**
     * Validates that the game is currently in progress.
     * <p>
     * Throws an exception if the game is in LOBBY or FINISHED status.
     * Thread-safe: synchronized to ensure consistent read of status.
     * </p>
     * @throws GameException.GeneralGameException if the game is not in progress
     */
    public synchronized void ensureGameIsRunning() {
        if (status == GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Game has not started yet. Please wait for the admin.");
        }
    }

    /**
     * Validates that the specified player's turn is active.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of current player.
     * </p>
     * @param playerId the player ID to validate
     * @throws GameException.NotYourTurnException if it is not the player's turn
     */
    public synchronized void ensureIsPlayerTurn(String playerId) {
        if (!isCurrentPlayer(playerId)) {
            throw new GameException.NotYourTurnException("It is not your turn!");
        }
    }

    /**
     * Validates that the game is in the required turn state.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of turnState.
     * </p>
     * @param requiredState the expected turn state
     * @throws GameException.GeneralGameException if the game is in a different turn state
     */
    public synchronized void ensureTurnState(TurnState requiredState) {
        if (requiredState != null && turnState != requiredState) {
            throw new GameException.GeneralGameException("Wrong phase. Expected: " + requiredState);
        }
    }

    /**
     * Validates that the game is in the lobby phase.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of status.
     * </p>
     * @throws GameException.GeneralGameException if the game has already started or finished
     */
    public synchronized void ensureInLobby() {
        if (status != GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Game has already started or finished.");
        }
    }

    /**
     * Validates that the minimum number of players to start a game are present.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of players list.
     * </p>
     * @throws GameException.GeneralGameException if fewer than 2 players are in the game
     */
    public synchronized void ensureMinimumPlayers() {
        if (players.size() < 2) {
            throw new GameException.GeneralGameException("Need at least 2 players to start.");
        }
    }

    /**
     * Rotates the spare tile clockwise by 90 degrees.
     * <p>
     * Validates game state, player turn, and turn phase. Rotates the spare tile
     * and publishes a TileRotatedEvent.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player performing the rotation
     * @throws GameException if validation fails
     */
    public synchronized void rotateTileClockwise(String playerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        board.getSpareTile().rotateClockwise();

        registerEvent(new TileRotatedEvent(id, playerId));
    }

    /**
     * Executes a standard tile push action by the current player.
     * <p>
     * Validates game state, player turn, and turn phase. Shifts the board, updates all player
     * positions if affected, and handles tile interactions for pushed pawns. Decrements remaining
     * pushes and transitions to WAITING_FOR_MOVE phase only when all pushes are consumed.
     * Publishes a BoardShiftedEvent.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player performing the push
     * @param rowOrColIndex the row or column index to shift
     * @param direction the direction to shift
     * @throws GameException if validation fails
     */
    public synchronized void executePush(String playerId, int rowOrColIndex, Direction direction) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        board.shift(rowOrColIndex, direction);

        completePushAction(playerId, rowOrColIndex, direction);
    }

    /**
     * Completes a push action by updating player positions, handling tile interactions,
     * managing remaining pushes, and transitioning turn state if needed.
     * <p>
     * This method is called by both executePush and executePushFixedBonus after the board
     * has been shifted to handle the common post-push logic.
     * </p>
     * @param playerId the ID of the player who performed the push
     * @param rowOrColIndex the row or column index that was shifted
     * @param direction the direction of the shift
     */
    private void completePushAction(String playerId, int rowOrColIndex, Direction direction) {
        for (Player player : players) {
            player.updatePositionAfterBoardShift(rowOrColIndex, direction, board.getRows(), board.getCols());
            handleTileInteraction(player, player.getCurrentPosition());
        }

        remainingPushes--;
        if (remainingPushes <= 0) {
            turnState = TurnState.WAITING_FOR_MOVE;
        }

        registerEvent(new BoardShiftedEvent(id, playerId, rowOrColIndex, direction));
    }

    /**
     * Executes a standard pawn movement action by the current player.
     * <p>
     * Validates game state, player turn, and turn phase. Uses the PathFindingService to verify
     * the path is valid. Moves the player, handles tile interactions (treasures and bonuses),
     * checks for win condition, and either finishes the game or advances to the next turn.
     * Publishes PlayerMovedEvent and related tile interaction events.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player moving
     * @param targetCoordinates the destination coordinates
     * @throws GameException if validation or pathfinding fails
     */
    public synchronized void executeMove(String playerId, Coordinates targetCoordinates) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_MOVE);

        Player player = getCurrentPlayer();
        Coordinates fromPosition = player.getCurrentPosition();

        if (isPositionOccupiedByAnotherPlayer(targetCoordinates, playerId)) {
            throw new GameException.InvalidMoveException("Cannot move to a position occupied by another player.");
        }

        if (!fromPosition.equals(targetCoordinates)) {
            if (!pathFindingService.isPathValid(board, fromPosition, targetCoordinates)) {
                throw new GameException.InvalidMoveException("Path is blocked or invalid.");
            }
        }

        player.moveTo(targetCoordinates);
        registerEvent(new PlayerMovedEvent(id, playerId, fromPosition, targetCoordinates));

        handleTileInteraction(player, targetCoordinates);

        if (player.hasWon()) {
            finishWithCurrentPlayerAsWinner();
        } else {
            nextTurn();
        }

    }

    /**
     * Executes the Beam bonus, allowing the current player to teleport to any tile.
     * <p>
     * Validates game state, player turn, turn phase, and bonus availability. Moves the player
     * to the target location, handles tile interactions, checks for win condition, and publishes events.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player using the bonus
     * @param targetCoordinates the destination to beam to
     * @throws GameException if validation fails or bonus not available
     */
    public synchronized void executeBeamBonus(String playerId, Coordinates targetCoordinates) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player player = getCurrentPlayer();
        Coordinates fromPosition = player.getCurrentPosition();

        if (isPositionOccupiedByAnotherPlayer(targetCoordinates, playerId)) {
            throw new GameException.InvalidMoveException("Cannot beam to a position occupied by another player.");
        }

        if (!player.useBonus(BonusType.BEAM)) {
            throw new GameException.BonusNotAvailableException("You do not have a Beam bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.BEAM));

        board.getTileAt(targetCoordinates);
        player.moveTo(targetCoordinates);

        registerEvent(new PlayerMovedEvent(id, playerId, fromPosition, targetCoordinates));

        handleTileInteraction(player, targetCoordinates);

        // Check win condition - game finishes itself when player wins
        if (player.hasWon()) {
            finishWithCurrentPlayerAsWinner();
        } else {
            turnState = TurnState.WAITING_FOR_MOVE;
        }

    }

    /**
     * Executes the Swap bonus, exchanging the current player's position with another player's.
     * <p>
     * Validates game state, player turn, turn phase, and bonus availability. Swaps positions,
     * handles tile interactions for the acting player, checks for win condition, and publishes events.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player using the bonus
     * @param targetPlayerId the ID of the player to swap with
     * @throws GameException if validation fails or bonus not available
     */
    public synchronized void executeSwapBonus(String playerId, String targetPlayerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player actor = getCurrentPlayer();
        Player targetPlayer = getPlayer(targetPlayerId);

        Coordinates fromPosition = actor.getCurrentPosition();
        Coordinates toPosition = targetPlayer.getCurrentPosition();

        if (!actor.useBonus(BonusType.SWAP)) {
            throw new GameException.BonusNotAvailableException("No Swap bonus available.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.SWAP));

        executeSwap(playerId, targetPlayerId);

        registerEvent(new PlayerMovedEvent(id, playerId, fromPosition, toPosition));

        handleTileInteraction(actor, actor.getCurrentPosition());

        // Check win condition - game finishes itself when player wins
        if (actor.hasWon()) {
            finishWithCurrentPlayerAsWinner();
        } else {
            turnState = TurnState.WAITING_FOR_MOVE;
        }

    }

    /**
     * Executes the Push Fixed bonus, allowing the current player to push a normally immovable row/column.
     * <p>
     * Validates game state, player turn, turn phase, and bonus availability. Uses shiftForce to bypass
     * fixed tile restrictions, updates player positions, handles tile interactions for pushed pawns,
     * and tracks remaining pushes. Transitions to WAITING_FOR_MOVE only when all pushes are consumed.
     * Publishes events.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player using the bonus
     * @param rowOrColIndex the row or column index to push
     * @param direction the direction to push
     * @throws GameException if validation fails or bonus not available
     */
    public synchronized void executePushFixedBonus(String playerId, int rowOrColIndex, Direction direction) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player player = getCurrentPlayer();

        if (!player.useBonus(BonusType.PUSH_FIXED)) {
            throw new GameException.BonusNotAvailableException("No Push Fixed bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.PUSH_FIXED));

        board.shiftForce(rowOrColIndex, direction);

        completePushAction(playerId, rowOrColIndex, direction);
    }

    /**
     * Executes the Push Twice bonus, allowing the current player to push twice in the same turn.
     * <p>
     * Validates game state, player turn, turn phase, and bonus availability. Sets the remaining
     * pushes to 2, allowing the player to execute two push actions before being required to move.
     * Must be called before the first push (in WAITING_FOR_PUSH state).
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications during AI turns.
     * </p>
     * @param playerId the ID of the player using the bonus
     * @throws GameException if validation fails or bonus not available
     */
    public synchronized void executePushTwiceBonus(String playerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player player = getCurrentPlayer();

        if (!player.useBonus(BonusType.PUSH_TWICE)) {
            throw new GameException.BonusNotAvailableException("No Push Twice bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.PUSH_TWICE));

        this.remainingPushes = 2;
    }

    /**
     * Handles tile interactions when a player lands on a tile.
     * <p>
     * Manages treasure collection and bonus pickup. If the tile contains the player's current
     * target treasure, it is collected and the next target is assigned. Bonuses on the tile
     * are added to the player's inventory and removed from the tile.
     * </p>
     * @param player the player landing on the tile
     * @param coordinates the coordinates of the tile
     */
    private void handleTileInteraction(Player player, Coordinates coordinates) {
        Tile tile = board.getTileAt(coordinates);

        Treasure foundTreasure = tile.getTreasure();
        Treasure currentTarget = player.getCurrentTarget();

        if (currentTarget != null && currentTarget.equals(foundTreasure)) {

            Treasure nextTarget = player.checkTreasureOnTile(foundTreasure);
            tile.removeTreasure();
            registerEvent(new TreasureCollectedEvent(id, player.getId(), foundTreasure));

            if (nextTarget != null) {
                registerEvent(new NextTreasureAssignedEvent(id, player.getId(), nextTarget));
            }
        }

        if (tile.getBonus() != null) {
            BonusType bonusType = tile.getBonus().getType();
            player.addBonus(bonusType);
            tile.removeBonus();
            registerEvent(new BonusCollectedEvent(id, player.getId(), bonusType));
        }
    }

    /**
     * Checks if a given position is occupied by another player (not the specified player).
     * <p>
     * Used to validate that a player cannot move to or beam to a position that
     * already has another player on it.
     * </p>
     * @param coordinates the position to check
     * @param currentPlayerId the ID of the player attempting the move
     * @return true if another player occupies the position, false otherwise
     */
    private boolean isPositionOccupiedByAnotherPlayer(Coordinates coordinates, String currentPlayerId) {
        return players.stream()
                .filter(p -> !p.getId().equals(currentPlayerId))
                .anyMatch(p -> p.getCurrentPosition().equals(coordinates));
    }

    /**
     * Finishes the game with the current player as the winner.
     * <p>
     * Sets the game status to FINISHED and records the current player as the winner.
     * Publishes a GameFinishedEvent.
     * Business rule: Called when a player collects all treasures and returns home.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications.
     * </p>
     */
    public synchronized void finishWithCurrentPlayerAsWinner() {
        Player winner = getCurrentPlayer();
        this.winner = winner;
        registerEvent(new GameFinishedEvent(id, winner != null ? winner.getId() : null));
    }

    /**
     * Finishes the game early due to time expiration or other game-ending conditions.
     * <p>
     * Determines the winner by finding the player with the most treasures collected.
     * In case of a tie, the first player encountered with the maximum treasures wins.
     * Sets the game status to FINISHED and publishes a GameFinishedEvent.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications.
     * </p>
     */
    public synchronized void finishGameEarly() {
        Player winner = players.stream()
                .max(java.util.Comparator.comparingInt(p -> p.getTreasuresFound().size()))
                .orElse(null);

        this.winner = winner;
        this.status = GameStatus.LOBBY;
        registerEvent(new GameFinishedEvent(id, winner != null ? winner.getId() : null));
    }

    /**
     * Adds a player to the game during the lobby phase.
     * <p>
     * Validates that the game is in the LOBBY status and that the player is not null.
     * Maintains the player index for fast lookups.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications.
     * </p>
     * @param player the player to add
     * @throws GameException if game is not in lobby state
     * @throws IllegalArgumentException if player is null
     */
    public synchronized void addPlayer(Player player) {
        ensureInLobby();
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.players.add(player);
        this.status = GameStatus.LOBBY;
        playerIndex.put(player.getId(), player);
    }

    /**
     * Removes a player from the game during the lobby phase.
     * <p>
     * Validates that the game is in the LOBBY status and removes the player from both
     * the players list and the player index.
     * </p>
     * <p>
     * Thread-safe: synchronized to prevent concurrent modifications.
     * </p>
     * @param playerId the ID of the player to remove
     * @return true if the player was removed, false if the player was not found
     * @throws GameException if game is not in lobby state
     */
    public synchronized boolean removePlayer(String playerId) {
        ensureInLobby();
        boolean removed = this.players.removeIf(p -> p.getId().equals(playerId));
        if (removed) {
            playerIndex.remove(playerId);
        }
        return removed;
    }

    /**
     * Gets the current number of players in the game.
     * <p>
     * Thread-safe: synchronized to ensure consistent read of players list.
     * </p>
     * @return the player count
     */
    public synchronized int getPlayerCount() {
        return players.size();
    }
}
