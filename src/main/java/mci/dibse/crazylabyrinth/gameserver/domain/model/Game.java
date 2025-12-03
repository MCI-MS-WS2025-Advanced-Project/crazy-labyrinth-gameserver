package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.event.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents a Crazy Labyrinth game instance, including board, players, and game state.
 * <p>
 * This is a rich domain entity that encapsulates all game logic and enforces business rules.
 * Manages turn order, player actions, game status, and winner determination.
 * </p>
 */
public class Game {

    /** Unique identifier for the game instance. */
    private final String id = UUID.randomUUID().toString();

    /** The game board. */
    private final Board board;

    /** List of players in the game. */
    private final List<Player> players;

    /** Index for fast player lookup by ID - improves performance from O(n) to O(1). */
    private final java.util.Map<String, Player> playerIndex = new java.util.HashMap<>();

    /** Current game status (LOBBY, IN_PROGRESS, FINISHED). */
    private GameStatus status = GameStatus.LOBBY;

    /** Current turn phase (WAITING_FOR_PUSH, WAITING_FOR_MOVE, etc.). */
    private TurnState turnState = TurnState.WAITING_FOR_PUSH;

    /** The winning player, if the game is finished. */
    private Player winner;

    /** Index of the current player in the players list. */
    private int currentPlayerIndex = 0;

    /** Domain events that have occurred during this aggregate's operations. */
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    /**
     * Constructs a Game instance with the given board and players.
     * @param board the game board
     * @param players the list of players
     */
    public Game(Board board, List<Player> players) {
        this.board = board;
        this.players = players;
        // Build player index for fast lookups
        if (players != null) {
            for (Player player : players) {
                playerIndex.put(player.getId(), player);
            }
        }
    }

    // Getters

    public String getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public GameStatus getStatus() {
        return status;
    }

    public TurnState getTurnState() {
        return turnState;
    }

    public Player getWinner() {
        return winner;
    }

    /**
     * Returns all domain events that have occurred and clears the list.
     * @return list of domain events
     */
    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    /**
     * Clears all domain events from the aggregate.
     */
    public void clearDomainEvents() {
        domainEvents.clear();
    }

    /**
     * Registers a domain event.
     * @param event the domain event to register
     */
    private void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * Starts the game: randomizes turn order, sets status to IN_PROGRESS, and resets turn state.
     */
    public void start() {
        // Randomize turn order
        Collections.shuffle(players);

        this.currentPlayerIndex = 0;
        this.status = GameStatus.IN_PROGRESS;
        this.turnState = TurnState.WAITING_FOR_PUSH;

        registerEvent(new GameStartedEvent(id));
    }

    /**
     * Advances to the next player's turn and resets the turn phase.
     */
    private void nextTurn() {
        String previousPlayerId = getCurrentPlayer() != null ? getCurrentPlayer().getId() : null;

        // Cycle to next player
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % players.size();

        // Reset phase for the new player
        this.turnState = TurnState.WAITING_FOR_PUSH;

        String currentPlayerId = getCurrentPlayer() != null ? getCurrentPlayer().getId() : null;
        registerEvent(new TurnAdvancedEvent(id, previousPlayerId, currentPlayerId));
    }

    /**
     * Returns the current player whose turn it is.
     * @return the current Player, or null if no players exist
     */
    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    /**
     * Checks if the given player ID matches the current player.
     * @param playerId the player ID to check
     * @return true if the player is the current player, false otherwise
     */
    public boolean isCurrentPlayer(String playerId) {
        return getCurrentPlayer().getId().equals(playerId);
    }

    /**
     * Finds and returns the player with the given ID.
     * Uses index for O(1) lookup performance.
     * @param playerId the player ID to look up
     * @return the Player with the specified ID
     * @throws GameException.GeneralGameException if not found
     */
    public Player getPlayer(String playerId) {
        Player player = playerIndex.get(playerId);
        if (player == null) {
            throw new GameException.GeneralGameException("Player not found: " + playerId);
        }
        return player;
    }

    /**
     * Swaps the positions of two players by their IDs.
     * @param p1Id the first player's ID
     * @param p2Id the second player's ID
     */
    public void executeSwap(String p1Id, String p2Id) {
        Player p1 = getPlayer(p1Id);
        Player p2 = getPlayer(p2Id);

        Coordinates temp = p1.getCurrentPosition();
        p1.moveTo(p2.getCurrentPosition());
        p2.moveTo(temp);
    }

    /**
     * Validates that the game is in a running state.
     * @throws GameException if game is not initialized, not started, or finished
     */
    public void ensureGameIsRunning() {
        if (status == GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Game has not started yet. Please wait for the admin.");
        }
        if (status == GameStatus.FINISHED) {
            throw new GameException.GeneralGameException("Game is finished.");
        }
    }

    /**
     * Validates that it's the specified player's turn.
     * @param playerId the player ID to validate
     * @throws GameException.NotYourTurnException if it's not the player's turn
     */
    public void ensureIsPlayerTurn(String playerId) {
        if (!isCurrentPlayer(playerId)) {
            throw new GameException.NotYourTurnException("It is not your turn!");
        }
    }

    /**
     * Validates that the game is in the required turn state.
     * @param requiredState the required turn state
     * @throws GameException if the game is in the wrong phase
     */
    public void ensureTurnState(TurnState requiredState) {
        if (requiredState != null && turnState != requiredState) {
            throw new GameException.GeneralGameException("Wrong phase. Expected: " + requiredState);
        }
    }

    /**
     * Validates that the game is in the lobby state.
     * @throws GameException if game has already started or finished
     */
    public void ensureInLobby() {
        if (status != GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Game has already started or finished.");
        }
    }

    /**
     * Validates that the player is the admin.
     * @param playerId the player ID to check
     * @throws GameException if the player is not the admin
     */
    public void ensurePlayerIsAdmin(String playerId) {
        Player player = getPlayer(playerId);
        if (!player.isAdmin()) {
            throw new GameException.GeneralGameException("Only the admin can start the game.");
        }
    }

    /**
     * Validates that there are enough players to start the game.
     * @throws GameException if there are fewer than 2 players
     */
    public void ensureMinimumPlayers() {
        if (players.size() < 2) {
            throw new GameException.GeneralGameException("Need at least 2 players to start.");
        }
    }

    /**
     * Executes a tile push action for the current player.
     * Updates board state and all player positions affected by the shift.
     * @param playerId the ID of the player performing the push
     * @param rowOrColIndex the row or column index to push
     * @param direction the direction to push
     * @param tileEntrances the new entrance configuration for the spare tile
     * @throws GameException if validation fails
     */
    public void executePush(String playerId, int rowOrColIndex, Direction direction, List<Direction> tileEntrances) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        board.shift(rowOrColIndex, direction, tileEntrances);

        for (Player player : players) {
            player.updatePositionAfterBoardShift(rowOrColIndex, direction, board.getRows(), board.getCols());
        }

        turnState = TurnState.WAITING_FOR_MOVE;

        registerEvent(new BoardShiftedEvent(id, playerId, rowOrColIndex, direction));
        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Executes a pawn move action for the current player.
     * Handles tile interaction (treasure collection and bonus pickup).
     * Checks for win condition and finishes game if player has won.
     * @param playerId the ID of the player performing the move
     * @param targetCoordinates the target coordinates to move to
     * @param pathValidator function to validate the path (injected to avoid infrastructure dependency)
     * @throws GameException if validation fails
     */
    public void executeMove(String playerId, Coordinates targetCoordinates, PathValidator pathValidator) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_MOVE);

        Player player = getCurrentPlayer();
        Coordinates fromPosition = player.getCurrentPosition();

        if (!fromPosition.equals(targetCoordinates)) {
            if (!pathValidator.isPathValid(board, fromPosition, targetCoordinates)) {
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

        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Executes the Beam bonus, allowing the player to teleport to any tile.
     * Checks for win condition and finishes game if player has won.
     * @param playerId the ID of the player using the bonus
     * @param targetCoordinates the target coordinates to beam to
     * @throws GameException if validation fails or bonus not available
     */
    public void executeBeamBonus(String playerId, Coordinates targetCoordinates) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player player = getCurrentPlayer();

        if (!player.useBonus(BonusType.BEAM)) {
            throw new GameException.BonusNotAvailableException("You do not have a Beam bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.BEAM));

        board.getTileAt(targetCoordinates);
        player.moveTo(targetCoordinates);

        registerEvent(new PlayerMovedEvent(id, playerId, player.getCurrentPosition(), targetCoordinates));

        handleTileInteraction(player, targetCoordinates);

        // Check win condition - game finishes itself when player wins
        if (player.hasWon()) {
            finishWithCurrentPlayerAsWinner();
        }

        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Executes the Swap bonus, swapping positions with another player.
     * Checks for win condition and finishes game if player has won.
     * @param playerId the ID of the player using the bonus
     * @param targetPlayerId the ID of the player to swap with
     * @throws GameException if validation fails or bonus not available
     */
    public void executeSwapBonus(String playerId, String targetPlayerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player actor = getCurrentPlayer();

        if (!actor.useBonus(BonusType.SWAP)) {
            throw new GameException.BonusNotAvailableException("No Swap bonus available.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.SWAP));

        executeSwap(playerId, targetPlayerId);

        Player targetPlayer = getPlayer(targetPlayerId);
        registerEvent(new PlayerMovedEvent(id, playerId, actor.getCurrentPosition(), targetPlayer.getCurrentPosition()));

        handleTileInteraction(actor, actor.getCurrentPosition());

        // Check win condition - game finishes itself when player wins
        if (actor.hasWon()) {
            finishWithCurrentPlayerAsWinner();
        }

        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Executes the Push Fixed bonus, allowing pushing a normally fixed row/column.
     * @param playerId the ID of the player using the bonus
     * @param rowOrColIndex the row or column index to push
     * @param direction the direction to push
     * @param tileEntrances the new entrance configuration for the spare tile
     * @throws GameException if validation fails or bonus not available
     */
    public void executePushFixedBonus(String playerId, int rowOrColIndex, Direction direction, List<Direction> tileEntrances) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_PUSH);

        Player player = getCurrentPlayer();

        if (!player.useBonus(BonusType.PUSH_FIXED)) {
            throw new GameException.BonusNotAvailableException("No Push Fixed bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.PUSH_FIXED));

        board.shiftForce(rowOrColIndex, direction, tileEntrances);

        for (Player p : players) {
            p.updatePositionAfterBoardShift(rowOrColIndex, direction, board.getRows(), board.getCols());
        }

        turnState = TurnState.WAITING_FOR_MOVE;

        registerEvent(new BoardShiftedEvent(id, playerId, rowOrColIndex, direction));
        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Executes the Push Twice bonus, allowing the player to push again.
     * @param playerId the ID of the player using the bonus
     * @throws GameException if validation fails or bonus not available
     */
    public void executePushTwiceBonus(String playerId) {
        ensureGameIsRunning();
        ensureIsPlayerTurn(playerId);
        ensureTurnState(TurnState.WAITING_FOR_MOVE);

        Player player = getCurrentPlayer();

        if (!player.tryUseBonus(BonusType.PUSH_TWICE)) {
            throw new GameException.BonusNotAvailableException("No Push Twice bonus.");
        }

        registerEvent(new BonusUsedEvent(id, playerId, BonusType.PUSH_TWICE));

        turnState = TurnState.WAITING_FOR_PUSH;
        registerEvent(new GameStateChangedEvent(id));
    }

    /**
     * Handles tile interaction when a player lands on a tile.
     * Manages treasure collection and bonus pickup.
     * @param player the player landing on the tile
     * @param coordinates the coordinates of the tile
     */
    private void handleTileInteraction(Player player, Coordinates coordinates) {
        Tile tile = board.getTileAt(coordinates);

        Treasure foundTreasure = tile.getTreasure();
        Treasure nextTarget = player.checkTreasureOnTile(foundTreasure);

        // If nextTarget is not null, it means a treasure was collected
        if (nextTarget != null || (foundTreasure != null && player.getTreasuresFound().contains(foundTreasure))) {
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
     * Checks if the current player has won the game.
     * @return true if the current player has won, false otherwise
     */
    public boolean hasCurrentPlayerWon() {
        return getCurrentPlayer() != null && getCurrentPlayer().hasWon();
    }

    /**
     * Finishes the game with the current player as winner.
     * Business rule: Called when a player achieves the win condition (all treasures + home).
     * Sets the game status to FINISHED and records the current player as winner.
     */
    public void finishWithCurrentPlayerAsWinner() {
        Player winner = getCurrentPlayer();
        this.status = GameStatus.FINISHED;
        this.winner = winner;
        registerEvent(new GameFinishedEvent(id, winner != null ? winner.getId() : null));
    }

    /**
     * Finishes the game early due to time expiration.
     * Business rule: Player with the most treasures found wins.
     * If there's a tie, the first player found with max treasures wins.
     * Sets the game status to FINISHED and records the winner.
     */
    public void finishGameEarly() {
        Player winner = players.stream()
                .max(java.util.Comparator.comparingInt(p -> p.getTreasuresFound().size()))
                .orElse(null);

        this.status = GameStatus.FINISHED;
        this.winner = winner;
        registerEvent(new GameFinishedEvent(id, winner != null ? winner.getId() : null));
    }

    /**
     * Checks if all players are AI-controlled.
     * @return true if all players are AI-controlled, false otherwise
     */
    public boolean areAllPlayersAiControlled() {
        return players.stream().allMatch(Player::isAiControlled);
    }

    /**
     * Toggles AI control for a specific player and raises a domain event.
     * Does not trigger game state update - only notifies about disconnection.
     * Subsequent AI actions will trigger their own game state updates.
     * @param playerId the ID of the player to toggle AI control for
     * @param enabled true to enable AI, false to disable
     */
    public void toggleAiControl(String playerId, boolean enabled) {
        Player player = getPlayer(playerId);
        player.setAiControlled(enabled);
        registerEvent(new PlayerAiControlToggledEvent(id, playerId, enabled));
    }

    /**
     * Cancels the game when all players are AI-controlled and raises a domain event.
     * Sets the game status to FINISHED without a winner.
     */
    public void cancel() {
        this.status = GameStatus.FINISHED;
        this.winner = null;
        registerEvent(new GameCancelledEvent(id, "All players are AI-controlled"));
        registerEvent(new GameStateChangedEvent(id));
    }

    // ========== Lobby Management Operations ==========

    /**
     * Adds a player to the lobby.
     * This method maintains aggregate boundaries by controlling player addition.
     * @param player the player to add
     * @throws GameException if game is not in lobby state
     */
    public void addPlayer(Player player) {
        ensureInLobby();
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.players.add(player);
        playerIndex.put(player.getId(), player);
    }

    /**
     * Removes a player from the lobby by player ID.
     * Automatically promotes a new admin if the removed player was admin.
     * @param playerId the ID of the player to remove
     * @return true if player was removed, false if not found
     * @throws GameException if game is not in lobby state
     */
    public boolean removePlayerFromLobby(String playerId) {
        ensureInLobby();

        Player playerToRemove = players.stream()
            .filter(p -> p.getId().equals(playerId))
            .findFirst()
            .orElse(null);

        if (playerToRemove == null) {
            return false;
        }

        boolean wasAdmin = playerToRemove.isAdmin();
        boolean removed = players.remove(playerToRemove);

        playerIndex.remove(playerId);

        // If removed player was admin and there are still players, promote new admin
        if (removed && wasAdmin && !players.isEmpty()) {
            promoteNewAdmin();
        }

        return removed;
    }

    /**
     * Promotes the first player in the list to admin.
     * Private method to maintain encapsulation.
     */
    private void promoteNewAdmin() {
        if (!players.isEmpty()) {
            Player newAdmin = players.get(0);
            newAdmin.setAdmin(true);
        }
    }

    /**
     * Checks if the lobby is empty.
     * @return true if no players in lobby
     */
    public boolean isLobbyEmpty() {
        return players.isEmpty();
    }

    /**
     * Gets the count of players currently in the game/lobby.
     * @return the number of players
     */
    public int getPlayerCount() {
        return players.size();
    }

    // ========== End Lobby Management Operations ==========

    /**
     * Functional interface for path validation.
     * Allows injecting path validation logic without coupling to infrastructure.
     */
    @FunctionalInterface
    public interface PathValidator {
        boolean isPathValid(Board board, Coordinates from, Coordinates to);
    }
}
