package mci.dibse.crazylabyrinth.gameserver.infrastructure.websocket;

import mci.dibse.crazylabyrinth.gameserver.presentation.GameWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket configuration for the Crazy Labyrinth game server.
 * <p>
 * Registers the GameWebSocketHandler at the /game endpoint and enables WebSocket support.
 * </p>
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    /** Handler for game WebSocket connections. */
    private final GameWebSocketHandler gameWebSocketHandler;
    private final String websocketEndpoint;
    private final String allowedOrigins;

    /**
     * Constructs the WebSocketConfig with the required handler.
     * @param gameWebSocketHandler the handler for game WebSocket events
     * @param websocketEndpoint the WebSocket endpoint (default: /game)
     * @param allowedOrigins the allowed origins for WebSocket connections (default: *)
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
     * Registers the game WebSocket handler at the /game endpoint.
     * @param registry the WebSocketHandlerRegistry to register handlers
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(gameWebSocketHandler, websocketEndpoint)
                .setAllowedOrigins(allowedOrigins);
    }
}