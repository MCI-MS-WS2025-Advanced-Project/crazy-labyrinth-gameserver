package mci.dibse.crazylabyrinth.gameserver.service;

import mci.dibse.crazylabyrinth.gameserver.message.command.Command;

/**
 * Service responsible for handling game commands from clients.
 */
public interface CommandHandlerService {

    /**
     * Handle a command from a client.
     *
     * @param sessionId the session ID
     * @param command the command to handle
     */
    void handleCommand(String sessionId, Command command);
}

