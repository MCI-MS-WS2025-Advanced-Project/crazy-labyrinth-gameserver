package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import org.springframework.stereotype.Component;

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
     * Enriches players with session state to avoid infrastructure depending on application services.
     * @param game the game domain model
     * @return GameStateDTO representing the game state
     */
    public GameState mapToGameStateDTO(Game game) {
        List<PlayerWithSessionState> playerWithSessionStates = game.getPlayers().stream()
                .map(player -> new PlayerWithSessionState(
                        player,
                        playerSessionService.isAdmin(player.getId()),
                        playerSessionService.isReady(player.getId())
                ))
                .collect(Collectors.toList());

        return new GameState(
            game.getId(),
            game.getStatus().name(),
            mapBoardToDTO(game),
                playerWithSessionStates,  // Enriched players with session state
            game.getCurrentPlayer() != null ? game.getCurrentPlayer().getId() : null,
            game.getTurnState().name()
        );
    }

    /**
     * Returns enriched players for lobby state.
     * Enriches domain Players with session state before passing to infrastructure.
     * @param game the game domain model
     * @return list of enriched players
     */
    public List<PlayerWithSessionState> getPlayerWithSessionState(Game game) {
        return game.getPlayers().stream()
                .map(player -> new PlayerWithSessionState(
                        player,
                        playerSessionService.isAdmin(player.getId()),
                        playerSessionService.isReady(player.getId())
                ))
                .collect(Collectors.toList());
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
        Tile[][] tiles =
            new Tile[game.getBoard().getRows()][game.getBoard().getCols()];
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
     * Returns domain Treasure directly - no mapping needed.
     * Application layer can use domain Treasure as it's immutable value object.
     * Phase 3: No longer creates application Treasure wrapper.
     */
    public Treasure mapToTreasureDTO(
            Treasure treasure) {
        return treasure;  // Use domain Treasure directly
    }

    /**
     * Returns domain Tile directly - no mapping needed.
     * Application layer can use domain Tile as it's immutable entity.
     * Phase 3: No longer creates application Tile wrapper.
     */
    public Tile mapToTileDTO(
            Tile tile) {
        return tile;  // Use domain Tile directly
    }
}

