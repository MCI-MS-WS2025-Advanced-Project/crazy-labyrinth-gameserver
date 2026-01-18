package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.GameAlreadyStartedException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.LobbyFullException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.UsernameTakenException;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.PlayerStateAssembler;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Use case for connecting a player to the game lobby.
 * <p>
 * Validates player credentials, assigns a color and admin role if applicable, creates or
 * reuses a lobby game, and publishes events to notify other connected clients.
 * </p>
 */
@Service
public class ConnectPlayerLobbyUseCase {

    private static final Logger log = LoggerFactory.getLogger(ConnectPlayerLobbyUseCase.class);

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Factory for creating new game lobbies.
     */
    private final GameFactory gameFactory;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Coordinator for application lifecycle transitions.
     */
    private final ApplicationLifecycleService lifecycleCoordinator;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;


    /**
     * Assembler for enriching player session states.
     */
    private final PlayerStateAssembler playerStateAssembler;

    /**
     * Maximum number of concurrent players allowed in a game.
     */
    private final Integer maxPlayers;

    /**
     * Service for game-level locking to prevent race conditions.
     */
    private final GameLockService gameLockService;

    /**
     * Constructs a ConnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param gameFactory factory for creating lobbies
     * @param playerContextService unified service for player context
     * @param lifecycleCoordinator coordinator for lifecycle transitions
     * @param applicationEventPublisher event publisher
     * @param playerStateAssembler assembler for player session states
     * @param maxPlayers maximum players configuration
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public ConnectPlayerLobbyUseCase(
            GameRepositoryPort gameRepository,
            GameFactory gameFactory,
            PlayerContextService playerContextService,
            ApplicationLifecycleService lifecycleCoordinator,
            ApplicationEventPublisher applicationEventPublisher,
            PlayerStateAssembler playerStateAssembler,
            @Value("${game.lobby.max-players}") Integer maxPlayers,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.playerContextService = playerContextService;
        this.lifecycleCoordinator = lifecycleCoordinator;
        this.applicationEventPublisher = applicationEventPublisher;
        this.playerStateAssembler = playerStateAssembler;
        this.maxPlayers = maxPlayers;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the player connection use case for new players joining the lobby.
     * <p>
     * Validates that the player can join (lobby not full, game not in progress),
     * validates username uniqueness, assigns an available color, creates or reuses
     * a lobby, generates an identifier token, and publishes events to notify other clients.
     * </p>
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param playerIdToAssign the player ID to assign to the new player
     * @param cmd the connect command with player information
     * @return the player ID of the newly connected player
     * @throws GameAlreadyStartedException if the game has already started
     * @throws LobbyFullException if the lobby is full
     * @throws UsernameTakenException if the username is already taken
     * @throws IllegalArgumentException if the username is empty or null
     */
    public String execute(String playerIdToAssign, ConnectCommand cmd) {
        log.debug("Executing ConnectPlayerLobbyUseCase: username={}", cmd.username());

        return gameLockService.executeWithLock(() -> {
            Game game = getOrCreateLobby();

            validateCanJoin(game);
            validateUsername(game, cmd.username());

            boolean isAdmin = game.getPlayers().isEmpty();
            String newPlayerId = playerIdToAssign != null ? playerIdToAssign : UUID.randomUUID().toString();
            PlayerColor assignedColor = assignNextAvailableColor(game);

            log.info("Adding player to lobby: playerId={}, username={}, color={}, isAdmin={}",
                    newPlayerId, cmd.username(), assignedColor, isAdmin);

            Player newPlayer = new Player(newPlayerId, cmd.username(), assignedColor);
            game.addPlayer(newPlayer);
            gameRepository.save(game);

            playerContextService.registerPlayer(newPlayerId, isAdmin);

            String identifierToken = playerContextService.generateToken(newPlayerId);

            publishEvents(newPlayerId, identifierToken, game);

            log.debug("Player successfully added to lobby: playerId={}, totalPlayers={}",
                    newPlayerId, game.getPlayerCount());

            return newPlayerId;
        });
    }

    private Game getOrCreateLobby() {
        Game game = gameRepository.getGame();

        if (game == null) {
            log.info("Creating new game lobby");
            lifecycleCoordinator.prepareForNewLobby();
            game = gameFactory.createLobby();
            gameRepository.save(game);
            return game;
        }

        return game;
    }

    private void validateCanJoin(Game game) {
        if (game.getStatus() != GameStatus.LOBBY) {
            throw new GameAlreadyStartedException("Cannot join a game in progress.");
        }

        if (game.getPlayers().size() >= maxPlayers) {
            throw new LobbyFullException("Lobby is full.");
        }
    }

    private void validateUsername(Game game, String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        String trimmedUsername = username.trim();
        boolean usernameTaken = game.getPlayers().stream()
                .anyMatch(p -> p.getName() != null && p.getName().equalsIgnoreCase(trimmedUsername));

        if (usernameTaken) {
            throw new UsernameTakenException("Username already taken.");
        }
    }


    private PlayerColor assignNextAvailableColor(Game game) {
        PlayerColor[] colors = PlayerColor.values();

        for (PlayerColor color : colors) {
            boolean colorInUse = game.getPlayers().stream()
                    .anyMatch(p -> p.getColor() == color);
            if (!colorInUse) {
                return color;
            }
        }

        int count = game.getPlayerCount();
        return colors[count % colors.length];
    }

    private void publishEvents(
            String playerId,
            String identifierToken,
            Game game) {
        applicationEventPublisher.publish(new PlayerConnectedEvent(playerId, identifierToken));
        applicationEventPublisher.publish(new LobbyStateChangedEvent(game.getPlayers()));
    }
}