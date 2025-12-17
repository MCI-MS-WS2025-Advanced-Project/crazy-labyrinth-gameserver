package mci.dibse.crazylabyrinth.gameserver.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Factory for creating and initializing game instances in the Crazy Labyrinth game.
 * <p>
 * Handles creation of game lobbies, fully initialized games, and associated setup including
 * board creation, player initialization, and generation of game content (treasures, bonuses).
 * Integrates with BoardFactory and PathFindingService to provide complete game initialization.
 * </p>
 */
@Component
public class GameFactory {

    /**
     * Factory for creating game boards.
     */
    private final BoardFactory boardFactory;

    /**
     * Domain service for pathfinding operations during gameplay.
     */
    private final PathFindingService pathFindingService;

    /**
     * Constructs a GameFactory with the required dependencies.
     * @param boardFactory the factory for creating game boards
     */
    public GameFactory(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
        this.pathFindingService = new PathFindingService();
    }

    /**
     * Creates a new game lobby with no board and an empty player list.
     * <p>
     * The lobby is the initial state where players can join before the game starts.
     * </p>
     * @return a new game lobby instance
     */
    public Game createLobby() {
        return new Game(null, new ArrayList<>(), pathFindingService);
    }

    /**
     * Creates a fully initialized game with a board, players, and game content.
     * <p>
     * Generates treasures and bonuses, creates the board, initializes players with
     * home positions and treasure decks, and returns a ready-to-play game instance.
     * </p>
     * @param lobbyPlayers the list of players joining from the lobby
     * @param rows the number of rows for the game board
     * @param cols the number of columns for the game board
     * @param treasureCount the number of treasures to generate and distribute
     * @param bonusCount the number of bonuses to generate and distribute
     * @return a fully initialized game ready for play
     */
    public Game createInitializedGame(List<Player> lobbyPlayers, int rows, int cols, int treasureCount, int bonusCount) {
        List<Treasure> allTreasures = generateTreasures(treasureCount);
        List<Bonus> allBonuses = generateBonuses(bonusCount);
        Board board = boardFactory.createBoard(rows, cols, allTreasures, allBonuses);
        List<Player> initializedPlayers = initializePlayers(lobbyPlayers, allTreasures, rows, cols);
        return new Game(board, initializedPlayers, pathFindingService);
    }

    /**
     * Initializes players for gameplay by assigning home positions and treasure decks.
     * <p>
     * Shuffles treasures and distributes them equally among players. Each player receives
     * a deck of treasures to collect and an assigned home position based on their color.
     * </p>
     * @param lobbyPlayers the players from the lobby to initialize
     * @param allTreasures the pool of treasures to distribute
     * @param rows the number of rows in the game board
     * @param cols the number of columns in the game board
     * @return a list of fully initialized players ready for gameplay
     */
    private List<Player> initializePlayers(List<Player> lobbyPlayers, List<Treasure> allTreasures, int rows, int cols) {
        List<Player> initializedPlayers = new ArrayList<>();
        List<Treasure> dealDeck = new ArrayList<>(allTreasures);
        Collections.shuffle(dealDeck);
        int playerCount = lobbyPlayers.size();
        int cardsPerPlayer = playerCount > 0 ? dealDeck.size() / playerCount : 0;

        for (int i = 0; i < playerCount; i++) {
            Player lobbyPlayer = lobbyPlayers.get(i);
            Coordinates homePos = getHomePosition(lobbyPlayer.getColor(), rows, cols);
            int startIdx = i * cardsPerPlayer;
            int endIdx = startIdx + cardsPerPlayer;
            List<Treasure> playerHand = new ArrayList<>(dealDeck.subList(startIdx, endIdx));

            Player initializedPlayer = lobbyPlayer.initializeForGame(homePos, playerHand);
            initializedPlayers.add(initializedPlayer);
        }
        return initializedPlayers;
    }

    /**
     * Generates the specified number of treasure objects for the game.
     * <p>
     * Creates treasures with sequential IDs and default names.
     * </p>
     * @param count the number of treasures to generate
     * @return a list of generated treasures
     */
    private List<Treasure> generateTreasures(int count) {
        List<Treasure> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new Treasure(i + 1, "Treasure " + (i + 1)));
        }
        return list;
    }

    /**
     * Generates the specified number of bonus objects for the game.
     * <p>
     * Creates bonuses with sequential IDs and cycles through available bonus types
     * to provide a diverse mix of bonuses on the board.
     * </p>
     * @param count the number of bonuses to generate
     * @return a list of generated bonuses
     */
    private List<Bonus> generateBonuses(int count) {
        List<Bonus> list = new ArrayList<>();
        BonusType[] types = BonusType.values();
        for (int i = 0; i < count; i++) {
            list.add(new Bonus(i + 1, types[i % types.length]));
        }
        return list;
    }

    /**
     * Determines the starting home position for a player based on their assigned color.
     * <p>
     * Home positions are assigned to the corners of the board:
     * RED (Top-Right), BLUE (Top-Left), GREEN (Bottom-Left), YELLOW (Bottom-Right).
     * </p>
     * @param color the color assigned to the player
     * @param rows the number of rows in the game board
     * @param cols the number of columns in the game board
     * @return the home position coordinates for the player
     */
    private Coordinates getHomePosition(PlayerColor color, int rows, int cols) {
        if (color == null) return new Coordinates(0, 0);
        return switch (color) {
            case RED    -> new Coordinates(cols - 1, 0);        // Top-Right
            case BLUE   -> new Coordinates(0, 0);               // Top-Left (Adjusted to standard if needed)
            case GREEN  -> new Coordinates(0, rows - 1);        // Bottom-Left
            case YELLOW -> new Coordinates(cols - 1, rows - 1); // Bottom-Right
        };
    }
}