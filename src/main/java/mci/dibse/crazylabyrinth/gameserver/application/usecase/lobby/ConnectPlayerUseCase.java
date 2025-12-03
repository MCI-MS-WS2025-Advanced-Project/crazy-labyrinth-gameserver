package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.PlayerColor;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Use case for connecting a player to the game lobby.
 * Handles player connection validation, lobby creation/reset, color assignment, and admin designation.
 * Follows single responsibility: orchestrates the player connection flow.
 */
@Service
public class ConnectPlayerUseCase {

    private final GameRepositoryPort gameRepository;
    private final GameFactory gameFactory;
    private final PlayerSessionService playerSessionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;
    private final Integer maxPlayers;

    public ConnectPlayerUseCase(
            GameRepositoryPort gameRepository,
            GameFactory gameFactory,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper,
            @Value("${game.lobby.max-players}") Integer maxPlayers) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
        this.maxPlayers = maxPlayers;
    }

    /**
     * Executes the player connection use case.
     * @param cmd The connect command containing player info
     * @return The assigned player ID
     * @throws GameException.GeneralGameException if validation fails
     */
    public String execute(ConnectCommand cmd) {
        Game game = getOrCreateLobby();

        validateCanJoin(game);
        validateUsername(game, cmd.username());

        boolean isAdmin = game.getPlayers().isEmpty();
        String newPlayerId = generatePlayerId(cmd.playerId());
        PlayerColor assignedColor = assignNextAvailableColor(game);

        Player newPlayer = new Player(newPlayerId, cmd.username(), assignedColor);
        game.addPlayer(newPlayer);
        gameRepository.save(game);

        playerSessionService.registerPlayer(newPlayerId, isAdmin);

        //TODO temporary auto-ready until an endpoint for setting ready exists
        playerSessionService.setReady(newPlayerId, true);

        publishEvents(newPlayerId, game);

        return newPlayerId;
    }

    private Game getOrCreateLobby() {
        Game game = gameRepository.getGame();

        if (game == null) {
            playerSessionService.clearAll();
            game = gameFactory.createLobby();
            gameRepository.save(game);
            return game;
        }

        if (game.getStatus() == GameStatus.FINISHED) {
            playerSessionService.clearAll();
            gameRepository.clear();
            game = gameFactory.createLobby();
            gameRepository.save(game);
        }

        return game;
    }

    private void validateCanJoin(Game game) {
        if (game.getStatus() != GameStatus.LOBBY) {
            throw new GameException.GeneralGameException("Cannot join a game in progress.");
        }

        if (game.getPlayers().size() >= maxPlayers) {
            throw new GameException.GeneralGameException("Lobby is full.");
        }
    }

    private void validateUsername(Game game, String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new GameException.GeneralGameException("Username cannot be empty.");
        }

        String trimmedUsername = username.trim();
        boolean usernameTaken = game.getPlayers().stream()
                .anyMatch(p -> p.getName() != null && p.getName().equalsIgnoreCase(trimmedUsername));

        if (usernameTaken) {
            throw new GameException.GeneralGameException("Username already taken.");
        }
    }

    private String generatePlayerId(String requestedPlayerId) {
        return (requestedPlayerId != null && !requestedPlayerId.isBlank())
                ? requestedPlayerId
                : UUID.randomUUID().toString();
    }

    private PlayerColor assignNextAvailableColor(Game game) {
        int count = game.getPlayerCount();
        PlayerColor[] colors = PlayerColor.values();
        return colors[count % colors.length];
    }

    private void publishEvents(String playerId, Game game) {
        applicationEventPublisher.publish(new PlayerConnectedEvent(playerId));
        applicationEventPublisher.publish(new LobbyStateChangedEvent(
                applicationDtoMapper.getPlayerWithSessionState(game)
        ));
    }
}