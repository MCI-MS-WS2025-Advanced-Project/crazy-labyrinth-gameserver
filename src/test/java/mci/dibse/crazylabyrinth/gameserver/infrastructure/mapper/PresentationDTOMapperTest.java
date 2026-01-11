package mci.dibse.crazylabyrinth.gameserver.infrastructure.mapper;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PresentationDTOMapper Tests")
class PresentationDTOMapperTest {

    private PresentationDTOMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PresentationDTOMapper();
    }

    @Test
    @DisplayName("UT-PDTOMAPPER-01: Mapper initializes")
    void testMapperInitializes() {
        assertNotNull(mapper);
    }
}
