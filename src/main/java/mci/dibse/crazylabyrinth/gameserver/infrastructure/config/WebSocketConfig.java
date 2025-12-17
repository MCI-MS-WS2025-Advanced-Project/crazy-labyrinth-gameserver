package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import mci.dibse.crazylabyrinth.gameserver.presentation.GameWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Configuration class for enabling and registering WebSocket handlers.
 * <p>
 * Configures the game server to accept WebSocket connections at a configurable endpoint
 * and allows specifying which origins are permitted to connect.
 * </p>
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    /**
     * The handler for processing game WebSocket connections and messages.
     */
    private final GameWebSocketHandler gameWebSocketHandler;

    /**
     * The WebSocket endpoint path, configurable via application properties (default: /game).
     */
    private final String websocketEndpoint;

    /**
     * The allowed origins for WebSocket connections, configurable via properties (default: *).
     */
    private final String allowedOrigins;

    /**
     * Constructs WebSocketConfig with required dependencies and configuration values.
     * @param gameWebSocketHandler the handler for game WebSocket events
     * @param websocketEndpoint the WebSocket endpoint path from configuration
     * @param allowedOrigins the allowed origins for WebSocket connections from configuration
     */
    public WebSocketConfig(
            GameWebSocketHandler gameWebSocketHandler,
            @Value("${game.server.websocket.endpoint:/game}") String websocketEndpoint,
            @Value("${game.server.websocket.allowed-origins:*}") String allowedOrigins) {
        this.gameWebSocketHandler = gameWebSocketHandler;
        this.websocketEndpoint = websocketEndpoint;
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Registers the game WebSocket handler at the configured endpoint.
     * <p>
     * Allows WebSocket connections from the configured list of origins.
     * </p>
     * @param registry the WebSocketHandlerRegistry for registering handlers
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(gameWebSocketHandler, websocketEndpoint)
                .setAllowedOrigins(allowedOrigins);
    }
}