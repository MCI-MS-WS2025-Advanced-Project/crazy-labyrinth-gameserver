package mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.application.model.GamePlayer;
import mci.dibse.crazylabyrinth.gameserver.application.model.LobbyPlayer;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper that transforms application layer DTOs to presentation layer DTOs.
 * This adapter isolates the presentation layer from internal application structures.
 * <p>
 * Phase 2 Refactoring: Enum mapping methods removed. Presentation DTOs now use
 * domain enums directly (PlayerColor, Direction, BonusType, AchievementType).
 * This eliminates ~55 lines of unnecessary boilerplate mapping code.
 * </p>
 */
@Component
public class PresentationDTOMapper {


    // ========== DTO Mapping Methods ==========

    public PlayerInfoDTO toPresentation(LobbyPlayer lobbyPlayer) {
        if (lobbyPlayer == null) return null;
        return new PlayerInfoDTO(
                lobbyPlayer.getId(),
                lobbyPlayer.getName(),
                lobbyPlayer.getColor(),  // Domain enum used directly
                lobbyPlayer.isAdmin(),
                lobbyPlayer.isReady()
        );
    }

    public List<PlayerInfoDTO> toPresentation(List<LobbyPlayer> lobbyPlayers) {
        return lobbyPlayers.stream()
                .map(this::toPresentation)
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

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO toPresentation(GamePlayer player) {
        if (player == null) return null;

        // Create PlayerInfoDTO for composition
        PlayerInfoDTO playerInfo = new PlayerInfoDTO(
                player.getId(),
                player.getName(),
                player.getColor(),  // Domain enum used directly
                player.isAdmin(),
                player.isReady()
        );

        // Create PlayerStateDTO with composition
        mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO presentation =
                new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO();
        presentation.setPlayerInfo(playerInfo);  // Composition instead of inheritance
        presentation.setCurrentPosition(toPresentation(player.getCurrentPosition()));
        presentation.setHomePosition(toPresentation(player.getHomePosition()));
        presentation.setTreasuresFound(player.getTreasuresFound().stream()
                .map(this::toPresentation)
                .collect(Collectors.toList()));
        presentation.setCurrentTreasure(toPresentation(player.getCurrentTreasure()));
        presentation.setRemainingTreasureCount(player.getRemainingTreasureCount());
        presentation.setAchievements(new java.util.ArrayList<>(player.getAchievements()));  // Domain enum used directly
        presentation.setAvailableBonuses(new java.util.ArrayList<>(player.getAvailableBonuses()));  // Domain enum used directly

        return presentation;
    }

    public List<mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO> toPresentationPlayerStates(List<GamePlayer> players) {
        return players.stream()
                .map(this::toPresentation)
                .collect(Collectors.toList());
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