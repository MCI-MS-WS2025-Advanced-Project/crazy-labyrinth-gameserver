package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.ArrayList;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of PlayerStateManagementService responsible for all player state operations.
 * This service encapsulates all domain logic previously in PlayerState model and
 * PlayerStateInitializationService.
 */
@Service
public class PlayerStateManagementServiceImpl implements PlayerStateManagementService {

    private static final Logger log =
            LoggerFactory.getLogger(PlayerStateManagementServiceImpl.class);

    @Override
    public List<PlayerState> initializePlayerStates(
            List<PlayerInfo> lobbyPlayers, List<Treasure> allTreasures, BoardSize boardSize) {

        log.debug(
                "Initializing player states for {} players with {} treasures",
                lobbyPlayers.size(),
                allTreasures.size());

        List<PlayerState> playerStates = new ArrayList<>();
        int treasuresPerPlayer = allTreasures.size() / lobbyPlayers.size();
        int treasureIndex = 0;

        for (PlayerInfo lobbyPlayer : lobbyPlayers) {
            PlayerState playerState =
                    createPlayerState(
                            lobbyPlayer,
                            boardSize,
                            allTreasures,
                            treasureIndex,
                            treasuresPerPlayer);

            playerStates.add(playerState);
            treasureIndex += treasuresPerPlayer;

            log.info(
                    "Initialized player state for {} at home position {} with {} treasures to find",
                    playerState.getName(),
                    playerState.getHomePosition(),
                    treasuresPerPlayer);
        }

        return playerStates;
    }

    @Override
    public void moveTo(PlayerState player, Coordinates newPosition) {
        player.setCurrentPosition(new Coordinates(newPosition.getX(), newPosition.getY()));
    }

    @Override
    public Treasure collectTreasure(PlayerState player, Tile tile) {
        if (player.getCurrentTreasure() == null || tile.getTreasure() == null) {
            return null;
        }

        if (tile.getTreasure().equals(player.getCurrentTreasure())) {
            player.getTreasuresFound().add(player.getCurrentTreasure());
            player.setRemainingTreasureCount(player.getRemainingTreasureCount() - 1);

            // Assign next treasure from the deck
            if (!player.getTreasureDeck().isEmpty()) {
                Treasure nextTreasure = player.getTreasureDeck().remove(0);
                player.setCurrentTreasure(nextTreasure);
                return nextTreasure;
            } else {
                player.setCurrentTreasure(null);
                return null;
            }
        }

        return null;
    }

    @Override
    public BonusType collectBonus(PlayerState player, Tile tile) {
        if (tile.getBonus() == null) {
            return null;
        }

        BonusType bonusType = tile.getBonus().getType();
        player.getAvailableBonuses().add(bonusType);
        tile.setBonus(null);
        return bonusType;
    }

    @Override
    public boolean useBonus(PlayerState player, BonusType bonusType) {
        return player.getAvailableBonuses().remove(bonusType);
    }

    @Override
    public boolean hasBonus(PlayerState player, BonusType bonusType) {
        return player.getAvailableBonuses().contains(bonusType);
    }

    @Override
    public void swapPositionWith(PlayerState player1, PlayerState player2) {
        Coordinates temp = player1.getCurrentPosition();
        player1.setCurrentPosition(player2.getCurrentPosition());
        player2.setCurrentPosition(temp);
    }

    @Override
    public boolean hasWon(PlayerState player) {
        return player.getRemainingTreasureCount() == 0
                && player.getCurrentTreasure() == null
                && isAtHome(player);
    }

    @Override
    public boolean isAtHome(PlayerState player) {
        return isAtPosition(player, player.getHomePosition());
    }

    @Override
    public boolean isAtPosition(PlayerState player, Coordinates position) {
        return player.getCurrentPosition() != null && player.getCurrentPosition().equals(position);
    }

    @Override
    public void updatePlayerPositionAfterPush(
            PlayerState player,
            int affectedRowOrCol,
            Direction pushDirection,
            int boardRows,
            int boardCols) {
        Coordinates pos = player.getCurrentPosition();
        if (pos == null) {
            return;
        }

        switch (pushDirection) {
            case RIGHT:
                if (pos.getY() == affectedRowOrCol) {
                    // If at the end, wrap to the beginning
                    if (pos.getX() == boardCols - 1) {
                        pos.setX(0);
                    } else {
                        pos.setX(pos.getX() + 1);
                    }
                }
                break;

            case LEFT:
                if (pos.getY() == affectedRowOrCol) {
                    // If at the start, wrap to the end
                    if (pos.getX() == 0) {
                        pos.setX(boardCols - 1);
                    } else {
                        pos.setX(pos.getX() - 1);
                    }
                }
                break;

            case DOWN:
                if (pos.getX() == affectedRowOrCol) {
                    // If at the bottom, wrap to the top
                    if (pos.getY() == boardRows - 1) {
                        pos.setY(0);
                    } else {
                        pos.setY(pos.getY() + 1);
                    }
                }
                break;

            case UP:
                if (pos.getX() == affectedRowOrCol) {
                    // If at the top, wrap to the bottom
                    if (pos.getY() == 0) {
                        pos.setY(boardRows - 1);
                    } else {
                        pos.setY(pos.getY() - 1);
                    }
                }
                break;
        }
    }

    // Private helper methods

    /**
     * Create a single player state from lobby player information.
     */
    private PlayerState createPlayerState(
            PlayerInfo lobbyPlayer,
            BoardSize boardSize,
            List<Treasure> allTreasures,
            int treasureStartIndex,
            int treasuresPerPlayer) {

        PlayerState playerState = new PlayerState();

        // Copy basic player info
        playerState.setId(lobbyPlayer.getId());
        playerState.setName(lobbyPlayer.getName());
        playerState.setColor(lobbyPlayer.getColor());
        playerState.setAdmin(lobbyPlayer.isAdmin());
        playerState.setReady(lobbyPlayer.isReady());

        // Set home position and current position
        Coordinates homePos = lobbyPlayer.getColor().getHomePosition(boardSize);
        playerState.setHomePosition(homePos);
        playerState.setCurrentPosition(new Coordinates(homePos.getX(), homePos.getY()));

        // Distribute treasures
        distributeTreasures(playerState, allTreasures, treasureStartIndex, treasuresPerPlayer);

        return playerState;
    }

    /**
     * Distribute treasures to a player state.
     */
    private void distributeTreasures(
            PlayerState playerState, List<Treasure> allTreasures, int startIndex, int count) {

        List<Treasure> playerTreasures = new ArrayList<>();
        for (int i = 0; i < count && (startIndex + i) < allTreasures.size(); i++) {
            playerTreasures.add(allTreasures.get(startIndex + i));
        }

        playerState.setRemainingTreasureCount(count);

        if (!playerTreasures.isEmpty()) {
            playerState.setCurrentTreasure(playerTreasures.getFirst());
            if (playerTreasures.size() > 1) {
                playerState.setTreasureDeck(
                        new ArrayList<>(playerTreasures.subList(1, playerTreasures.size())));
            }
        }
    }
}
