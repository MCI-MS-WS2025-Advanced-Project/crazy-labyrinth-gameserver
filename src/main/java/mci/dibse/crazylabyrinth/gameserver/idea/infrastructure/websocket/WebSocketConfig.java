package mci.dibse.crazylabyrinth.gameserver.idea.infrastructure.websocket;

import mci.dibse.crazylabyrinth.gameserver.idea.presentation.GameWebSocketHandler;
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

    /**
     * Constructs the WebSocketConfig with the required handler.
     * @param gameWebSocketHandler the handler for game WebSocket events
     */
    public WebSocketConfig(GameWebSocketHandler gameWebSocketHandler) {
        this.gameWebSocketHandler = gameWebSocketHandler;
    }

    /**
     * Registers the game WebSocket handler at the /game endpoint.
     * @param registry the WebSocketHandlerRegistry to register handlers
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(gameWebSocketHandler, "/game")
                .setAllowedOrigins("*");
    }
}