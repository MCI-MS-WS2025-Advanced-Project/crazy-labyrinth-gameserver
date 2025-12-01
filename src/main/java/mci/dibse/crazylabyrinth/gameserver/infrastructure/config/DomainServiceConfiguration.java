package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for registering domain services as Spring beans.
 * <p>
 * This configuration allows domain services to remain framework-agnostic
 * by removing Spring annotations from the domain layer while still making
 * them available for dependency injection in the infrastructure layer.
 * </p>
 * <p>
 * Addresses Issue #26: Domain Service Not Clearly Separated from Application Service
 * </p>
 */
@Configuration
public class DomainServiceConfiguration {

    /**
     * Registers PathFindingService as a Spring bean.
     * <p>
     * The domain service itself has no Spring dependencies, maintaining
     * the domain layer's framework independence as required by Clean Architecture.
     * </p>
     * @return PathFindingService instance
     */
    @Bean
    public PathFindingService pathFindingService() {
        return new PathFindingService();
    }
}

