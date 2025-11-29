package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.Getter;
import lombok.Setter;
import mci.dibse.crazylabyrinth.gameserver.idea.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.TurnState;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.Coordinates;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Game {

    @Getter
    private final String id = UUID.randomUUID().toString();

    @Getter
    private final Board board;

    @Getter
    private final List<Player> players;

    // --- GAME STATE ---
    @Getter @Setter
    private GameStatus status = GameStatus.LOBBY;

    @Getter @Setter
    private TurnState turnState = TurnState.WAITING_FOR_PUSH;

    @Getter @Setter
    private Player winner;

    private int currentPlayerIndex = 0;

    public Game(Board board, List<Player> players) {
        this.board = board;
        this.players = players;
    }

    // --- LOGIC USED BY SERVICE ---

    public void start() {
        // Randomize turn order
        Collections.shuffle(players);

        this.currentPlayerIndex = 0;
        this.status = GameStatus.IN_PROGRESS;
        this.turnState = TurnState.WAITING_FOR_PUSH;
    }

    public void nextTurn() {
        // Cycle to next player
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % players.size();

        // Reset phase for the new player
        this.turnState = TurnState.WAITING_FOR_PUSH;
    }

    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    public boolean isCurrentPlayer(String playerId) {
        return getCurrentPlayer().getId().equals(playerId);
    }

    public Player getPlayer(String playerId) {
        return players.stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new GameDomainException.GeneralGameException("Player not found: " + playerId));
    }

    public void executeSwap(String p1Id, String p2Id) {
        Player p1 = getPlayer(p1Id);
        Player p2 = getPlayer(p2Id);

        Coordinates temp = p1.getCurrentPosition();
        p1.moveTo(p2.getCurrentPosition());
        p2.moveTo(temp);
    }
}