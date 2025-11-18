package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class MovePawnCommand extends Command {
    private Coordinates targetCoordinates;

    public MovePawnCommand() {
        super(CommandType.MOVE_PAWN);
    }

    public MovePawnCommand(Coordinates targetCoordinates) {
        super(CommandType.MOVE_PAWN);
        this.targetCoordinates = targetCoordinates;
    }

    public Coordinates getTargetCoordinates() {
        return targetCoordinates;
    }

    public void setTargetCoordinates(Coordinates targetCoordinates) {
        this.targetCoordinates = targetCoordinates;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MovePawnCommand that = (MovePawnCommand) o;
        return Objects.equals(targetCoordinates, that.targetCoordinates);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), targetCoordinates);
    }

    @Override
    public String toString() {
        return "MovePawnCommand{" +
               "targetCoordinates=" + targetCoordinates +
               ", type=" + getType() +
               '}';
    }
}

