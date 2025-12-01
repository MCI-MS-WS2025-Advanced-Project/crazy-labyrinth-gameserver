package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.shared.model.RankingEntry;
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
public class GameStateDTOMapper {

    /**
     * Maps a Game domain model to GameStateDTO.
     * @param game the game domain model
     * @return GameStateDTO representing the game state
     */
    public GameStateDTO mapToGameStateDTO(Game game) {
        return new GameStateDTO(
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
    public List<PlayerInfo> mapToPlayerInfoList(Game game) {
        return game.getPlayers().stream()
            .map(player -> new PlayerInfo(
                player.getId(),
                player.getName(),
                player.getColor(),
                player.isAdmin(),
                player.isReady()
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
    public PlayerTurnDTO mapToPlayerTurnDTO(Player player, Tile extraTile, Integer turnTimeLimitSeconds) {
        return new PlayerTurnDTO(
            player.getId(),
            player.getName(),
            mapTileToDTO(extraTile),
            turnTimeLimitSeconds
        );
    }

    /**
     * Maps winner Player and ranking to GameOverDTO.
     * @param winner the winning player
     * @param ranking the final ranking
     * @return GameOverDTO
     */
    public GameOverDTO mapToGameOverDTO(Player winner, List<RankingEntry> ranking) {
        return new GameOverDTO(
            winner != null ? winner.getId() : null,
            winner != null ? winner.getName() : null,
            ranking
        );
    }

    /**
     * Maps Board from Game to GameBoardDTO.
     */
    private GameBoardDTO mapBoardToDTO(Game game) {
        GameBoardDTO dto = new GameBoardDTO();
        dto.setRows(game.getBoard().getRows());
        dto.setCols(game.getBoard().getCols());

        // Map tiles
        TileDTO[][] tiles = new TileDTO[game.getBoard().getRows()][game.getBoard().getCols()];
        for (int row = 0; row < game.getBoard().getRows(); row++) {
            for (int col = 0; col < game.getBoard().getCols(); col++) {
                tiles[row][col] = mapTileToDTO(game.getBoard().getTileAt(new mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates(col, row)));
            }
        }
        dto.setTiles(tiles);
        dto.setSpareTile(mapTileToDTO(game.getBoard().getSpareTile()));

        return dto;
    }

    /**
     * Maps a Tile to TileDTO.
     */
    private TileDTO mapTileToDTO(Tile tile) {
        return new TileDTO(
            tile.getShape(),
            tile.isFixed(),
            tile.getTreasure(),
            tile.getBonus(),
            tile.getEntrances()
        );
    }

    /**
     * Maps list of Players to list of PlayerStateDTO.
     */
    private List<PlayerStateDTO> mapPlayersToStateDTO(List<Player> players) {
        return players.stream()
            .map(this::mapPlayerToStateDTO)
            .collect(Collectors.toList());
    }

    /**
     * Maps a single Player to PlayerStateDTO.
     */
    private PlayerStateDTO mapPlayerToStateDTO(Player player) {
        PlayerStateDTO dto = new PlayerStateDTO();
        // Set PlayerInfo fields (from parent class)
        dto.setId(player.getId());
        dto.setName(player.getName());
        dto.setColor(player.getColor());
        dto.setAdmin(player.isAdmin());
        dto.setReady(player.isReady());
        // Set PlayerStateDTO specific fields
        dto.setCurrentPosition(player.getCurrentPosition());
        dto.setHomePosition(player.getHomePosition());
        dto.setTreasuresFound(new ArrayList<>(player.getTreasuresFound()));
        dto.setCurrentTreasure(player.getCurrentTarget());
        dto.setRemainingTreasureCount(player.getTreasureDeck().size());
        dto.setAchievements(new ArrayList<>(player.getAchievements()));
        // Map domain BonusType to shared BonusType
        dto.setAvailableBonuses(player.getAvailableBonuses().stream()
            .map(bonusType -> mci.dibse.crazylabyrinth.gameserver.shared.model.enums.BonusType.valueOf(bonusType.name()))
            .collect(Collectors.toList()));
        return dto;
    }
}

