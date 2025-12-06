package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerIdentifierTokenService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for reconnecting a player to a running game.
 * <p>
 * Validates the identifier token, ensures the game is in progress (not in lobby or finished),
 * verifies the player exists in the game, and marks the player as connected.
 * Tokens can only be used to reconnect to running games.
 * </p>
 */
@Service
public class ReconnectPlayerGameUseCase {

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing player session state.
     */
    private final PlayerSessionService playerSessionService;

    /**
     * Service for managing player identifier tokens.
     */
    private final PlayerIdentifierTokenService tokenService;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Mapper for transforming models to DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Constructs a ReconnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerSessionService service for session management
     * @param tokenService service for managing player tokens
     * @param applicationEventPublisher event publisher
     * @param applicationDtoMapper mapper for models to DTOs
     */
    public ReconnectPlayerGameUseCase(
            GameRepositoryPort gameRepository,
            PlayerSessionService playerSessionService,
            PlayerIdentifierTokenService tokenService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.playerSessionService = playerSessionService;
        this.tokenService = tokenService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Executes the player reconnection use case.
     * <p>
     * Validates the token, ensures the game is running (not in lobby or finished),
     * verifies the player exists in the game, marks them as connected, and publishes
     * events to notify other clients.
     * </p>
     * @param identifierToken the identifier token for reconnection
     * @return the player ID associated with the token
     * @throws GameException.GeneralGameException if validation fails
     */
    public String execute(String identifierToken) {
        String playerId = tokenService.getPlayerIdByToken(identifierToken);

        if (playerId == null) {
            throw new GameException.GeneralGameException(
                "Invalid or expired reconnection token. Please connect as a new player.");
        }

        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() == GameStatus.LOBBY) {
            throw new GameException.GeneralGameException(
                "Reconnection token can only be used for running games. Please connect as a new player.");
        }

        boolean playerExists = game.getPlayers().stream()
            .anyMatch(p -> p.getId().equals(playerId));

        if (!playerExists) {
            throw new GameException.GeneralGameException(
                "Player not found in the current game. Token may be invalid.");
        }

        playerSessionService.setConnected(playerId, true);

        publishReconnectionEvents(playerId, identifierToken, game);

        return playerId;
    }

    /**
     * Publishes events for player reconnection.
     * @param playerId the player ID
     * @param identifierToken the identifier token
     * @param game the current game state
     */
    private void publishReconnectionEvents(String playerId, String identifierToken, Game game) {
        applicationEventPublisher.publish(new PlayerConnectedEvent(playerId, identifierToken));
        applicationEventPublisher.publish(new LobbyStateChangedEvent(
                applicationDtoMapper.getPlayerWithSessionState(game)
        ));

    }
}

