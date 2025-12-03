package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.SessionStateManager;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper service that converts domain models to DTOs.
 * <p>
 * Provides a clean boundary between the domain and application layers,
 * preventing infrastructure from depending directly on domain models.
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * Addresses Issue #13: Notification Service Interface Uses Domain Models
 * </p>
 */
@Component
public class ApplicationDTOMapper {

    private final SessionStateManager sessionStateManager;

    public ApplicationDTOMapper(
            SessionStateManager sessionStateManager) {
        this.sessionStateManager = sessionStateManager;
    }

    /**
     * Maps a Game domain model to GameStateDTO.
     * @param game the game domain model
     * @return GameStateDTO representing the game state
     */
    public GameState mapToGameStateDTO(Game game) {
        return new GameState(
            game.getId(),
            game.getStatus().name(),
            mapBoardToDTO(game),
            mapPlayersToStateDTO(game.getPlayers()),
            game.getCurrentPlayer() != null ? game.getCurrentPlayer().getId() : null,
            game.getTurnState().name()
        );
    }

    /**
     * Maps a Game domain model to a list of PlayerInfo for lobby state.
     * @param game the game domain model
     * @return list of PlayerInfo
     */
    public List<LobbyPlayer> mapToPlayerInfoList(Game game) {
        return game.getPlayers().stream()
            .map(player -> new LobbyPlayer(
                player.getId(),
                player.getName(),
                player.getColor(),
                sessionStateManager.isAdmin(player.getId()),
                sessionStateManager.isReady(player.getId()),
                sessionStateManager.isAiControlled(player.getId())
            ))
            .collect(Collectors.toList());
    }

    /**
     * Maps Player and Tile to PlayerTurnDTO.
     * @param player the current player
     * @param extraTile the extra tile
     * @param turnTimeLimitSeconds the turn time limit
     * @return PlayerTurnDTO
     */
    public PlayerTurn mapToPlayerTurnDTO(Player player, mci.dibse.crazylabyrinth.gameserver.domain.model.Tile extraTile, Integer turnTimeLimitSeconds) {
        return new PlayerTurn(
            player.getId(),
            player.getName(),
            extraTile,  // Use domain Tile directly
            turnTimeLimitSeconds
        );
    }


    /**
     * Maps Board from Game to GameBoardDTO.
     * Phase 3: Uses domain Tile directly, no application Tile wrapper needed.
     */
    private GameBoard mapBoardToDTO(Game game) {
        GameBoard dto = new GameBoard();
        dto.setRows(game.getBoard().getRows());
        dto.setCols(game.getBoard().getCols());

        // Map tiles - using domain Tile directly (no mapping needed)
        mci.dibse.crazylabyrinth.gameserver.domain.model.Tile[][] tiles =
            new mci.dibse.crazylabyrinth.gameserver.domain.model.Tile[game.getBoard().getRows()][game.getBoard().getCols()];
        for (int row = 0; row < game.getBoard().getRows(); row++) {
            for (int col = 0; col < game.getBoard().getCols(); col++) {
                tiles[row][col] = game.getBoard().getTileAt(new Coordinates(col, row));
            }
        }
        dto.setTiles(tiles);
        dto.setSpareTile(game.getBoard().getSpareTile());

        return dto;
    }

    /**
     * Maps list of Players to list of PlayerStateDTO.
     */
    private List<GamePlayer> mapPlayersToStateDTO(List<Player> players) {
        return players.stream()
            .map(this::mapPlayerToStateDTO)
            .collect(Collectors.toList());
    }

    /**
     * Maps a single Player to PlayerStateDTO.
     * Phase 4: Updated to work with composition-based PlayerState.
     */
    private GamePlayer mapPlayerToStateDTO(Player player) {
        GamePlayer dto = new GamePlayer();
        // Set PlayerInfo fields (now direct fields, not from parent)
        dto.setId(player.getId());
        dto.setName(player.getName());
        dto.setColor(player.getColor());
        dto.setAdmin(sessionStateManager.isAdmin(player.getId()));
        dto.setReady(sessionStateManager.isReady(player.getId()));
        dto.setAiControlled(sessionStateManager.isAiControlled(player.getId()));

        // Set PlayerState specific fields
        dto.setCurrentPosition(player.getCurrentPosition());
        dto.setHomePosition(player.getHomePosition());
        dto.setTreasuresFound(new ArrayList<>(player.getTreasuresFound()));
        dto.setCurrentTreasure(player.getCurrentTarget());
        dto.setRemainingTreasureCount(player.getTreasureDeck().size());
        dto.setAchievements(new ArrayList<>(player.getAchievements()));
        dto.setAvailableBonuses(new ArrayList<>(player.getAvailableBonuses()));

        return dto;
    }

    /**
     * Returns domain Treasure directly - no mapping needed.
     * Application layer can use domain Treasure as it's immutable value object.
     * Phase 3: No longer creates application Treasure wrapper.
     */
    public mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure mapToTreasureDTO(
            mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure treasure) {
        return treasure;  // Use domain Treasure directly
    }

    /**
     * Returns domain Tile directly - no mapping needed.
     * Application layer can use domain Tile as it's immutable entity.
     * Phase 3: No longer creates application Tile wrapper.
     */
    public mci.dibse.crazylabyrinth.gameserver.domain.model.Tile mapToTileDTO(
            mci.dibse.crazylabyrinth.gameserver.domain.model.Tile tile) {
        return tile;  // Use domain Tile directly
    }

}

