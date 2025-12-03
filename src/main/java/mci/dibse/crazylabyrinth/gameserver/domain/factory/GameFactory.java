package mci.dibse.crazylabyrinth.gameserver.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PlayerCreationData;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class GameFactory {

    private final BoardFactory boardFactory;

    public GameFactory(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
    }

    public Game createLobby() {
        return new Game(null, new ArrayList<>());
    }

    public Game createInitializedGame(List<PlayerCreationData> playerData, int rows, int cols, int treasureCount, int bonusCount) {
        List<Treasure> allTreasures = generateTreasures(treasureCount);
        List<Bonus> allBonuses = generateBonuses(bonusCount);
        Board board = boardFactory.createBoard(rows, cols, allTreasures, allBonuses);
        List<Player> players = initializePlayers(playerData, allTreasures, rows, cols);
        return new Game(board, players);
    }

    private List<Player> initializePlayers(List<PlayerCreationData> playerData, List<Treasure> allTreasures, int rows, int cols) {
        List<Player> players = new ArrayList<>();
        List<Treasure> dealDeck = new ArrayList<>(allTreasures);
        Collections.shuffle(dealDeck);
        int playerCount = playerData.size();
        int cardsPerPlayer = playerCount > 0 ? dealDeck.size() / playerCount : 0;
        for (int i = 0; i < playerCount; i++) {
            PlayerCreationData data = playerData.get(i);
            Coordinates homePos = getHomePosition(data.color(), rows, cols);
            int startIdx = i * cardsPerPlayer;
            int endIdx = startIdx + cardsPerPlayer;
            List<Treasure> playerHand = new ArrayList<>(dealDeck.subList(startIdx, endIdx));
            Player p = new Player(
                    data.id(),
                    data.name(),
                    data.isAdmin(),
                    data.color(),
                    data.isReady(),
                    homePos,
                    playerHand
            );
            players.add(p);
        }
        return players;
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