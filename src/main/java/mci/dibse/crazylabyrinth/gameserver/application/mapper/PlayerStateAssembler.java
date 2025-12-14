package mci.dibse.crazylabyrinth.gameserver.application.mapper;

import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlayerStateAssembler {

    private final PlayerContextService playerContextService;

    public PlayerStateAssembler(PlayerContextService playerContextService) {
        this.playerContextService = playerContextService;
    }

    /**
     * Enriches a single domain Player with session details.
     */
    public PlayerWithSessionState toPlayerWithSessionState(Player player) {
        String playerId = player.getId();

        // Fetch application-specific state
        boolean isAdmin = playerContextService.isAdmin(playerId);
        boolean isConnected = playerContextService.isConnected(playerId);
        boolean isAi = playerContextService.isAiControlled(playerId);

        return new PlayerWithSessionState(player, isAdmin, isAi, isConnected);
    }

    /**
     * Enriches a list of domain Players.
     */
    public List<PlayerWithSessionState> toPlayerWithSessionStates(List<Player> players) {
        return players.stream()
                .map(this::toPlayerWithSessionState)
                .toList();
    }
}