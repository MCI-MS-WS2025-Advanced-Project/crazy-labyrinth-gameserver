package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Jackson ObjectMapper customization.
 * <p>
 * Configures the ObjectMapper used for JSON serialization/deserialization
 * with settings appropriate for the game server's messaging protocol.
 * </p>
 */
@Configuration
public class JacksonConfig {

    /**
     * Creates and configures the ObjectMapper bean.
     * <p>
     * Configures the mapper to handle empty beans gracefully and automatically
     * discovers and registers relevant Jackson modules for enhanced functionality.
     * </p>
     * @return a configured ObjectMapper bean
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        mapper.findAndRegisterModules();
        return mapper;
    }
}
