package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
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

    private final PlayerSessionService playerSessionService;

    public ApplicationDTOMapper(
            PlayerSessionService playerSessionService) {
        this.playerSessionService = playerSessionService;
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
    public List<PlayerInfo> mapToPlayerInfoList(Game game) {
        return game.getPlayers().stream()
            .map(player -> new PlayerInfo(
                player.getId(),
                player.getName(),
                player.getColor(),
                playerSessionService.isAdmin(player.getId()),
                playerSessionService.isReady(player.getId()),
                playerSessionService.isAiControlled(player.getId())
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
    public GameOver mapToGameOverDTO(Player winner, List<RankingEntry> ranking) {
        return new GameOver(
            winner != null ? winner.getId() : null,
            winner != null ? winner.getName() : null,
            ranking
        );
    }

    /**
     * Maps Board from Game to GameBoardDTO.
     */
    private GameBoard mapBoardToDTO(Game game) {
        GameBoard dto = new GameBoard();
        dto.setRows(game.getBoard().getRows());
        dto.setCols(game.getBoard().getCols());

        // Map tiles
        Tile[][] tiles = new Tile[game.getBoard().getRows()][game.getBoard().getCols()];
        for (int row = 0; row < game.getBoard().getRows(); row++) {
            for (int col = 0; col < game.getBoard().getCols(); col++) {
                tiles[row][col] = mapTileToDTO(game.getBoard().getTileAt(new Coordinates(col, row)));
            }
        }
        dto.setTiles(tiles);
        dto.setSpareTile(mapTileToDTO(game.getBoard().getSpareTile()));

        return dto;
    }

    /**
     * Maps a Tile to TileDTO.
     */
    private Tile mapTileToDTO(mci.dibse.crazylabyrinth.gameserver.domain.model.Tile tile) {
        return new Tile(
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
    private List<PlayerState> mapPlayersToStateDTO(List<Player> players) {
        return players.stream()
            .map(this::mapPlayerToStateDTO)
            .collect(Collectors.toList());
    }

    /**
     * Maps a single Player to PlayerStateDTO.
     */
    private PlayerState mapPlayerToStateDTO(Player player) {
        PlayerState dto = new PlayerState();
        // Set PlayerInfo fields (from parent class)
        dto.setId(player.getId());
        dto.setName(player.getName());
        dto.setColor(player.getColor());
        dto.setAdmin(playerSessionService.isAdmin(player.getId()));
        dto.setReady(playerSessionService.isReady(player.getId()));
        dto.setAiControlled(playerSessionService.isAiControlled(player.getId()));
        // Set PlayerStateDTO specific fields
        dto.setCurrentPosition(player.getCurrentPosition());
        dto.setHomePosition(player.getHomePosition());
        dto.setTreasuresFound(new ArrayList<>(player.getTreasuresFound()));
        dto.setCurrentTreasure(player.getCurrentTarget());
        dto.setRemainingTreasureCount(player.getTreasureDeck().size());
        dto.setAchievements(new ArrayList<>(player.getAchievements()));
        // DTOs now use domain enums directly - no mapping needed
        dto.setAvailableBonuses(new ArrayList<>(player.getAvailableBonuses()));
        return dto;
    }

    /**
     * Maps a domain Treasure to TreasureDTO.
     * @param treasure the domain treasure
     * @return TreasureDTO
     */
    public Treasure mapToTreasureDTO(mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure treasure) {
        if (treasure == null) {
            return null;
        }
        return new Treasure(treasure.id(), treasure.name());
    }

    /**
     * Maps domain AchievementType to application AchievementType.
     * @param domainAchievement the domain achievement type
     * @return application layer AchievementType
     */
    public AchievementType mapToAchievementType(
            mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType domainAchievement) {
        if (domainAchievement == null) {
            return null;
        }
        return AchievementType.valueOf(domainAchievement.name());
    }

    /**
     * Maps a domain Tile to TileDTO.
     * @param tile the domain tile
     * @return TileDTO
     */
    public Tile mapToTileDTO(mci.dibse.crazylabyrinth.gameserver.domain.model.Tile tile) {
        if (tile == null) {
            return null;
        }
        return new Tile(
            tile.getShape(),
            tile.isFixed(),
            tile.getTreasure(),
            tile.getBonus(),
            tile.getEntrances()
        );
    }
}

