package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing the game lobby, including player connections and disconnections.
 * Handles player assignment, admin designation, and lobby state notifications.
 * Uses event-driven architecture - publishes events instead of calling NotificationService.
 */
@Service
public class LobbyService {

    /** Repository for game state management. */
    private final GameRepositoryPort gameRepository;
    /** Factory for creating new game instances. */
    private final GameFactory gameFactory;
    /** Publisher for application events. */
    private final ApplicationEventPublisher applicationEventPublisher;
    /** Service for managing game session state (admin, ready). */
    private final GameSessionService gameSessionService;
    /** Maximum number of players allowed in the lobby. */
    private final Integer maxPlayers;
    /** Mapper for converting domain models to DTOs. */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Constructs a LobbyService with required dependencies.
     * @param gameRepository Repository for game state
     * @param gameFactory Factory for game creation
     * @param applicationEventPublisher Publisher for application events
     * @param gameSessionService Service for managing game session state
     * @param maxPlayers Maximum players allowed in lobby
     * @param applicationDtoMapper Mapper for DTOs
     */
    public LobbyService(GameRepositoryPort gameRepository,
                        GameFactory gameFactory,
                        ApplicationEventPublisher applicationEventPublisher,
                        GameSessionService gameSessionService,
                        @Value("${game.lobby.max-players}") Integer maxPlayers,
                        ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.applicationEventPublisher = applicationEventPublisher;
        this.gameSessionService = gameSessionService;
        this.maxPlayers = maxPlayers;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Handles a player trying to join the game lobby.
     * Creates a new lobby if none exists, assigns admin and color, and notifies clients.
     * Reinitializes the game if the previous game has finished.
     * @param cmd The connect command containing player info
     * @return The new or existing Player ID
     * @throws GameException.GeneralGameException if joining a game in progress
     */
    public String handleConnect(ConnectCommand cmd) {
        Game game = gameRepository.getGame();

        if (game == null) {
            gameSessionService.resetSession();
            game = gameFactory.createLobby();
            gameRepository.save(game);

        }

        if (game.getStatus() == GameStatus.FINISHED) {
            gameSessionService.resetSession();
            gameRepository.clear();
            game = gameFactory.createLobby();
            gameRepository.save(game);
        }

        if (game.getStatus() != GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Cannot join a game in progress.");
        }

        List<Player> players = game.getPlayers();
        if (players.size() >= maxPlayers) {
            throw new GameException.GeneralGameException("Lobby is full.");
        }

        String username = cmd.username() == null ? null : cmd.username().trim();
        boolean usernameTaken = players.stream()
                .anyMatch(p -> p.getName() != null && p.getName().equalsIgnoreCase(username));
        if (usernameTaken) {
            throw new GameException.GeneralGameException("Username already taken.");
        }

        boolean isAdmin = players.isEmpty();

        String newPlayerId = (cmd.playerId() != null && !cmd.playerId().isBlank())
            ? cmd.playerId()
            : UUID.randomUUID().toString();

        PlayerColor assignedColor = assignNextAvailableColor(game);

        Player newPlayer = new Player(
                newPlayerId,
                username,
                assignedColor
        );

        game.addPlayer(newPlayer);
        gameRepository.save(game);

        gameSessionService.initializePlayer(newPlayerId, isAdmin);

        //TODO temporary auto-ready until an endpoint for setting ready exists
        gameSessionService.setReady(newPlayerId, true);

        applicationEventPublisher.publish(new PlayerConnectedEvent(newPlayerId));
        applicationEventPublisher.publish(new LobbyStateChangedEvent(applicationDtoMapper.mapToPlayerInfoList(game)));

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
            return;
        }

        boolean removed = game.getPlayers().removeIf(p -> p.getId().equals(playerId));

        if (removed) {
            gameSessionService.removePlayer(playerId);

            if (!game.getPlayers().isEmpty()) {
                List<String> remainingPlayerIds = game.getPlayers().stream()
                        .map(Player::getId)
                        .toList();

                if (!gameSessionService.hasAdmin(remainingPlayerIds)) {
                    gameSessionService.promoteFirstToAdmin(remainingPlayerIds);
                }
            } else {
                gameRepository.clear();
                gameSessionService.resetSession();
            }

            if (gameRepository.getGame() != null) {
                applicationEventPublisher.publish(new LobbyStateChangedEvent(applicationDtoMapper.mapToPlayerInfoList(game)));
            }
        }
    }

    /**
     * Assigns the next available player color based on the current lobby state.
     * @param game The current game lobby
     * @return The assigned PlayerColor
     */
    private PlayerColor assignNextAvailableColor(Game game) {
        int count = game.getPlayerCount();
        PlayerColor[] colors = PlayerColor.values();
        return colors[count % colors.length];
    }
}