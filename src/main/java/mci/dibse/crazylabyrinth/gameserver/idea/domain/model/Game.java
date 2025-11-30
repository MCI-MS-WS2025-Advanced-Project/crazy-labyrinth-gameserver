package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import lombok.Setter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents a Crazy Labyrinth game instance, including board, players, and game state.
 * <p>
 * Manages turn order, player actions, game status, and winner determination.
 * Provides methods for starting the game, advancing turns, player lookup, and swapping positions.
 * </p>
 */
public class Game {

    /** Unique identifier for the game instance. */
    @Getter
    private final String id = UUID.randomUUID().toString();

    /** The game board. */
    @Getter
    private final Board board;

    /** List of players in the game. */
    @Getter
    private final List<Player> players;

    /** Current game status (LOBBY, IN_PROGRESS, FINISHED). */
    @Getter @Setter
    private GameStatus status = GameStatus.LOBBY;

    /** Current turn phase (WAITING_FOR_PUSH, WAITING_FOR_MOVE, etc.). */
    @Getter @Setter
    private TurnState turnState = TurnState.WAITING_FOR_PUSH;

    /** The winning player, if the game is finished. */
    @Getter @Setter
    private Player winner;

    /** Index of the current player in the players list. */
    private int currentPlayerIndex = 0;

    /**
     * Constructs a Game instance with the given board and players.
     * @param board the game board
     * @param players the list of players
     */
    public Game(Board board, List<Player> players) {
        this.board = board;
        this.players = players;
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
    }

    /**
     * Advances to the next player's turn and resets the turn phase.
     */
    public void nextTurn() {
        // Cycle to next player
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % players.size();

        // Reset phase for the new player
        this.turnState = TurnState.WAITING_FOR_PUSH;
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
     * @param playerId the player ID to look up
     * @return the Player with the specified ID
     * @throws GameDomainException.GeneralGameException if not found
     */
    public Player getPlayer(String playerId) {
        return players.stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new GameDomainException.GeneralGameException("Player not found: " + playerId));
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
}