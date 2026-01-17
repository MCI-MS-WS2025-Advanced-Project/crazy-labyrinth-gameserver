package mci.dibse.crazylabyrinth.gameserver.application.ai;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.BonusType;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.stereotype.Component;
import java.util.List;


// TODO: ADD JAVADOCS
@Component
public class BonusUsageDecider {

    private final PathFindingService pathFindingService;

    public BonusUsageDecider( ) {
        this.pathFindingService = new PathFindingService();
    }

    public AiDecision tryUseBeamForDirectTreasure(Game game, Player player, Coordinates treasurePos) {
        if (treasurePos == null) return null;

        if (!player.getAvailableBonuses().contains(BonusType.BEAM)) {
            return null;
        }

        return new AiDecision(
                AiDecision.BonusDecision.beam(treasurePos),
                new AiDecision.MoveDecision(treasurePos)
        );
    }

    public AiDecision tryUseBeamForHomeWin(Player player) {
        if (!player.getAvailableBonuses().contains(BonusType.BEAM)) {
            return null;
        }

        Coordinates home = player.getHomePosition();
        return new AiDecision(
                AiDecision.BonusDecision.beam(home),
                new AiDecision.MoveDecision(home)
        );
    }

    public AiDecision tryUseSwapIfItEnablesGoal(Game game, Player currentPlayer, Coordinates goalPos) {
        if (goalPos == null) return null;
        if (!currentPlayer.getAvailableBonuses().contains(BonusType.SWAP)) return null;

        Board board = game.getBoard();
        List<Player> players = game.getPlayers();

        Player playerOnGoal = null;
        for (Player p : players) {
            if (goalPos.equals(p.getCurrentPosition())) {
                playerOnGoal = p;
                break;
            }
        }

        String bestTargetPlayerId = null;
        int bestPathLen = Integer.MAX_VALUE;

        for (Player other : players) {
            if (other.getId().equals(currentPlayer.getId())) continue;

            Coordinates otherPos = other.getCurrentPosition();

            // Case 1: Opponent is on target
            if (goalPos.equals(otherPos)) {
                bestTargetPlayerId = other.getId();
                bestPathLen = 0;
                break;
            }

            // Case 2: Different opponent is on target
            if (playerOnGoal != null && !playerOnGoal.getId().equals(other.getId())) {
                continue;
            }

            // Case 3: Direct path from opponent position to target
            List<Coordinates> path = pathFindingService.findPath(board, otherPos, goalPos);
            if (path == null || path.isEmpty()) continue;
            if (!path.get(0).equals(otherPos)) continue;
            if (!path.get(path.size() - 1).equals(goalPos)) continue;

            int len = path.size() - 1;

            if (len < bestPathLen ||
                    (len == bestPathLen && bestTargetPlayerId != null &&
                            other.getId().compareTo(bestTargetPlayerId) < 0)) {

                bestPathLen = len;
                bestTargetPlayerId = other.getId();
            }
        }

        if (bestTargetPlayerId == null) return null;

        return new AiDecision(
                AiDecision.BonusDecision.swap(bestTargetPlayerId),
                new AiDecision.MoveDecision(goalPos)
        );
    }

}


