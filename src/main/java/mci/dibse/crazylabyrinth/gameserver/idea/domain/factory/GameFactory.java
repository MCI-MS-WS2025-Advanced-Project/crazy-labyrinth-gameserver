package mci.dibse.crazylabyrinth.gameserver.idea.domain.factory;

import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Bonus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.PlayerColor;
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

    /**
     * Creates an empty game shell. Used when the first player connects.
     */
    public Game createLobby() {
        return new Game(null, new ArrayList<>());
    }

    /**
     * Creates a fully initialized game ready to play.
     * 1. Generates Assets.
     * 2. Creates Board (Placing physical assets on tiles).
     * 3. Creates Players (Assigning asset cards to hands).
     */
    public Game createInitializedGame(List<PlayerInfo> playerInfos, int rows, int cols, int treasureCount, int bonusCount) {

        // 1. Generate Assets (The Master List)
        List<Treasure> allTreasures = generateTreasures(treasureCount);
        List<Bonus> allBonuses = generateBonuses(bonusCount);

        // 2. Create Board
        // Pass a COPY of the lists if you want to be safe, but BoardFactory consumes them via Queue/Poll
        // so passing the list directly is fine here as we use 'allTreasures' for dealing cards below.
        Board board = boardFactory.createBoard(rows, cols, allTreasures, allBonuses);

        // 3. Create Players (Deal the Cards)
        List<Player> players = initializePlayers(playerInfos, allTreasures, rows, cols);

        return new Game(board, players);
    }

    // ==========================================
    // === Internal Logic                     ===
    // ==========================================

    private List<Player> initializePlayers(List<PlayerInfo> infos, List<Treasure> allTreasures, int rows, int cols) {
        List<Player> players = new ArrayList<>();

        // Create a deck for dealing
        List<Treasure> dealDeck = new ArrayList<>(allTreasures);
        Collections.shuffle(dealDeck);

        int playerCount = infos.size();
        // Avoid division by zero check if validation failed earlier
        int cardsPerPlayer = playerCount > 0 ? dealDeck.size() / playerCount : 0;

        for (int i = 0; i < playerCount; i++) {
            PlayerInfo info = infos.get(i);

            // A. Calculate Start Position
            Coordinates homePos = calculateCorner(i, rows, cols);

            // B. Deal Cards to Hand
            int startIdx = i * cardsPerPlayer;
            int endIdx = startIdx + cardsPerPlayer;

            // Handle remainder/rounding edge case: last player gets rest?
            // Or just strict division (standard). Assuming strict division here.
            List<Treasure> playerHand = new ArrayList<>(dealDeck.subList(startIdx, endIdx));

            // C. Create Domain Entity
            // Re-hydrate the Domain Player using data from the DTO (PlayerInfo)
            Player p = new Player(
                    info.getId(),
                    info.getName(),
                    info.isAdmin(),
                    homePos,
                    playerHand
            );

            players.add(p);
        }

        return players;
    }

    private Coordinates calculateCorner(int index, int rows, int cols) {
        // Standard 4-player corners. If > 4 players, logic needs expansion or modulo.
        return switch (index % 4) {
            case 0 -> new Coordinates(0, 0);                 // Top-Left (Yellow)
            case 1 -> new Coordinates(cols - 1, 0);          // Top-Right (Red)
            case 2 -> new Coordinates(0, rows - 1);          // Bottom-Left (Blue)
            case 3 -> new Coordinates(cols - 1, rows - 1);   // Bottom-Right (Green)
            default -> new Coordinates(0, 0);
        };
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
        return switch (color) {
            case RED    -> new Coordinates(0, 0);               // Top-Left
            case BLUE   -> new Coordinates(cols - 1, 0);        // Top-Right
            case GREEN  -> new Coordinates(0, rows - 1);        // Bottom-Left
            case YELLOW -> new Coordinates(cols - 1, rows - 1); // Bottom-Right
        };
    }
}