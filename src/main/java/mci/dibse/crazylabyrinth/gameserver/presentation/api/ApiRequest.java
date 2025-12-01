package mci.dibse.crazylabyrinth.gameserver.presentation.api;

/**
 * Wrapper for API requests to provide a clear boundary and enable cross-cutting concerns.
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 * @param <T> the type of the command payload
 */
public class ApiRequest<T> {

    private final String playerId;
    private final T payload;
    private final String requestId;
    private final long timestamp;

    /**
     * Creates an API request.
     * @param playerId the ID of the player making the request
     * @param payload the command payload
     */
    public ApiRequest(String playerId, T payload) {
        this.playerId = playerId;
        this.payload = payload;
        this.requestId = java.util.UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Creates an API request with a specific request ID.
     * @param playerId the ID of the player making the request
     * @param payload the command payload
     * @param requestId the request ID
     */
    public ApiRequest(String playerId, T payload, String requestId) {
        this.playerId = playerId;
        this.payload = payload;
        this.requestId = requestId;
        this.timestamp = System.currentTimeMillis();
    }

    public String getPlayerId() {
        return playerId;
    }

    public T getPayload() {
        return payload;
    }

    public String getRequestId() {
        return requestId;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

