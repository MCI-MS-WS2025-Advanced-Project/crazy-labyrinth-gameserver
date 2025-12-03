package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the Crazy Labyrinth game.
 * <p>
 * Pure domain entity storing player identity, color, positions, treasure deck, found treasures,
 * available bonuses, and achievements. Provides domain logic for board shifts, movement,
 * treasure collection, bonus usage, and win condition.
 * </p>
 * <p>
 * Session management concerns (admin, ready, AI control) are handled by application layer services.
 * </p>
 */
public class Player {
    /** Unique player identifier. */
    private final String id;
    /** Player display name. */
    private final String name;
    /** Player color. */
    private final PlayerColor color;
    /** The home position of the player. */
    private final Coordinates homePosition;
    /** The current position of the player. */
    private Coordinates currentPosition;
    /** The deck of treasures the player must find. */
    private List<Treasure> treasureDeck;
    /** List of treasures found by the player. */
    private final List<Treasure> treasuresFound = new ArrayList<>();
    /** List of bonuses available to the player. */
    private final List<BonusType> availableBonuses = new ArrayList<>();
    /** List of achievements unlocked by the player. */
    private final List<AchievementType> achievements = new ArrayList<>();

    /**
     * Constructs a player for full game initialization.
     * Used by GameFactory.createInitializedGame.
     * @param id player ID
     * @param name player name
     * @param color player color
     * @param home home position
     * @param deck treasure deck
     */
    public Player(String id, String name, PlayerColor color, Coordinates home, List<Treasure> deck) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.homePosition = home;
        this.currentPosition = home;
        this.treasureDeck = new ArrayList<>(deck);
    }

    /**
     * Constructs a player for lobby initialization.
     * Pure domain player without session state (admin/ready managed by application layer).
     * @param id player ID
     * @param name player name
     * @param color player color
     */
    public Player(String id, String name, PlayerColor color) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or empty");
        }
        if (color == null) {
            throw new IllegalArgumentException("Player color is required");
        }

        this.id = id;
        this.name = name.trim();
        this.color = color;
        this.homePosition = null;
        this.currentPosition = null;
        this.treasureDeck = new ArrayList<>();
    }

    /**
     * Creates a fully initialized player for gameplay from this lobby player.
     * Factory method that transforms a lobby player into a game-ready player
     * with home position and treasure deck assigned.
     * <p>
     * This is a domain-driven design pattern where the entity controls its own
     * initialization logic rather than relying on external data transfer objects.
     * </p>
     * @param homePosition the player's home position on the board
     * @param treasureDeck the player's assigned treasure deck
     * @return a new fully initialized Player ready for gameplay
     */
    public Player initializeForGame(Coordinates homePosition, List<Treasure> treasureDeck) {
        return new Player(this.id, this.name, this.color, homePosition, treasureDeck);
    }

    /**
     * Updates the player's position after a board shift.
     * Domain method that recalculates player position when board tiles are shifted.
     * @param movingIndex the row or column index being shifted
     * @param dir the direction of the shift
     * @param rows number of rows on the board
     * @param cols number of columns on the board
     */
    public void updatePositionAfterBoardShift(int movingIndex, Direction dir, int rows, int cols) {
        boolean isHorizontal = (dir == Direction.LEFT || dir == Direction.RIGHT);

        if (isHorizontal && currentPosition.y() != movingIndex) return;
        if (!isHorizontal && currentPosition.x() != movingIndex) return;

        int x = currentPosition.x();
        int y = currentPosition.y();

        switch (dir) {
            case RIGHT -> x = (x + 1) % cols;
            case LEFT  -> x = (x - 1 + cols) % cols;
            case DOWN  -> y = (y + 1) % rows;
            case UP    -> y = (y - 1 + rows) % rows;
        }

        this.currentPosition = new Coordinates(x, y);
    }

    /**
     * Moves the player to a new position.
     * @param newPos the new coordinates
     */
    public void moveTo(Coordinates newPos) {
        this.currentPosition = newPos;
    }

    /**
     * Checks if the player found their current target treasure on a tile.
     * If found, removes it from the deck and adds to found treasures.
     * @param foundOnTile the treasure found on the tile
     * @return the next target treasure, or null if not found
     */
    public Treasure checkTreasureOnTile(Treasure foundOnTile) {
        Treasure target = getCurrentTarget();

        if (target != null && target.equals(foundOnTile)) {
            treasuresFound.add(treasureDeck.removeFirst()); // Fixed removeFirst -> remove(0) for List compatibility
            return getCurrentTarget();
        }
        return null;
    }

    /**
     * Gets the player's current target treasure.
     * @return the current target treasure, or null if deck is empty
     */
    public Treasure getCurrentTarget() {
        return treasureDeck.isEmpty() ? null : treasureDeck.getFirst();
    }

    /**
     * Adds a bonus to the player's available bonuses.
     * @param bonus the bonus type to add
     */
    public void addBonus(BonusType bonus) {
        this.availableBonuses.add(bonus);
    }

    /**
     * Uses and removes a bonus from the player's available bonuses.
     * @param bonus the bonus type to use
     * @return true if the bonus was available and used, false otherwise
     */
    public boolean useBonus(BonusType bonus) {
        return this.availableBonuses.remove(bonus);
    }

    /**
     * Attempts to use a bonus (alias for useBonus).
     * @param bonus the bonus type to use
     * @return true if the bonus was available and used, false otherwise
     */
    public boolean tryUseBonus(BonusType bonus) {
        return useBonus(bonus);
    }

    /**
     * Checks if the player has won the game (all treasures found and at home position).
     * @return true if the player has won, false otherwise
     */
    public boolean hasWon() {
        return treasureDeck.isEmpty() && currentPosition.equals(homePosition);
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PlayerColor getColor() {
        return color;
    }



    public Coordinates getHomePosition() {
        return homePosition;
    }

    public Coordinates getCurrentPosition() {
        return currentPosition;
    }

    public List<Treasure> getTreasureDeck() {
        return treasureDeck;
    }

    public List<Treasure> getTreasuresFound() {
        return treasuresFound;
    }

    public List<BonusType> getAvailableBonuses() {
        return availableBonuses;
    }

    public List<AchievementType> getAchievements() {
        return achievements;
    }
}

