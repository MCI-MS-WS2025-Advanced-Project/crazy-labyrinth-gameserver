package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Maps WebSocket presentation DTOs to application layer commands.
 * This mapper isolates the presentation layer from domain types.
 */
@Component
public class CommandMapper {

    public ConnectCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.ConnectCommand wsCmd) {
        return new ConnectCommand(
            wsCmd.username()
        );
    }

    public MovePawnCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.MovePawnCommand wsCmd) {
        return new MovePawnCommand(
            new Coordinates(wsCmd.targetCoordinates().getX(), wsCmd.targetCoordinates().getY())
        );
    }

    public PushTileCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.PushTileCommand wsCmd) {
        return new PushTileCommand(
            wsCmd.rowOrColIndex(),
            Direction.valueOf(wsCmd.direction()),
            wsCmd.tileEntrances().stream()
                .map(Direction::valueOf)
                .collect(Collectors.toList())
        );
    }

    public StartGameCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.StartGameCommand wsCmd) {
        // Map BoardSizeDTO to domain BoardSize
        var boardSizeDto = wsCmd.boardSize();
        mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize boardSize =
            new mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize(
                boardSizeDto.getRows() != null ? boardSizeDto.getRows() : 7,
                boardSizeDto.getCols() != null ? boardSizeDto.getCols() : 7
            );

        return new StartGameCommand(
            boardSize,
            wsCmd.treasureCardCount(),
            wsCmd.totalBonusCount(),
            wsCmd.gameDurationInSeconds()
        );
    }

    public ToggleAICommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.ToggleAICommand wsCmd) {
        // Map enabled boolean directly
        return new ToggleAICommand(
            wsCmd.enabled()
        );
    }

    public UseBeamCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UseBeamCommand wsCmd) {
        return new UseBeamCommand(
            new Coordinates(wsCmd.targetCoordinates().getX(), wsCmd.targetCoordinates().getY())
        );
    }

    public UseSwapCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UseSwapCommand wsCmd) {
        return new UseSwapCommand(
            wsCmd.targetPlayerId()
        );
    }

    public UsePushFixedCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UsePushFixedCommand wsCmd) {
        return new UsePushFixedCommand(
            wsCmd.rowOrColIndex(),
            Direction.valueOf(wsCmd.direction()),
            wsCmd.tileEntrances().stream()
                .map(Direction::valueOf)
                .collect(Collectors.toList())
        );
    }

    public UsePushTwiceCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UsePushTwiceCommand wsCmd) {
        // UsePushTwiceCommand takes no parameters - the game state tracks push details
        return new UsePushTwiceCommand();
    }
}

