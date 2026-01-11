package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GameConfigurationService Tests")
class GameConfigurationServiceTest {

    private GameConfigurationService service;

    @BeforeEach
    void setUp() {
        service = new GameConfigurationService();
    }

    @Test
    @DisplayName("UT-GCONFIG-01: Service initializes")
    void testServiceInitializes() {
        assertNotNull(service);
    }
}
