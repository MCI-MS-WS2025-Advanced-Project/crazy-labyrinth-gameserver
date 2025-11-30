package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.PlayerColor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for managing the game lobby, including player connections and disconnections.
 * Handles player assignment, admin designation, and lobby state notifications.
 */
@Service
public class LobbyService {

    /** Repository for game state management. */
    private final GameRepository gameRepository;
    /** Factory for creating new game instances. */
    private final GameFactory gameFactory;
    /** Service for sending lobby notifications. */
    private final NotificationService notificationService;

    /**
     * Constructs a LobbyService with required dependencies.
     * @param gameRepository Repository for game state
     * @param gameFactory Factory for game creation
     * @param notificationService Service for lobby notifications
     */
    public LobbyService(GameRepository gameRepository,
                        GameFactory gameFactory,
                        NotificationService notificationService) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.notificationService = notificationService;
    }

    /**
     * Handles a player trying to join the game lobby.
     * Creates a new lobby if none exists, assigns admin and color, and notifies clients.
     * @param cmd The connect command containing player info
     * @return The new or existing Player ID
     * @throws GameDomainException.GeneralGameException if joining a game in progress
     */
    public String handleConnect(ConnectCommand cmd) {
        Game game = gameRepository.getGame();

        if (game == null) {
            game = gameFactory.createLobby();
            gameRepository.save(game);
        }

        if (game.getStatus() != GameStatus.LOBBY) {
            throw new GameDomainException.GeneralGameException("Cannot join a game in progress.");
        }

        if (cmd.getPlayerId() != null) {
            boolean exists = game.getPlayers().stream()
                    .anyMatch(p -> p.getId().equals(cmd.getPlayerId()));
            if (exists) {
                return cmd.getPlayerId();
            }
        }

        boolean isAdmin = game.getPlayers().isEmpty();
        String newPlayerId = UUID.randomUUID().toString();
        PlayerColor assignedColor = assignNextAvailableColor(game);

        Player newPlayer = new Player(
                newPlayerId,
                cmd.getUsername(),
                isAdmin,
                assignedColor
        );

        game.getPlayers().add(newPlayer);

        notificationService.notifyLobbyState(game);

        return newPlayerId;
    }

    /**
     * Handles a player disconnecting from the lobby.
     * Removes the player, reassigns admin if needed, and notifies clients.
     * @param playerId The ID of the disconnecting player
     */
    public void handleDisconnect(String playerId) {
        Game game = gameRepository.getGame();
        if (game == null || game.getStatus() != GameStatus.LOBBY) {
            // If game is running, disconnection is handled differently (GameTimerService / AFK logic)
            // This method is primarily for leaving the LOBBY.
            return;
        }

        boolean removed = game.getPlayers().removeIf(p -> p.getId().equals(playerId));

        if (removed) {
            if (!game.getPlayers().isEmpty()) {
                boolean adminExists = game.getPlayers().stream().anyMatch(Player::isAdmin);
                if (!adminExists) {
                    Player newAdmin = game.getPlayers().getFirst();
                    newAdmin.setAdmin(true);
                }
            } else {
                gameRepository.clear();
            }

            if (gameRepository.getGame() != null) {
                notificationService.notifyLobbyState(game);
            }
        }
    }

    /**
     * Assigns the next available player color based on the current lobby state.
     * @param game The current game lobby
     * @return The assigned PlayerColor
     */
    private PlayerColor assignNextAvailableColor(Game game) {
        int count = game.getPlayers().size();
        PlayerColor[] colors = PlayerColor.values();
        return colors[count % colors.length];
    }
}