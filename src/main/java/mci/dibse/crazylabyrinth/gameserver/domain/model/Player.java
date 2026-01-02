package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;

import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a player in the Crazy Labyrinth game.
 * <p>
 * Encapsulates player identity (ID, name, color), position state (home and current),
 * treasure management (deck and collected treasures), bonus inventory, and achievements.
 * Provides domain logic for position updates during board shifts, treasure collection,
 * bonus usage, and win condition determination.
 * </p>
 * <p>
 * Session-related concerns like admin status and ready state are managed by the application layer.
 * </p>
 */
public class Player {
    /**
     * Unique identifier for this player.
     */
    private final String id;

    /**
     * Display name of the player.
     */
    private final String name;

    /**
     * The color assigned to this player.
     */
    private final PlayerColor color;

    /**
     * The starting home position of this player on the board.
     */
    private final Coordinates homePosition;

    /**
     * The current position of the player's pawn on the board.
     */
    private Coordinates currentPosition;

    /**
     * The ordered list of treasures this player must find to win.
     */
    private List<Treasure> treasureDeck;

    /**
     * The list of treasures this player has successfully collected.
     */
    private final List<Treasure> treasuresFound = new ArrayList<>();

    /**
     * The list of bonuses this player currently possesses and can use.
     */
    private final List<BonusType> availableBonuses = new ArrayList<>();

    /**
     * The list of achievements this player has earned during gameplay.
     */
    private final List<AchievementType> achievements = new ArrayList<>();

    /**
     * Constructs a fully initialized player for gameplay.
     * <p>
     * Used by GameFactory to create players ready for game play with home position
     * and treasure deck assigned.
     * </p>
     * @param id the unique player identifier
     * @param name the player's display name
     * @param color the player's assigned color
     * @param home the player's home position on the board
     * @param deck the treasure deck assigned to this player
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
     * Constructs a player for the lobby phase (before game initialization).
     * <p>
     * A lobby player has identity and color but no board position or treasures yet.
     * Validates that all required fields are non-empty.
     * </p>
     * @param id the unique player identifier
     * @param name the player's display name
     * @param color the player's assigned color
     * @throws IllegalArgumentException if id is null/empty, name is null/empty, or color is null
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
     * Transforms a lobby player into a fully initialized game player.
     * <p>
     * Factory method implementing domain-driven design by having the entity
     * control its own transformation logic rather than relying on external
     * data transfer objects.
     * </p>
     * @param homePosition the player's home position on the board
     * @param treasureDeck the treasure deck assigned to this player
     * @return a new fully initialized Player ready for gameplay
     */
    public Player initializeForGame(Coordinates homePosition, List<Treasure> treasureDeck) {
        return new Player(this.id, this.name, this.color, homePosition, treasureDeck);
    }

    /**
     * Updates the player's position after the board shifts.
     * <p>
     * Recalculates the player's coordinates based on which row or column shifted
     * and in which direction. Players on the shifting row/column wrap around via modulo arithmetic.
     * </p>
     * @param movingIndex the row or column index that was shifted
     * @param dir the direction of the shift (LEFT, RIGHT, UP, or DOWN)
     * @param rows the total number of rows on the board
     * @param cols the total number of columns on the board
     */
    public void updatePositionAfterBoardShift(int movingIndex, Direction dir, int rows, int cols) {
        boolean isHorizontal = (dir == Direction.LEFT || dir == Direction.RIGHT);

        if (isHorizontal && currentPosition.row() != movingIndex) return;
        if (!isHorizontal && currentPosition.column() != movingIndex) return;

        int row = currentPosition.row();
        int column = currentPosition.column();

        switch (dir) {
            case RIGHT -> column = (column + 1) % cols;
            case LEFT  -> column = (column - 1 + cols) % cols;
            case DOWN  -> row = (row + 1) % rows;
            case UP    -> row = (row - 1 + rows) % rows;
        }

        this.currentPosition = new Coordinates(row, column);
    }

    /**
     * Moves the player to a new board position.
     * @param newPos the new coordinates for the player
     */
    public void moveTo(Coordinates newPos) {
        this.currentPosition = newPos;
    }

    /**
     * Checks if the player's current target treasure is on this tile.
     * <p>
     * If the treasure on the tile matches the player's current target,
     * the treasure is collected (removed from deck and added to found treasures),
     * and the next target treasure is returned.
     * </p>
     * @param foundOnTile the treasure on the current tile, or null
     * @return the next target treasure after collection, or null if target not found
     */
    public Treasure checkTreasureOnTile(Treasure foundOnTile) {
        Treasure target = getCurrentTarget();

        if (target != null && target.equals(foundOnTile)) {
            treasuresFound.add(treasureDeck.removeFirst());
            return getCurrentTarget();
        }
        return null;
    }

    /**
     * Returns the player's current target treasure.
     * <p>
     * The current target is the first uncollected treasure in the deck.
     * Returns null if all treasures have been collected.
     * </p>
     * @return the current target treasure, or null if the deck is empty
     */
    public Treasure getCurrentTarget() {
        return treasureDeck.isEmpty() ? null : treasureDeck.getFirst();
    }

    /**
     * Adds a bonus to the player's available inventory.
     * @param bonus the bonus type to add
     */
    public void addBonus(BonusType bonus) {
        this.availableBonuses.add(bonus);
    }

    /**
     * Consumes and removes a bonus from the player's inventory.
     * <p>
     * Once a bonus is used, it is no longer available to the player.
     * </p>
     * @param bonus the bonus type to use
     * @return true if the bonus was available and successfully used, false if not available
     */
    public boolean useBonus(BonusType bonus) {
        return this.availableBonuses.remove(bonus);
    }

    /**
     * Attempts to use a bonus (semantic alias for useBonus).
     * @param bonus the bonus type to use
     * @return true if the bonus was available and successfully used, false if not available
     */
    public boolean tryUseBonus(BonusType bonus) {
        return useBonus(bonus);
    }

    /**
     * Checks if the player has achieved the win condition.
     * <p>
     * A player wins when they have collected all treasures in their deck
     * AND are at their home position.
     * </p>
     * @return true if the player has won, false otherwise
     */
    public boolean hasWon() {
        return treasureDeck.isEmpty() && currentPosition.equals(homePosition);
    }

    /**
     * Returns the unique identifier of this player.
     * @return the player ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the display name of this player.
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the color assigned to this player.
     * @return the player color
     */
    public PlayerColor getColor() {
        return color;
    }

    /**
     * Returns the home position of this player.
     * @return the home coordinates
     */
    public Coordinates getHomePosition() {
        return homePosition;
    }

    /**
     * Returns the current position of this player on the board.
     * @return the current coordinates
     */
    public Coordinates getCurrentPosition() {
        return currentPosition;
    }

    /**
     * Returns the treasure deck assigned to this player.
     * @return the list of treasures to collect
     */
    public List<Treasure> getTreasureDeck() {
        return treasureDeck;
    }

    /**
     * Returns the treasures this player has collected.
     * @return the list of found treasures
     */
    public List<Treasure> getTreasuresFound() {
        return treasuresFound;
    }

    /**
     * Returns the bonuses currently available to this player.
     * @return the list of available bonuses
     */
    public List<BonusType> getAvailableBonuses() {
        return availableBonuses;
    }

    /**
     * Returns the achievements earned by this player.
     * @return the list of achievements
     */
    public List<AchievementType> getAchievements() {
        return achievements;
    }
}

