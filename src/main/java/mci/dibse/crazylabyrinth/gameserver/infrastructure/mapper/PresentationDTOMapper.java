package mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.application.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.application.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.application.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.AchievementType;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper that transforms application layer DTOs to presentation layer DTOs.
 * This adapter isolates the presentation layer from internal application structures.
 * All enum mappings are explicit for consistency and predictability.
 */
@Component
public class PresentationDTOMapper {

    // ========== Enum Mapping Methods ==========

    private mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor mapPlayerColor(
            mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor domainColor) {
        if (domainColor == null) return null;
        return switch (domainColor) {
            case RED -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor.RED;
            case BLUE -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor.BLUE;
            case GREEN -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor.GREEN;
            case YELLOW -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.PlayerColor.YELLOW;
        };
    }

    private mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction mapDirection(
            mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction domainDirection) {
        if (domainDirection == null) return null;
        return switch (domainDirection) {
            case UP -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction.UP;
            case DOWN -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction.DOWN;
            case LEFT -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction.LEFT;
            case RIGHT -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction.RIGHT;
        };
    }

    private mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType mapBonusType(
            mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType domainBonusType) {
        if (domainBonusType == null) return null;
        return switch (domainBonusType) {
            case BEAM -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType.BEAM;
            case PUSH_FIXED -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType.PUSH_FIXED;
            case SWAP -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType.SWAP;
            case PUSH_TWICE -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.BonusType.PUSH_TWICE;
        };
    }

    private mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType mapAchievementType(
            mci.dibse.crazylabyrinth.gameserver.domain.model.enums.AchievementType domainAchievement) {
        if (domainAchievement == null) return null;
        return switch (domainAchievement) {
            case RUNNER -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.RUNNER;
            case PUSHER -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.PUSHER;
            case BLOCKER -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.BLOCKER;
            case TIME_WASTER -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.TIME_WASTER;
            case HATTRICK -> mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.HATTRICK;
        };
    }

    /**
     * Maps application AchievementType to presentation AchievementType.
     * @param appAchievement the application achievement type
     * @return presentation layer AchievementType
     */
    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType mapAchievementType(
            AchievementType appAchievement) {
        if (appAchievement == null) return null;
        return mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.AchievementType.valueOf(appAchievement.name());
    }

    // ========== DTO Mapping Methods ==========

    public PlayerInfoDTO toPresentation(PlayerInfo playerInfo) {
        if (playerInfo == null) return null;
        return new PlayerInfoDTO(
                playerInfo.getId(),
                playerInfo.getName(),
                mapPlayerColor(playerInfo.getColor()),
                playerInfo.isAdmin(),
                playerInfo.isReady()
        );
    }

    public List<PlayerInfoDTO> toPresentation(List<PlayerInfo> playerInfos) {
        return playerInfos.stream()
                .map(this::toPresentation)
                .collect(Collectors.toList());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure treasure) {
        if (treasure == null) return null;
        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO(treasure.id(), treasure.name());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO toPresentation(
            Treasure treasure) {
        if (treasure == null) return null;
        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TreasureDTO(
                treasure.getId(),
                treasure.getName()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates coordinates) {
        if (coordinates == null) return null;
        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.CoordinatesDTO(coordinates.x(), coordinates.y());
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO toPresentation(Tile tile) {
        if (tile == null) return null;

        // Map bonus to BonusDTO if present
        mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BonusDTO bonusDTO = null;
        if (tile.getBonus() != null) {
            bonusDTO = new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.BonusDTO(
                    tile.getBonus().getId(),
                    mapBonusType(tile.getBonus().getType())
            );
        }

        return new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.TileDTO(
                tile.getEntrances().stream()
                        .map(this::mapDirection)
                        .collect(Collectors.toList()),
                toPresentation(tile.getTreasure()),
                bonusDTO,
                tile.isFixed()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PushActionInfoDTO toPresentation(mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo pushInfo) {
        if (pushInfo == null) return null;
        return new PushActionInfoDTO(
                pushInfo.index(),
                mapDirection(pushInfo.direction())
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

    public mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO toPresentation(PlayerState player) {
        if (player == null) return null;

        mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO presentation =
                new mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO();
        presentation.setId(player.getId());
        presentation.setName(player.getName());
        presentation.setColor(mapPlayerColor(player.getColor()));
        presentation.setAdmin(player.isAdmin());
        presentation.setReady(player.isReady());
        presentation.setCurrentPosition(toPresentation(player.getCurrentPosition()));
        presentation.setHomePosition(toPresentation(player.getHomePosition()));
        presentation.setTreasuresFound(player.getTreasuresFound().stream()
                .map(this::toPresentation)
                .collect(Collectors.toList()));
        presentation.setCurrentTreasure(toPresentation(player.getCurrentTreasure()));
        presentation.setRemainingTreasureCount(player.getRemainingTreasureCount());
        presentation.setAchievements(player.getAchievements().stream()
                .map(this::mapAchievementType)
                .collect(Collectors.toList()));
        presentation.setAvailableBonuses(player.getAvailableBonuses().stream()
                .map(this::mapBonusType)
                .collect(Collectors.toList()));

        return presentation;
    }

    public List<mci.dibse.crazylabyrinth.gameserver.presentation.dto.model.PlayerStateDTO> toPresentationPlayerStates(List<PlayerState> players) {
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