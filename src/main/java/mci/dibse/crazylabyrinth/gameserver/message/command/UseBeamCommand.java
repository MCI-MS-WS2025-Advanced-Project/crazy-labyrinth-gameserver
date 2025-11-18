package mci.dibse.crazylabyrinth.gameserver.message.command;

import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.enums.CommandType;
import java.util.Objects;

public class UseBeamCommand extends Command {
    private Coordinates targetCoordinates;

    public UseBeamCommand() {
        super(CommandType.USE_BEAM);
    }

    public UseBeamCommand(Coordinates targetCoordinates) {
        super(CommandType.USE_BEAM);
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
        UseBeamCommand that = (UseBeamCommand) o;
        return Objects.equals(targetCoordinates, that.targetCoordinates);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), targetCoordinates);
    }

    @Override
    public String toString() {
        return "UseBeamCommand{" +
               "targetCoordinates=" + targetCoordinates +
               ", type=" + getType() +
               '}';
    }
}

