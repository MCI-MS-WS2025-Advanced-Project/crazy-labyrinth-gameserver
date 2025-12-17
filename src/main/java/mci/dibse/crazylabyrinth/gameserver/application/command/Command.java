package mci.dibse.crazylabyrinth.gameserver.application.command;

/**
 * Marker interface for all application layer commands.
 * <p>
 * Commands are immutable data structures representing player actions and intentions.
 * These are pure application layer contracts, free from any infrastructure concerns
 * like serialization or web protocols.
 * </p>
 */
public interface Command {

    /**
     * Returns the command type enumeration.
     * @return the command type
     */
    CommandType getType();
}
