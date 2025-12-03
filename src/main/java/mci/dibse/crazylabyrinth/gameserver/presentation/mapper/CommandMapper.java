package mci.dibse.crazylabyrinth.gameserver.presentation.mapper;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps WebSocket presentation DTOs to application layer commands.
 * This mapper isolates the presentation layer from domain types.
 */
@Component
public class CommandMapper {

    public mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.ConnectCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand(
            wsCmd.username()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.MovePawnCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand(
            new Coordinates(wsCmd.targetCoordinates().getX(), wsCmd.targetCoordinates().getY())
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.PushTileCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand(
            wsCmd.rowOrColIndex(),
            Direction.valueOf(wsCmd.direction()),
            wsCmd.tileEntrances().stream()
                .map(Direction::valueOf)
                .collect(Collectors.toList())
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.StartGameCommand wsCmd) {
        // Map BoardSizeDTO to domain BoardSize
        var boardSizeDto = wsCmd.boardSize();
        mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize boardSize =
            new mci.dibse.crazylabyrinth.gameserver.domain.model.BoardSize(
                boardSizeDto.getRows() != null ? boardSizeDto.getRows() : 7,
                boardSizeDto.getCols() != null ? boardSizeDto.getCols() : 7
            );

        return new mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand(
            boardSize,
            wsCmd.treasureCardCount(),
            wsCmd.totalBonusCount(),
            wsCmd.gameDurationInSeconds()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.ToggleAICommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.ToggleAICommand wsCmd) {
        // Map enabled boolean directly
        return new mci.dibse.crazylabyrinth.gameserver.application.command.ToggleAICommand(
            wsCmd.enabled()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UseBeamCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand(
            new Coordinates(wsCmd.targetCoordinates().getX(), wsCmd.targetCoordinates().getY())
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.UseSwapCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UseSwapCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.UseSwapCommand(
            wsCmd.targetPlayerId()
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UsePushFixedCommand wsCmd) {
        return new mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand(
            wsCmd.rowOrColIndex(),
            Direction.valueOf(wsCmd.direction()),
            wsCmd.tileEntrances().stream()
                .map(Direction::valueOf)
                .collect(Collectors.toList())
        );
    }

    public mci.dibse.crazylabyrinth.gameserver.application.command.UsePushTwiceCommand toApplication(
            mci.dibse.crazylabyrinth.gameserver.presentation.dto.command.UsePushTwiceCommand wsCmd) {
        // UsePushTwiceCommand takes no parameters - the game state tracks push details
        return new mci.dibse.crazylabyrinth.gameserver.application.command.UsePushTwiceCommand();
    }
}

