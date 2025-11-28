package mci.dibse.crazylabyrinth.gameserver.service;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.GameOverEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.GameStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.GameStateUpdateEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.NextTreasureCardEvent;
import mci.dibse.crazylabyrinth.gameserver.message.event.PlayerTurnEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.RankingEntry;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.Treasure;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import mci.dibse.crazylabyrinth.gameserver.model.ValidationResult;
import mci.dibse.crazylabyrinth.gameserver.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.model.enums.ErrorCode;
import mci.dibse.crazylabyrinth.gameserver.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.validation.UseCaseValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of GameService managing the game state and game logic.
 */
@Service
public class GameServiceImpl implements GameService {

    private static final Logger log = LoggerFactory.getLogger(GameServiceImpl.class);

    private final EventMessageService messageService;
    private final PathfindingService pathfindingService;
    private final UseCaseValidationService useCaseValidationService;
    private final GameBoardManagementService gameBoardManagementService;
    private final PlayerStateManagementService playerStateManagementService;
    private final LobbyService lobbyService;
    private final TurnManagementService turnManagementService;
    private final RankingService rankingService;
    private final GameTimerServiceImpl gameTimerService;

    public GameServiceImpl(
            EventMessageService messageService,
            PathfindingService pathfindingService,
            UseCaseValidationService useCaseValidationService,
            GameBoardManagementService gameBoardManagementService,
            PlayerStateManagementService playerStateManagementService,
            LobbyService lobbyService,
            TurnManagementService turnManagementService,
            RankingService rankingService,
            GameTimerServiceImpl gameTimerService) {
        this.messageService = messageService;
        this.pathfindingService = pathfindingService;
        this.useCaseValidationService = useCaseValidationService;
        this.gameBoardManagementService = gameBoardManagementService;
        this.playerStateManagementService = playerStateManagementService;
        this.lobbyService = lobbyService;
        this.turnManagementService = turnManagementService;
        this.rankingService = rankingService;
        this.gameTimerService = gameTimerService;
        this.gameTimerService.setOnTimeExpiredCallback(this::handleGameTimeExpired);
    }

    private GameBoard gameBoard;
    private List<PlayerState> playerStates;
    private boolean gameInProgress = false;

    @Override
    public void startGame(
            BoardSize boardSize,
            int treasureCardCount,
            int totalBonusCount,
            Integer gameDurationInSeconds) {
        log.info(
                "Starting game with board size {}x{}, {} treasures, {} bonuses",
                boardSize.getRows(),
                boardSize.getCols(),
                treasureCardCount,
                totalBonusCount);

        if (gameInProgress) {
            log.warn("Game already in progress");
            return;
        }

        if (gameDurationInSeconds != null && gameDurationInSeconds > 0) {
            gameTimerService.startTimer(gameDurationInSeconds);
            log.info("Game timer started with {} seconds", gameDurationInSeconds);
        }

        gameBoard =
                gameBoardManagementService.initializeBoard(
                        boardSize.getRows(),
                        boardSize.getCols(),
                        treasureCardCount,
                        totalBonusCount);

        List<Treasure> allTreasures = gameBoardManagementService.getAllTreasures(gameBoard);
        List<PlayerInfo> lobbyPlayers = lobbyService.getAllPlayers();

        playerStates =
                playerStateManagementService.initializePlayerStates(
                        lobbyPlayers, allTreasures, boardSize);

        gameInProgress = true;

        GameStartedEvent event = new GameStartedEvent(gameBoard, playerStates);
        messageService.broadcastEvent(event);

        if (!playerStates.isEmpty()) {
            String firstPlayerId = playerStates.getFirst().getId();
            turnManagementService.initializeTurn(firstPlayerId, gameDurationInSeconds);

            PlayerTurnEvent turnEvent =
                    new PlayerTurnEvent(
                            turnManagementService.getCurrentPlayerId(),
                            gameBoard.getSpareTile(),
                            gameDurationInSeconds);
            messageService.broadcastEvent(turnEvent);

            log.info(
                    "First turn started for player: {}",
                    turnManagementService.getCurrentPlayerId());
        }

        log.info("Game started successfully");
    }

    @Override
    public void pushTile(
            String playerId,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances) {
        log.debug(
                "Player {} pushing tile at {} in direction {}", playerId, rowOrColIndex, direction);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validatePushTile(
                        playerId,
                        currentTurnContext,
                        gameBoard.getLastPush(),
                        gameBoard,
                        rowOrColIndex,
                        direction,
                        tileEntrances);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        gameBoardManagementService.pushTile(
                gameBoard,
                rowOrColIndex,
                direction,
                tileEntrances,
                playerStates,
                playerStateManagementService);

        currentTurnContext.setHasPushed(true);
        currentTurnContext.incrementPushCount();
        currentTurnContext.setTurnState(TurnState.WAITING_FOR_MOVE);

        log.info("Player {} pushed tile at {} in direction {}", playerId, rowOrColIndex, direction);

        broadcastGameStateUpdate();
    }

    @Override
    public void movePawn(String playerId, Coordinates targetCoordinates) {
        log.debug("Player {} moving pawn to {}", playerId, targetCoordinates);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        PlayerState playerState = getPlayerStateOrSendError(playerId);
        if (playerState == null) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validateMovePawn(
                        playerId,
                        currentTurnContext,
                        playerState,
                        targetCoordinates,
                        gameBoard,
                        pathfindingService::isPathValid);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        playerStateManagementService.moveTo(playerState, targetCoordinates);
        currentTurnContext.setHasMoved(true);

        Tile targetTile = gameBoardManagementService.getTileAt(gameBoard, targetCoordinates);
        Treasure nextTreasure =
                playerStateManagementService.collectTreasure(playerState, targetTile);
        if (nextTreasure != null) {
            log.info("Player {} collected treasure at {}", playerId, targetCoordinates);
            NextTreasureCardEvent nextTreasureEvent = new NextTreasureCardEvent(nextTreasure);
            messageService.sendEventToPlayer(playerId, nextTreasureEvent);
            log.info("Sent next treasure card to player {}: {}", playerId, nextTreasure);
        } else if (playerState.getCurrentTreasure() == null
                && playerState.getRemainingTreasureCount() == 0) {
            log.info("Player {} collected their last treasure at {}", playerId, targetCoordinates);
        }

        BonusType bonusCollected =
                playerStateManagementService.collectBonus(playerState, targetTile);
        if (bonusCollected != null) {
            log.info(
                    "Player {} collected bonus {} at {}",
                    playerId,
                    bonusCollected,
                    targetCoordinates);
        }

        log.info("Player {} moved to {}", playerId, targetCoordinates);

        if (playerStateManagementService.hasWon(playerState)) {
            log.info("Player {} has won the game!", playerId);
            broadcastGameStateUpdate();
            triggerGameWin(playerId);
            return;
        }

        broadcastGameStateUpdate();

        turnManagementService.startNextTurn(playerStates, gameBoard.getSpareTile());
    }

    @Override
    public void useBeam(String playerId, Coordinates targetCoordinates) {
        log.debug("Player {} using beam to {}", playerId, targetCoordinates);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        PlayerState playerState = getPlayerStateOrSendError(playerId);
        if (playerState == null) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validateUseBeam(
                        playerId, currentTurnContext, playerState, targetCoordinates, gameBoard);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        playerStateManagementService.moveTo(playerState, targetCoordinates);
        executeBonusCommon(playerState, BonusType.BEAM);

        log.info("Player {} used BEAM bonus to teleport to {}", playerId, targetCoordinates);

        broadcastGameStateUpdate();
    }

    @Override
    public void useSwap(String playerId, String targetPlayerId) {
        log.debug("Player {} swapping with player {}", playerId, targetPlayerId);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        PlayerState playerState = getPlayerStateOrSendError(playerId);
        if (playerState == null) {
            return;
        }

        PlayerState targetPlayer = getPlayerStateOrSendError(targetPlayerId);
        if (targetPlayer == null) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validateUseSwap(
                        playerId, currentTurnContext, playerState, targetPlayer);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        playerStateManagementService.swapPositionWith(playerState, targetPlayer);

        executeBonusCommon(playerState, BonusType.SWAP);

        log.info("Player {} swapped positions with player {}", playerId, targetPlayerId);

        broadcastGameStateUpdate();
    }

    @Override
    public void usePushFixed(
            String playerId,
            int rowOrColIndex,
            Direction direction,
            List<Direction> tileEntrances) {
        log.debug("Player {} using push fixed bonus", playerId);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        PlayerState playerState = getPlayerStateOrSendError(playerId);
        if (playerState == null) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validateUsePushFixed(
                        playerId,
                        currentTurnContext,
                        playerState,
                        gameBoard,
                        rowOrColIndex,
                        direction,
                        tileEntrances);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        gameBoardManagementService.pushTile(
                gameBoard,
                rowOrColIndex,
                direction,
                tileEntrances,
                playerStates,
                playerStateManagementService);
        executeBonusCommon(playerState, BonusType.PUSH_FIXED);

        log.info(
                "Player {} used PUSH_FIXED bonus at {} in direction {}",
                playerId,
                rowOrColIndex,
                direction);

        broadcastGameStateUpdate();
    }

    @Override
    public void usePushTwice(String playerId) {
        log.debug("Player {} using push twice bonus", playerId);

        if (sendErrorOnGameNotInProgress(playerId)) {
            return;
        }

        PlayerState playerState = getPlayerStateOrSendError(playerId);
        if (playerState == null) {
            return;
        }

        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        ValidationResult validation =
                useCaseValidationService.validateUsePushTwice(
                        playerId, currentTurnContext, playerState);

        if (sendErrorOnValidationFail(playerId, validation)) {
            return;
        }

        currentTurnContext.setCanPushTwice(true);
        currentTurnContext.setHasUsedBonus(true);
        playerStateManagementService.useBonus(playerState, BonusType.PUSH_TWICE);

        log.info("Player {} activated PUSH_TWICE bonus", playerId);
        // TODO check if this implementation is correct (params and logic)

        broadcastGameStateUpdate();
    }

    @Override
    public void endGame() {
        log.info("Ending game");

        if (!gameInProgress) {
            log.warn("No game in progress to end");
            return;
        }

        if (playerStates != null && !playerStates.isEmpty()) {
            List<RankingEntry> rankings = rankingService.calculateRankings(playerStates, null);

            GameOverEvent gameOverEvent = new GameOverEvent(null, rankings);
            messageService.broadcastEvent(gameOverEvent);

            log.info("Game over event broadcasted (no winner)");
        }

        resetGame();

        log.info("Game ended successfully");
    }

    @Override
    public boolean isGameInProgress() {
        return gameInProgress;
    }

    @Override
    public GameBoard getGameBoard() {
        return gameBoard;
    }

    @Override
    public List<PlayerState> getPlayerStates() {
        return playerStates;
    }

    @Override
    public String getCurrentPlayerId() {
        return turnManagementService.getCurrentPlayerId();
    }

    private void sendError(String playerId, ErrorCode errorCode, String message) {
        messageService.sendEventToPlayer(playerId, new ActionErrorEvent(errorCode, message));
    }

    private PlayerState findPlayerState(String playerId) {
        if (playerStates == null) {
            return null;
        }
        return playerStates.stream()
                .filter(ps -> playerId.equals(ps.getId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get player state by ID and send error if not found.
     * @param playerId The player ID
     * @return The player state, or null if not found (error will be sent)
     */
    private PlayerState getPlayerStateOrSendError(String playerId) {
        PlayerState playerState = findPlayerState(playerId);
        if (playerState == null) {
            sendError(playerId, ErrorCode.GENERAL, "Player not found: " + playerId);
            log.error("Player state not found for player: {}", playerId);
        }
        return playerState;
    }

    /**
     * Broadcast game state update to all players.
     */
    private void broadcastGameStateUpdate() {
        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        GameStateUpdateEvent event =
                new GameStateUpdateEvent(
                        gameBoard,
                        playerStates,
                        currentTurnContext != null ? currentTurnContext.getPlayerId() : null,
                        currentTurnContext != null
                                ? currentTurnContext.getTurnState()
                                : TurnState.WAITING_FOR_PUSH);
        messageService.broadcastEvent(event);
    }

    /**
     * Validates game is in progress. Returns true if valid, false if error was sent.
     */
    private boolean sendErrorOnGameNotInProgress(String playerId) {
        if (!gameInProgress) {
            sendError(playerId, ErrorCode.GENERAL, "Game not in progress");
            return true;
        }
        return false;
    }

    /**
     * Validates and sends error if validation fails. Returns true if valid, false otherwise.
     */
    private boolean sendErrorOnValidationFail(String playerId, ValidationResult result) {
        if (!result.isValid()) {
            sendError(playerId, result.getErrorCode(), result.getErrorMessage());
            return true;
        }
        return false;
    }

    /**
     * Common post-bonus execution: update turn state and remove bonus.
     */
    private void executeBonusCommon(PlayerState playerState, BonusType bonusType) {
        TurnContext currentTurnContext = turnManagementService.getCurrentTurnContext();
        currentTurnContext.setHasUsedBonus(true);
        currentTurnContext.setHasPushed(true); // Bonuses replace the push action
        currentTurnContext.setTurnState(TurnState.WAITING_FOR_MOVE);
        playerStateManagementService.useBonus(playerState, bonusType);
    }

    /**
     * Trigger game win when a player has collected all treasures and returned home.
     *
     * @param winnerId the ID of the winning player
     */
    private void triggerGameWin(String winnerId) {
        log.info("Triggering game win for player: {}", winnerId);

        List<RankingEntry> rankings = rankingService.calculateRankings(playerStates, winnerId);

        GameOverEvent gameOverEvent = new GameOverEvent(winnerId, rankings);
        messageService.broadcastEvent(gameOverEvent);

        log.info("Game over event broadcasted. Winner: {}", winnerId);

        resetGame();
    }

    private void resetGame() {
        gameInProgress = false;
        gameBoard = null;
        playerStates = null;
        turnManagementService.reset();
        gameTimerService.stopTimer();
    }

    /**
     * Handle game time expiration.
     * Called by the timer service when the game duration expires.
     */
    private void handleGameTimeExpired() {
        log.info("Game time expired - ending game");

        if (!gameInProgress) {
            log.warn("Timer expired but game is not in progress");
            return;
        }

        if (playerStates != null && !playerStates.isEmpty()) {
            List<RankingEntry> rankings = rankingService.calculateRankings(playerStates, null);

            GameOverEvent gameOverEvent = new GameOverEvent(null, rankings);
            messageService.broadcastEvent(gameOverEvent);

            log.info("Game over event broadcasted due to time expiration (no winner)");
        }

        resetGame();

        log.info("Game ended due to time expiration");
    }
}
