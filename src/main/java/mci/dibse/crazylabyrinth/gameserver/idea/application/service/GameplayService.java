package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Treasure;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameplayService {

    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final PathFindingService pathFinder;
    private final GameTimerService timerService;
    private final NotificationService notificationService;
    private final AiDecisionService aiService;

    public GameplayService(GameFactory gameFactory,
                           GameRepository gameRepository,
                           PathFindingService pathFinder,
                           GameTimerService timerService,
                           NotificationService notificationService,
                           AiDecisionService aiService) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.pathFinder = pathFinder;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.aiService = aiService;
    }

    /**
     * @param adminId
     * @param config
     */
    public void startGame(String adminId, StartGameCommand config) {
        Game lobbyGame = gameRepository.getGame();

        if (lobbyGame == null) {
            throw new GameDomainException.GeneralGameException("No lobby found. Connect players first.");
        }
        if (lobbyGame.getStatus() != GameStatus.LOBBY) {
            throw new GameDomainException.GeneralGameException("Game has already started or finished.");
        }

        Player admin = lobbyGame.getPlayer(adminId);
        if (!admin.isAdmin()) {
            throw new GameDomainException.GeneralGameException("Only the admin can start the game.");
        }

        if (lobbyGame.getPlayers().size() < 2) {
            throw new GameDomainException.GeneralGameException("Need at least 2 players to start.");
        }

        List<PlayerInfo> currentInfos = lobbyGame.getPlayers().stream()
                .map(p -> new PlayerInfo(p.getId(), p.getName(), p.getColor(), p.isAdmin(), p.isReady()))
                .toList();

        Game initializedGame = gameFactory.createInitializedGame(
                currentInfos,
                config.getBoardSize().getRows(),
                config.getBoardSize().getCols(),
                config.getTreasureCardCount(),
                config.getTotalBonusCount()
        );

        initializedGame.start();
        gameRepository.save(initializedGame);
        timerService.startGameTimer(config.getGameDurationInSeconds());
        timerService.startTurnTimer(initializedGame.getCurrentPlayer().getId());
        gameRepository.save(initializedGame);
        notificationService.notifyGameStarted(initializedGame);
        notificationService.notifyPlayerTurn(initializedGame.getCurrentPlayer(), timerService.getTotalTurnTimeSeconds());
    }

    /**
     * @param playerId
     * @param enabled
     */
    public void toggleAi(String playerId, boolean enabled) {
        Game game = gameRepository.getGame();
        if (game == null) return;

        Player player = game.getPlayer(playerId);
        player.setAiControlled(enabled);

        notificationService.notifyGameStateUpdate(game);

        if (game.getStatus() == GameStatus.IN_PROGRESS && enabled && game.isCurrentPlayer(playerId)) {
            aiService.performFullTurn(game, this);
        }
    }

    /**
     * @param playerId
     * @param cmd
     */
    public void pushTile(String playerId, PushTileCommand cmd) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_PUSH);

        Board board = game.getBoard();
        board.shift(cmd.getRowOrColIndex(), cmd.getDirection(), cmd.getTileEntrances());

        for (Player p : game.getPlayers()) {
            p.onBoardShift(cmd.getRowOrColIndex(), cmd.getDirection(), board.getRows(), board.getCols());
        }

        game.setTurnState(TurnState.WAITING_FOR_MOVE);
        gameRepository.save(game);
        notificationService.notifyGameStateUpdate(game);
    }

    /**
     * @param playerId
     * @param cmd
     */
    public void movePawn(String playerId, MovePawnCommand cmd) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_MOVE);

        Player player = game.getCurrentPlayer();
        Coordinates target = cmd.getTargetCoordinates();

        if (!player.getCurrentPosition().equals(target)) {
            if (!pathFinder.isPathValid(game.getBoard(), player.getCurrentPosition(), target)) {
                throw new GameDomainException.InvalidMoveException("Path is blocked or invalid.");
            }
        }

        player.moveTo(target);
        handleTileInteraction(game, player, target);

        if (player.hasWon()) {
            finishGame(game, player);
        } else {
            advanceTurn(game);
        }
    }

    /**
     * @param playerId
     * @param cmd
     */
    public void useBeamBonus(String playerId, UseBeamCommand cmd) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_MOVE);

        Player player = game.getCurrentPlayer();

        if (!player.useBonus(BonusType.BEAM)) {
            throw new GameDomainException.BonusNotAvailableException("You do not have a Beam bonus.");
        }

        Coordinates target = cmd.getTargetCoordinates();
        game.getBoard().getTileAt(target);

        player.moveTo(target);
        handleTileInteraction(game, player, target);
        notificationService.notifyGameStateUpdate(game);

        if (player.hasWon()) {
            finishGame(game, player);
        } else {
            advanceTurn(game);
        }
    }

    /**
     * @param playerId
     * @param targetPlayerId
     */
    public void useSwapBonus(String playerId, String targetPlayerId) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_PUSH);

        Player actor = game.getCurrentPlayer();

        if (!actor.useBonus(BonusType.SWAP)) {
            throw new GameDomainException.BonusNotAvailableException("No Swap bonus available.");
        }

        game.executeSwap(playerId, targetPlayerId);
        gameRepository.save(game);
        notificationService.notifyGameStateUpdate(game);
    }

    /**
     * @param playerId
     * @param cmd
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand cmd) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_PUSH);

        Player p = game.getCurrentPlayer();
        if (!p.useBonus(BonusType.PUSH_FIXED)) {
            throw new GameDomainException.BonusNotAvailableException("No Push Fixed bonus.");
        }

        game.getBoard().shiftForce(cmd.getRowOrColIndex(), cmd.getDirection(), cmd.getTileEntrances());

        for (Player player : game.getPlayers()) {
            player.onBoardShift(cmd.getRowOrColIndex(), cmd.getDirection(), game.getBoard().getRows(), game.getBoard().getCols());
        }

        game.setTurnState(TurnState.WAITING_FOR_MOVE);
        gameRepository.save(game);
        notificationService.notifyGameStateUpdate(game);
    }

    /**
     * @param playerId
     */
    public void usePushTwiceBonus(String playerId) {
        Game game = getGameAndValidateRunning();
        validateTurn(game, playerId, TurnState.WAITING_FOR_MOVE);

        Player p = game.getCurrentPlayer();
        if (!p.tryUseBonus(BonusType.PUSH_TWICE)) {
            throw new GameDomainException.BonusNotAvailableException("No Push Twice bonus.");
        }

        game.setTurnState(TurnState.WAITING_FOR_PUSH);
        gameRepository.save(game);
        notificationService.notifyGameStateUpdate(game);
    }

    /**
     * @param playerId
     */
    public void handleTurnTimeout(String playerId) {
        Game game = gameRepository.getGame();

        // Safety checks
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) return;
        if (!game.getCurrentPlayer().getId().equals(playerId)) return;

        // 1. Force AI Mode
        Player p = game.getCurrentPlayer();
        p.setAiControlled(true);

        notificationService.notifyPlayerDisconnected(playerId);

        if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
            aiService.performFullTurn(game, this);
        } else if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
            aiService.performMovePawn(game, this);
        }
    }

    /**
     * Centralized logic for landing on a tile (Treasure collection & Bonus pickup)
     */
    private void handleTileInteraction(Game game, Player player, Coordinates target) {
        Tile tile = game.getBoard().getTileAt(target);

        Treasure nextTarget = player.checkTreasureOnTile(tile.getTreasure());
        if (nextTarget != null) {
            notificationService.notifyNextTreasure(player.getId(), nextTarget);
        }

        if (tile.getBonus() != null) {
            player.addBonus(tile.getBonus().getType());
            tile.removeBonus();
        }
    }

    /**
     * Moves the game to the next player and resets timers.
     */
    private void advanceTurn(Game game) {
        game.nextTurn();
        timerService.startTurnTimer(game.getCurrentPlayer().getId());
        gameRepository.save(game);
        notificationService.notifyPlayerTurn(game.getCurrentPlayer(), timerService.getTotalTurnTimeSeconds());
        if (game.getCurrentPlayer().isAiControlled()) {
            aiService.performFullTurn(game, this);
        }
    }

    private void finishGame(Game game, Player winner) {
        game.setStatus(GameStatus.FINISHED);
        game.setWinner(winner);
        timerService.stopGameTimer();
        timerService.stopTurnTimer();
        gameRepository.save(game);
        //TODO create ranking
        notificationService.notifyGameOver(winner);
    }


    /**
     * Gatekeeper: Ensures we have a valid running game.
     */
    private Game getGameAndValidateRunning() {
        Game game = gameRepository.getGame();

        if (game == null) {
            throw new GameDomainException.GeneralGameException("Game not initialized.");
        }
        if (game.getStatus() == GameStatus.LOBBY) {
            throw new GameDomainException.GeneralGameException("Game has not started yet. Please wait for the admin.");
        }
        if (game.getStatus() == GameStatus.FINISHED) {
            throw new GameDomainException.GeneralGameException("Game is finished.");
        }
        return game;
    }

    /**
     * Validation: Ensures correct player and correct phase.
     */
    private void validateTurn(Game game, String playerId, TurnState requiredPhase) {
        if (!game.isCurrentPlayer(playerId)) {
            throw new IllegalArgumentException("It is not your turn!");
        }
        if (requiredPhase != null && game.getTurnState() != requiredPhase) {
            throw new GameDomainException.GeneralGameException("Wrong phase. Expected: " + requiredPhase);
        }
    }
}