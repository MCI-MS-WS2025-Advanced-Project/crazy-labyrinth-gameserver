package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;

/**
 * Implementation of PlayerStateInitializationService responsible for initializing
 * player states at the start of a game.
 */
@Service
public class PlayerStateInitializationServiceImpl implements PlayerStateInitializationService {

    private static final Logger log = LoggerFactory.getLogger(PlayerStateInitializationServiceImpl.class);

    @Override
    public List<PlayerState> initializePlayerStates(
            List<PlayerInfo> lobbyPlayers,
            List<Treasure> allTreasures,
            BoardSize boardSize) {

        log.debug("Initializing player states for {} players with {} treasures",
                lobbyPlayers.size(), allTreasures.size());

        List<PlayerState> playerStates = new ArrayList<>();
        int treasuresPerPlayer = allTreasures.size() / lobbyPlayers.size();
        int treasureIndex = 0;

        for (PlayerInfo lobbyPlayer : lobbyPlayers) {
            PlayerState playerState = createPlayerState(
                lobbyPlayer,
                boardSize,
                allTreasures,
                treasureIndex,
                treasuresPerPlayer
            );

            playerStates.add(playerState);
            treasureIndex += treasuresPerPlayer;

            log.info("Initialized player state for {} at home position {} with {} treasures to find",
                    playerState.getName(), playerState.getHomePosition(), treasuresPerPlayer);
        }

        return playerStates;
    }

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
            PlayerState playerState,
            List<Treasure> allTreasures,
            int startIndex,
            int count) {

        List<Treasure> playerTreasures = new ArrayList<>();
        for (int i = 0; i < count && (startIndex + i) < allTreasures.size(); i++) {
            playerTreasures.add(allTreasures.get(startIndex + i));
        }

        playerState.setRemainingTreasureCount(count);

        if (!playerTreasures.isEmpty()) {
            playerState.setCurrentTreasure(playerTreasures.getFirst());
            if (playerTreasures.size() > 1) {
                playerState.setTreasureDeck(new ArrayList<>(playerTreasures.subList(1, playerTreasures.size())));
            }
        }
    }
}

