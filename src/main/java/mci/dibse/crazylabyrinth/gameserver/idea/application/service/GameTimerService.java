package mci.dibse.crazylabyrinth.gameserver.idea.application.service;

public interface GameTimerService {
    void startGameTimer(long durationSeconds);
    void stopGameTimer();

    void startTurnTimer(String playerId);
    void stopTurnTimer();
    Integer getTotalTurnTimeSeconds();
}