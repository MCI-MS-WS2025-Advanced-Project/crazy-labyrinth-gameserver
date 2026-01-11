package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.*;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting presentation layer DTOs to application layer commands.
 * <p>
 * This mapper is part of the presentation layer and translates WebSocket DTOs
 * into application commands, maintaining proper hexagonal architecture boundaries.
 * The mapper includes the authenticated player ID in all commands that require it.
 * </p>
 */
@Component
public class CommandMapper {

    /**
     * Maps a ConnectCommandDTO to a ConnectCommand.
     *
     * @param dto the presentation DTO
     * @return the application command
     */
    public ConnectCommand toCommand(ConnectCommandDTO dto) {
        return new ConnectCommand(dto.username(), dto.identifierToken());
    }

    /**
     * Maps a StartGameCommandDTO to a StartGameCommand.
     *
     * @param playerId the authenticated player ID (admin)
     * @param dto the presentation DTO
     * @return the application command
     */
    public StartGameCommand toCommand(String playerId, StartGameCommandDTO dto) {
        var boardSizeDto = dto.boardSize();
        var boardSize = new mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize(
            boardSizeDto.getRows(),
            boardSizeDto.getCols()
        );
        return new StartGameCommand(
            playerId,
            boardSize,
            dto.treasureCardCount(),
            dto.totalBonusCount(),
            dto.gameDurationInSeconds()
        );
    }

    /**
     * Maps a ToggleAICommandDTO to a ToggleAICommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public ToggleAICommand toCommand(String playerId, ToggleAICommandDTO dto) {
        return new ToggleAICommand(playerId, dto.enabled());
    }

    /**
     * Maps a PushTileCommandDTO to a PushTileCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public PushTileCommand toCommand(String playerId, PushTileCommandDTO dto) {
        return new PushTileCommand(
            playerId,
            dto.rowOrColIndex(),
            dto.direction()
        );
    }

    /**
     * Maps a MovePawnCommandDTO to a MovePawnCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public MovePawnCommand toCommand(String playerId, MovePawnCommandDTO dto) {
        var targetCoordinatesDto = dto.targetCoordinates();
        var targetCoordinates = new mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates(
            targetCoordinatesDto.getRow(),
            targetCoordinatesDto.getColumn()
        );
        return new MovePawnCommand(playerId, targetCoordinates);
    }

    /**
     * Maps a UseBeamCommandDTO to a UseBeamCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public UseBeamCommand toCommand(String playerId, UseBeamCommandDTO dto) {
        var targetCoordinatesDto = dto.targetCoordinates();
        var targetCoordinates = new mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates(
            targetCoordinatesDto.getRow(),
            targetCoordinatesDto.getColumn()
        );
        return new UseBeamCommand(playerId, targetCoordinates);
    }

    /**
     * Maps a UseSwapCommandDTO to a UseSwapCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public UseSwapCommand toCommand(String playerId, UseSwapCommandDTO dto) {
        return new UseSwapCommand(playerId, dto.targetPlayerId());
    }

    /**
     * Maps a UsePushFixedCommandDTO to a UsePushFixedCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public UsePushFixedCommand toCommand(String playerId, UsePushFixedCommandDTO dto) {
        return new UsePushFixedCommand(
            playerId,
            dto.rowOrColIndex(),
            dto.direction()
        );
    }

    /**
     * Maps a UsePushTwiceCommandDTO to a UsePushTwiceCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public UsePushTwiceCommand toCommand(String playerId, UsePushTwiceCommandDTO dto) {
        return new UsePushTwiceCommand(playerId);
    }

    /**
     * Maps a RotateTileCommandDTO to a RotateTileCommand.
     *
     * @param playerId the authenticated player ID
     * @param dto the presentation DTO
     * @return the application command
     */
    public RotateTileCommand toCommand(String playerId, RotateTileCommandDTO dto) {
        return new RotateTileCommand(playerId);
    }
}

