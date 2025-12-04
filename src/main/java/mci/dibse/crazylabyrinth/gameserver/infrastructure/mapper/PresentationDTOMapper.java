package mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;
import mci.dibse.crazylabyrinth.gameserver.application.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for transforming application layer models to presentation layer DTOs.
 * <p>
 * Pure data transformation component - transforms application models to presentation DTOs
 * for client communication without querying services or modifying state.
 * Maintains clean separation between application and presentation concerns.
 * </p>
 * <p>
 * Receives enriched application models from the application layer (with session state already
 * included) and maps them to presentation DTOs for JSON serialization and client transmission.
 * </p>
 */
@Component
public class PresentationDTOMapper {

    /**
     * Maps an enriched player to a PlayerInfoDTO for basic player information.
     * @param playerWithSessionState the enriched player with session state from application layer
     * @return PlayerInfoDTO for presentation, or null if input is null
     */
    public PlayerInfoDTO toPresentation(PlayerWithSessionState playerWithSessionState) {
        if (playerWithSessionState == null) return null;
        return new PlayerInfoDTO(
                playerWithSessionState.getPlayer().getId(),
                playerWithSessionState.getPlayer().getName(),
                playerWithSessionState.getPlayer().getColor(),
                playerWithSessionState.isAdmin(),
                playerWithSessionState.isReady()
        );
    }

    /**
     * Maps an enriched player to a PlayerStateDTO with complete game state information.
     * @param playerWithSessionState the enriched player with session state from application layer
     * @return PlayerStateDTO with full player game state, or null if input is null
     */
    public PlayerStateDTO toPresentationState(PlayerWithSessionState playerWithSessionState) {
        if (playerWithSessionState == null) return null;

        var player = playerWithSessionState.getPlayer();

        // Create PlayerInfoDTO for composition
        PlayerInfoDTO playerInfo = new PlayerInfoDTO(
                player.getId(),
                player.getName(),
                player.getColor(),
                playerWithSessionState.isAdmin(),
                playerWithSessionState.isReady()
        );

        // Create PlayerStateDTO with all game state
        PlayerStateDTO stateDTO = new PlayerStateDTO();
        stateDTO.setPlayerInfo(playerInfo);
        stateDTO.setCurrentPosition(toPresentation(player.getCurrentPosition()));
        stateDTO.setHomePosition(toPresentation(player.getHomePosition()));
        stateDTO.setTreasuresFound(player.getTreasuresFound().stream()
                .map(this::toPresentation)
                .collect(Collectors.toList()));
        stateDTO.setCurrentTreasure(toPresentation(player.getCurrentTarget()));
        stateDTO.setRemainingTreasureCount(player.getTreasureDeck().size());
        stateDTO.setAchievements(new java.util.ArrayList<>(player.getAchievements()));
        stateDTO.setAvailableBonuses(new java.util.ArrayList<>(player.getAvailableBonuses()));

        return stateDTO;
    }

    /**
     * Maps a list of enriched players to a list of PlayerStateDTOs.
     * @param playerWithSessionStates the enriched players from application layer
     * @return list of PlayerStateDTOs with full game state for each player
     */
    public List<PlayerStateDTO> toPresentationPlayerStates(List<PlayerWithSessionState> playerWithSessionStates) {
        return playerWithSessionStates.stream()
                .map(this::toPresentationState)
                .collect(Collectors.toList());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure treasure) {
        if (treasure == null) return null;
        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO(treasure.id(), treasure.name());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates coordinates) {
        if (coordinates == null) return null;
        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO(coordinates.x(), coordinates.y());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO toPresentation(
            mci.dibse.crazylabyrinth.gameserver.domain.model.Tile tile) {
        if (tile == null) return null;

        // Map bonus to BonusDTO if present
        mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BonusDTO bonusDTO = null;
        if (tile.getBonus() != null) {
            bonusDTO = new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BonusDTO(
                    tile.getBonus().getId(),
                    tile.getBonus().getType()  // Domain enum used directly
            );
        }

        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO(
                new java.util.ArrayList<>(tile.getEntrances()),  // Domain enum used directly
                toPresentation(tile.getTreasure()),
                bonusDTO,
                tile.isFixed()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PushActionInfoDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo pushInfo) {
        if (pushInfo == null) return null;
        return new PushActionInfoDTO(
                pushInfo.index(),
                pushInfo.direction()  // Domain enum used directly
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO toPresentation(GameBoard board) {
        if (board == null) return null;

        mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO[][] presentationTiles =
                new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO[board.getRows()][board.getCols()];
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getCols(); j++) {
                presentationTiles[i][j] = toPresentation(board.getTiles()[i][j]);
            }
        }

        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.GameBoardDTO(
                board.getRows(),
                board.getCols(),
                presentationTiles,
                toPresentation(board.getSpareTile()),
                toPresentation(board.getLastPush())
        );
    }



    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.RankingEntryDTO toPresentation(RankingEntry ranking) {
        if (ranking == null) return null;

        PlayerGameStatsDTO stats = new PlayerGameStatsDTO(
                ranking.getStats().getStepsTaken(),
                ranking.getStats().getTilesPushed(),
                ranking.getStats().getTreasuresCollected()
        );

        return new RankingEntryDTO(
                ranking.getPlayerId(),
                ranking.getRank(),
                ranking.getScore(),
                stats
        );
    }

    public List<mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.RankingEntryDTO> toPresentationRankings(List<RankingEntry> rankings) {
        return rankings.stream()
                .map(this::toPresentation)
                .collect(Collectors.toList());
    }
}