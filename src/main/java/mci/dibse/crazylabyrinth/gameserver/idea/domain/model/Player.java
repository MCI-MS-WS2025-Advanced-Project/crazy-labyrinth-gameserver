package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import lombok.Setter;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;

import java.util.ArrayList;
import java.util.List;

/**
 * RICH DOMAIN ENTITY
 */
public class Player {

    @Getter
    private final String id;
    @Getter
    private final String name;

    @Getter
    private final PlayerColor color;

    @Getter @Setter
    private boolean isAdmin;

    @Getter @Setter
    private boolean isReady;

    @Getter @Setter
    private boolean isAiControlled = false;

    @Getter
    private final Coordinates homePosition;

    // Mutable State
    @Getter
    private Coordinates currentPosition;

    @Getter
    private List<Treasure> treasureDeck;

    @Getter
    private final List<Treasure> treasuresFound = new ArrayList<>();

    @Getter
    private final List<BonusType> availableBonuses = new ArrayList<>();

    @Getter
    private final List<AchievementType> achievements = new ArrayList<>();

    // --- CONSTRUCTOR 1: Full Game Initialization ---
    // Used by GameFactory.createInitializedGame
    public Player(String id, String name, boolean isAdmin, PlayerColor color, boolean isReady, Coordinates home, List<Treasure> deck) {
        this.id = id;
        this.name = name;
        this.isAdmin = isAdmin;
        this.color = color;
        this.isReady = isReady;
        this.homePosition = home;
        this.currentPosition = home;
        this.treasureDeck = new ArrayList<>(deck);
    }

    // --- CONSTRUCTOR 2: Lobby Initialization ---
    // Used by LobbyService (via GameFactory.createLobby logic)
    // Note: We set isReady to false by default for new joins
    public Player(String id, String name, boolean isAdmin, PlayerColor color) {
        this.id = id;
        this.name = name;
        this.isAdmin = isAdmin;
        this.color = color;
        this.isReady = false; // Default

        // Null/Empty for game-specific fields
        this.homePosition = null;
        this.currentPosition = null;
        this.treasureDeck = new ArrayList<>();
    }

    // --- DOMAIN BEHAVIOR ---

    public void onBoardShift(int movingIndex, Direction dir, int rows, int cols) {
        boolean isHorizontal = (dir == Direction.LEFT || dir == Direction.RIGHT);

        if (isHorizontal && currentPosition.getY() != movingIndex) return;
        if (!isHorizontal && currentPosition.getX() != movingIndex) return;

        int x = currentPosition.getX();
        int y = currentPosition.getY();

        switch (dir) {
            case RIGHT -> x = (x + 1) % cols;
            case LEFT  -> x = (x - 1 + cols) % cols;
            case DOWN  -> y = (y + 1) % rows;
            case UP    -> y = (y - 1 + rows) % rows;
        }

        this.currentPosition = new Coordinates(x, y);
    }

    public void moveTo(Coordinates newPos) {
        this.currentPosition = newPos;
    }

    public Treasure checkTreasureOnTile(Treasure foundOnTile) {
        Treasure target = getCurrentTarget();

        if (target != null && target.equals(foundOnTile)) {
            treasuresFound.add(treasureDeck.remove(0)); // Fixed removeFirst -> remove(0) for List compatibility
            return getCurrentTarget();
        }
        return null;
    }

    public Treasure getCurrentTarget() {
        return treasureDeck.isEmpty() ? null : treasureDeck.get(0);
    }

    public void addBonus(BonusType bonus) {
        this.availableBonuses.add(bonus);
    }

    public boolean useBonus(BonusType bonus) {
        return this.availableBonuses.remove(bonus);
    }

    public boolean tryUseBonus(BonusType bonus) {
        return useBonus(bonus);
    }

    public boolean hasWon() {
        return treasureDeck.isEmpty() && currentPosition.equals(homePosition);
    }
}