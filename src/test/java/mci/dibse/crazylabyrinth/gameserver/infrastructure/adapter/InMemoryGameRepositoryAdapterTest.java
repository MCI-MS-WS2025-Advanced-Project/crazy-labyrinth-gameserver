package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.*;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InMemoryGameRepositoryAdapter Tests")
class InMemoryGameRepositoryAdapterTest {

    private InMemoryGameRepositoryAdapter repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryGameRepositoryAdapter();
    }

    @Test
    @DisplayName("UT-REPO-01: Save and retrieve game")
    void testSaveAndRetrieveGame() {
        Game game = TestDataBuilder.createLobbyGame(0);
        repository.save(game);
        assertEquals(game, repository.getGame());
    }

    @Test
    @DisplayName("UT-REPO-02: Clear removes game")
    void testClearRemovesGame() {
        Game game = TestDataBuilder.createLobbyGame(0);
        repository.save(game);
        repository.clear();
        assertNull(repository.getGame());
    }
}
