package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper service that converts domain models to DTOs.
 * Provides a clean boundary between the domain and application layers,
 * preventing infrastructure from depending directly on domain models.
 */
@Component
public class ApplicationDTOMapper {

    private final PlayerContextService playerContextService;

    public ApplicationDTOMapper(
            PlayerContextService playerContextService) {
        this.playerContextService = playerContextService;
    }

    /**
     * Maps a Game domain model to GameStateDTO.
     *
     * @param game the game domain model
     * @return GameStateDTO representing the game state
     */
    public GameState mapToGameStateDTO(Game game) {
        List<PlayerWithSessionState> playerWithSessionStates = game.getPlayers().stream()
                .map(player -> new PlayerWithSessionState(
                        player,
                        playerContextService.isAdmin(player.getId()),
                        playerContextService.isAiControlled(player.getId())
                ))
                .collect(Collectors.toList());

        return new GameState(
            game.getId(),
            game.getStatus().name(),
            mapBoardToDTO(game),
            playerWithSessionStates,
            game.getCurrentPlayer() != null ? game.getCurrentPlayer().getId() : null,
            game.getTurnState().name()
        );
    }

    /**
     * Returns enriched players for lobby state.
     *
     * @param game the game domain model
     * @return list of enriched players
     */
    public List<PlayerWithSessionState> getPlayerWithSessionState(Game game) {
        return game.getPlayers().stream()
                .map(player -> new PlayerWithSessionState(
                        player,
                        playerContextService.isAdmin(player.getId()),
                        playerContextService.isAiControlled(player.getId())
                ))
                .collect(Collectors.toList());
    }

    /**
     * Maps Board from Game to GameBoardDTO.
     *
     * @param game the game domain model
     * @return GameBoardDTO representing the game board
     */
    private GameBoard mapBoardToDTO(Game game) {
        GameBoard dto = new GameBoard();
        dto.setRows(game.getBoard().getRows());
        dto.setCols(game.getBoard().getCols());

        Tile[][] tiles =
            new Tile[game.getBoard().getRows()][game.getBoard().getCols()];
        for (int row = 0; row < game.getBoard().getRows(); row++) {
            for (int col = 0; col < game.getBoard().getCols(); col++) {
                tiles[row][col] = game.getBoard().getTileAt(new Coordinates(row, col));
            }
        }
        dto.setTiles(tiles);
        dto.setSpareTile(game.getBoard().getSpareTile());
        dto.setLastPush(game.getBoard().getLastPush());

        return dto;
    }

    /**
     * Returns domain Treasure directly.
     *
     * @param treasure the domain Treasure object
     * @return the same Treasure object
     */
    public Treasure mapToTreasureDTO(Treasure treasure) {
        return treasure;
    }

    /**
     * Returns domain Tile directly.
     *
     * @param tile the domain Tile object
     * @return the same Tile object
     */
    public Tile mapToTileDTO(Tile tile) {
        return tile;
    }
}
