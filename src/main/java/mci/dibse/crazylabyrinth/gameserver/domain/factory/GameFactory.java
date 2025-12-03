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

@Component
public class GameFactory {

    private final BoardFactory boardFactory;
    private final PathFindingService pathFindingService;

    public GameFactory(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
        this.pathFindingService = new PathFindingService();
    }

    public Game createLobby() {
        return new Game(null, new ArrayList<>(), pathFindingService);
    }

    /**
     * Creates a fully initialized game from lobby players.
     * Transforms lobby players into game-ready players with positions and treasure decks.
     * Injects PathFindingService into Game for proper domain service architecture.
     * @param lobbyPlayers the players from the lobby
     * @param rows board rows
     * @param cols board columns
     * @param treasureCount number of treasures to generate
     * @param bonusCount number of bonuses to generate
     * @return a fully initialized Game ready to start
     */
    public Game createInitializedGame(List<Player> lobbyPlayers, int rows, int cols, int treasureCount, int bonusCount) {
        List<Treasure> allTreasures = generateTreasures(treasureCount);
        List<Bonus> allBonuses = generateBonuses(bonusCount);
        Board board = boardFactory.createBoard(rows, cols, allTreasures, allBonuses);
        List<Player> initializedPlayers = initializePlayers(lobbyPlayers, allTreasures, rows, cols);
        return new Game(board, initializedPlayers, pathFindingService);
    }

    /**
     * Initializes lobby players for gameplay by assigning home positions and treasure decks.
     * Uses the domain-driven factory method pattern where Player entities control their own initialization.
     * @param lobbyPlayers the players from the lobby
     * @param allTreasures all treasures to deal
     * @param rows board rows
     * @param cols board columns
     * @return list of fully initialized players ready for gameplay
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

            // Use domain factory method to create initialized player
            Player initializedPlayer = lobbyPlayer.initializeForGame(homePos, playerHand);
            initializedPlayers.add(initializedPlayer);
        }
        return initializedPlayers;
    }

    private List<Treasure> generateTreasures(int count) {
        List<Treasure> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new Treasure(i + 1, "Treasure " + (i + 1)));
        }
        return list;
    }

    private List<Bonus> generateBonuses(int count) {
        List<Bonus> list = new ArrayList<>();
        BonusType[] types = BonusType.values();
        for (int i = 0; i < count; i++) {
            list.add(new Bonus(i + 1, types[i % types.length]));
        }
        return list;
    }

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