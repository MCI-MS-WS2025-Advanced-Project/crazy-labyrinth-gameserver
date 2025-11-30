package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameDomainException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.shared.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Treasure;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.context.event.EventListener;
import mci.dibse.crazylabyrinth.gameserver.application.event.TurnTimedOutEvent;

import java.util.Comparator;
import java.util.List;

/**
 * Service for handling gameplay logic, player actions, and game state transitions.
 * Coordinates game start, player moves, bonus usage, turn management, and notifications.
 */
@Service
public class GameplayService {

    /** Factory for creating game instances. */
    private final GameFactory gameFactory;
    /** Repository for persisting and retrieving game state. */
    private final GameRepository gameRepository;
    /** Service for validating movement paths. */
    private final PathFindingService pathFinder;
    /** Service for managing game and turn timers. */
    private final GameTimerService timerService;
    /** Service for sending notifications to clients. */
    private final NotificationService notificationService;
    /** Service for AI player decisions. */
    private final AiDecisionService aiService;
    /** Service for managing player connections. */
    private final ConnectionService connectionService;
    /** Default board size rows. */
    private final Integer defaultBoardSizeRows;
    /** Default board size columns. */
    private final Integer defaultBoardSizeCols;
    /** Default treasure card count. */
    private final Integer defaultTreasureCardCount;
    /** Default total bonus count. */
    private final Integer defaultTotalBonusCount;
    /** Default game duration in seconds. */
    private final Integer defaultGameDurationInSeconds;

    /**
     * Constructs a GameplayService with required dependencies.
     * @param gameFactory Factory for game creation
     * @param gameRepository Repository for game state
     * @param pathFinder Service for path validation
     * @param timerService Service for timers
     * @param notificationService Service for notifications
     * @param aiService Service for AI decisions
     * @param connectionService Service for managing player connections
     * @param defaultBoardSizeRows Default board rows
     * @param defaultBoardSizeCols Default board columns
     * @param defaultTreasureCardCount Default treasure card count
     * @param defaultTotalBonusCount Default total bonus count
     * @param defaultGameDurationInSeconds Default game duration in seconds
     */
    public GameplayService(GameFactory gameFactory,
                           GameRepository gameRepository,
                           PathFindingService pathFinder,
                           GameTimerService timerService,
                           NotificationService notificationService,
                           AiDecisionService aiService,
                           ConnectionService connectionService,
                           @Value("${game.default.board-size.rows:7}") Integer defaultBoardSizeRows,
                           @Value("${game.default.board-size.cols:7}") Integer defaultBoardSizeCols,
                           @Value("${game.default.treasure-count:3}") Integer defaultTreasureCardCount,
                           @Value("${game.default.bonus-count:2}") Integer defaultTotalBonusCount,
                           @Value("${game.default.game-duration.seconds:1800}") Integer defaultGameDurationInSeconds) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.pathFinder = pathFinder;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.aiService = aiService;
        this.connectionService = connectionService;
        this.defaultBoardSizeRows = defaultBoardSizeRows;
        this.defaultBoardSizeCols = defaultBoardSizeCols;
        this.defaultTreasureCardCount = defaultTreasureCardCount;
        this.defaultTotalBonusCount = defaultTotalBonusCount;
        this.defaultGameDurationInSeconds = defaultGameDurationInSeconds;
    }

    /**
     * Starts a new game with the provided configuration.
     * Validates lobby, admin, and player count before initializing the game.
     * @param adminId ID of the admin player
     * @param config Game configuration command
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

        int finalBoardSizeRows = config.getBoardSize() != null ? config.getBoardSize().getRows() : defaultBoardSizeRows;
        int finalBoardSizeCols = config.getBoardSize() != null ? config.getBoardSize().getCols() : defaultBoardSizeCols;
        int finalTreasureCardCount = config.getTreasureCardCount() != null ? config.getTreasureCardCount() : defaultTreasureCardCount;
        int finalTotalBonusCount = config.getTotalBonusCount() != null ? config.getTotalBonusCount() : defaultTotalBonusCount;
        int finalGameDurationInSeconds = config.getGameDurationInSeconds() != null ? config.getGameDurationInSeconds() : defaultGameDurationInSeconds;

        Game initializedGame = gameFactory.createInitializedGame(
                currentInfos,
                finalBoardSizeRows,
                finalBoardSizeCols,
                finalTreasureCardCount,
                finalTotalBonusCount
        );
        initializedGame.start();
        gameRepository.save(initializedGame);

        Tile spareTile = initializedGame.getBoard().getSpareTile();

        timerService.startGameTimer(finalGameDurationInSeconds);
        timerService.startTurnTimer(initializedGame.getCurrentPlayer().getId());
        gameRepository.save(initializedGame);
        notificationService.notifyGameStarted(initializedGame);
        notificationService.notifyPlayerTurn(initializedGame.getCurrentPlayer(), spareTile, timerService.getTotalTurnTimeSeconds());
    }

    /**
     * Toggles AI control for a player and triggers AI turn if needed.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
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
     * Handles tile push action for a player.
     * Validates turn and updates board and player states.
     * @param playerId ID of the player
     * @param cmd Push tile command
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
     * Handles pawn movement for a player.
     * Validates path and triggers tile interaction logic.
     * @param playerId ID of the player
     * @param cmd Move pawn command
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
     * Handles use of Beam bonus for a player.
     * Validates bonus availability and moves player to target tile.
     * @param playerId ID of the player
     * @param cmd Use beam command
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
     * Handles use of Swap bonus for a player.
     * Swaps positions with another player.
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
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
     * Handles use of Push Fixed bonus for a player.
     * Allows pushing a fixed row or column.
     * @param playerId ID of the player
     * @param cmd Use push fixed command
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
     * Handles use of Push Twice bonus for a player.
     * Allows player to push twice in a turn.
     * @param playerId ID of the player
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
     * Handles player disconnection during the game.
     * Forces AI control and triggers AI actions if needed.
     * Cancels the game if AI has replaced all players.
     * @param playerId ID of the disconnected player
     */
    public void handlePlayerDisconnect(String playerId) {
        Game game = gameRepository.getGame();
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS)
            return;

        Player p = game.getPlayer(playerId);
        if (p.isAiControlled())
            return;

        p.setAiControlled(true);

        notificationService.notifyPlayerDisconnected(playerId);

        long humanCount = game.getPlayers().stream().filter(pl -> !pl.isAiControlled()).count();
        if (humanCount == 0) {
            game.setStatus(GameStatus.FINISHED);
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            gameRepository.save(game);
            return;
        }

        if (game.isCurrentPlayer(playerId)) {
            timerService.stopTurnTimer();
            if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
                aiService.performFullTurn(game, this);
            } else {
                aiService.performMovePawn(game, this);
            }
        }
    }

    /**
     * Event listener for turn timeout events.
     * @param event TurnTimedOutEvent containing player ID
     */
    @EventListener
    public void onTurnTimeout(TurnTimedOutEvent event) {
        handlePlayerTurnTimeout(event.getPlayerId());
    }

    /**
     * Event listener for game timer expiration events.
     * @param event GameTimerExpiredEvent
     */
    @EventListener
    public void onGameTimerExpired(GameTimerExpiredEvent event) {
        handleGameTimeEnd();
    }

    /**
     * Handles turn timeout for a player.
     * Forces AI control and triggers AI actions if needed.
     * Cancels the game if AI has replaced all players.
     * @param playerId ID of the player whose turn timed out
     */
    public void handlePlayerTurnTimeout(String playerId) {
        Game game = gameRepository.getGame();
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS)
            return;

        if (!game.getCurrentPlayer().getId().equals(playerId))
            return;

        Player p = game.getCurrentPlayer();
        p.setAiControlled(true);

        connectionService.closeConnection(playerId, "Disconnected due to turn timeout.");

        notificationService.notifyPlayerDisconnected(playerId);

        long humanCount = game.getPlayers().stream().filter(pl -> !pl.isAiControlled()).count();
        if (humanCount == 0) {
            game.setStatus(GameStatus.FINISHED);
            timerService.stopTurnTimer();
            timerService.stopGameTimer();
            gameRepository.save(game);
            return;
        }

        if (game.getTurnState() == TurnState.WAITING_FOR_PUSH) {
            aiService.performFullTurn(game, this);
        } else if (game.getTurnState() == TurnState.WAITING_FOR_MOVE) {
            aiService.performMovePawn(game, this);
        }
    }

    /**
     * Handles game time end event.
     * Determines the winner based on treasures found and finishes the game.
     */
    public void handleGameTimeEnd(){
        Game game = gameRepository.getGame();
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS)
            return;

        Player winner = game.getPlayers().stream()
                .max(Comparator.comparingInt(p -> p.getTreasuresFound().size()))
                .orElse(null);

        finishGame(game, winner);
    }

    /**
     * Handles tile interaction logic for a player landing on a tile.
     * Manages treasure collection and bonus pickup.
     * @param game Current game instance
     * @param player Player landing on the tile
     * @param target Target coordinates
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
     * Advances the game to the next player's turn and resets timers.
     * Triggers AI turn if the next player is AI-controlled.
     * @param game Current game instance
     */
    private void advanceTurn(Game game) {
        game.nextTurn();
        timerService.startTurnTimer(game.getCurrentPlayer().getId());
        gameRepository.save(game);

        Tile spareTile = game.getBoard().getSpareTile();

        notificationService.notifyPlayerTurn(game.getCurrentPlayer(), spareTile, timerService.getTotalTurnTimeSeconds());
        if (game.getCurrentPlayer().isAiControlled()) {
            aiService.performFullTurn(game, this);
        }
    }

    /**
     * Finishes the game and notifies clients of the winner.
     * Stops all timers and sets game status.
     * @param game Current game instance
     * @param winner Winning player
     */
    private void finishGame(Game game, Player winner) {
        game.setStatus(GameStatus.FINISHED);
        game.setWinner(winner);
        timerService.stopGameTimer();
        timerService.stopTurnTimer();
        gameRepository.save(game);
        //TODO create ranking
        //TODO reset game after some time?
        notificationService.notifyGameOver(winner, List.of());
    }

    /**
     * Ensures a valid running game is available.
     * Throws exceptions if game is not initialized, not started, or finished.
     * @return Current game instance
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
     * Validates that the correct player and phase are active for the action.
     * Throws exceptions if not the player's turn or wrong phase.
     * @param game Current game instance
     * @param playerId ID of the player
     * @param requiredPhase Required turn phase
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
