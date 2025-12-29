package mci.dibse.crazylabyrinth.gameserver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Helper utility for testing WebSocket-related functionality.
 *
 * <p>This class provides helpers for:
 * - Creating mock WebSocket sessions
 * - Capturing and parsing sent messages
 * - Verifying WebSocket message interactions
 *
 * <p>Usage example:
 * <pre>
 *     WebSocketSession session = WebSocketTestHelper.createMockSession("session-123");
 *     handler.afterConnectionEstablished(session);
 *
 *     String sentMessage = WebSocketTestHelper.captureMessage(session);
 *     assertTrue(sentMessage.contains("CONNECT_ACK"));
 * </pre>
 */
public class WebSocketTestHelper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // ========== Mock Session Creation ==========

    /**
     * Creates a mock WebSocket session with the specified ID.
     *
     * @param sessionId session ID
     * @return mock WebSocketSession
     */
    public static WebSocketSession createMockSession(String sessionId) {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(sessionId);
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    /**
     * Creates a mock WebSocket session with the specified ID and open state.
     *
     * @param sessionId session ID
     * @param isOpen whether the session is open
     * @return mock WebSocketSession
     */
    public static WebSocketSession createMockSession(String sessionId, boolean isOpen) {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(sessionId);
        when(session.isOpen()).thenReturn(isOpen);
        return session;
    }

    // ========== Message Capture ==========

    /**
     * Captures the message sent to the WebSocket session.
     * Verifies that exactly one message was sent.
     *
     * @param session mock WebSocketSession
     * @return message payload as string
     * @throws IOException if message capture fails
     */
    public static String captureMessage(WebSocketSession session) throws IOException {
        ArgumentCaptor<TextMessage> messageCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session, times(1)).sendMessage(messageCaptor.capture());
        return messageCaptor.getValue().getPayload();
    }

    /**
     * Captures all messages sent to the WebSocket session.
     *
     * @param session mock WebSocketSession
     * @return array of message payloads as strings
     * @throws IOException if message capture fails
     */
    public static String[] captureAllMessages(WebSocketSession session) throws IOException {
        ArgumentCaptor<TextMessage> messageCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session, atLeastOnce()).sendMessage(messageCaptor.capture());
        return messageCaptor.getAllValues().stream()
                .map(TextMessage::getPayload)
                .toArray(String[]::new);
    }

    /**
     * Captures the last message sent to the WebSocket session.
     *
     * @param session mock WebSocketSession
     * @return last message payload as string
     * @throws IOException if message capture fails
     */
    public static String captureLastMessage(WebSocketSession session) throws IOException {
        ArgumentCaptor<TextMessage> messageCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session, atLeastOnce()).sendMessage(messageCaptor.capture());
        return messageCaptor.getValue().getPayload();
    }

    // ========== Message Verification ==========

    /**
     * Verifies that a message was sent to the session exactly once.
     *
     * @param session mock WebSocketSession
     * @throws IOException if verification fails
     */
    public static void verifyMessageSent(WebSocketSession session) throws IOException {
        verify(session, times(1)).sendMessage(any(TextMessage.class));
    }

    /**
     * Verifies that no messages were sent to the session.
     *
     * @param session mock WebSocketSession
     * @throws IOException if verification fails
     */
    public static void verifyNoMessagesSent(WebSocketSession session) throws IOException {
        verify(session, never()).sendMessage(any(TextMessage.class));
    }

    /**
     * Verifies that exactly N messages were sent to the session.
     *
     * @param session mock WebSocketSession
     * @param times number of messages expected
     * @throws IOException if verification fails
     */
    public static void verifyMessagesSentTimes(WebSocketSession session, int times) throws IOException {
        verify(session, times(times)).sendMessage(any(TextMessage.class));
    }

    /**
     * Verifies that a message containing the specified text was sent.
     *
     * @param session mock WebSocketSession
     * @param expectedContent expected content in the message
     * @throws IOException if capture fails
     */
    public static void verifyMessageContains(WebSocketSession session, String expectedContent) throws IOException {
        String message = captureMessage(session);
        if (!message.contains(expectedContent)) {
            throw new AssertionError(
                    "Expected message to contain '" + expectedContent + "' but got: " + message);
        }
    }

    /**
     * Verifies that a message with the specified event type was sent.
     *
     * @param session mock WebSocketSession
     * @param eventType expected event type (e.g., "CONNECT_ACK", "GAME_STARTED")
     * @throws IOException if capture or parsing fails
     */
    public static void verifyEventTypeSent(WebSocketSession session, String eventType) throws IOException {
        String message = captureMessage(session);
        if (!message.contains("\"eventType\":\"" + eventType + "\"")) {
            throw new AssertionError(
                    "Expected event type '" + eventType + "' but got: " + message);
        }
    }

    // ========== JSON Parsing Helpers ==========

    /**
     * Parses a captured message as JSON and returns the specified field value.
     *
     * @param message JSON message string
     * @param fieldName field name to extract
     * @return field value as string, or null if not found
     */
    public static String extractJsonField(String message, String fieldName) {
        try {
            var node = objectMapper.readTree(message);
            var field = node.get(fieldName);
            return field != null ? field.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses a captured message as a JSON object of the specified type.
     *
     * @param message JSON message string
     * @param valueType target class type
     * @param <T> target type
     * @return parsed object
     * @throws IOException if parsing fails
     */
    public static <T> T parseMessage(String message, Class<T> valueType) throws IOException {
        return objectMapper.readValue(message, valueType);
    }

    // ========== Session State Helpers ==========

    /**
     * Sets up a mock session to throw an exception when sending a message.
     * Useful for testing error handling.
     *
     * @param session mock WebSocketSession
     * @param exception exception to throw
     * @throws IOException if setup fails
     */
    public static void setupSessionToThrowOnSend(WebSocketSession session, IOException exception)
            throws IOException {
        doThrow(exception).when(session).sendMessage(any(TextMessage.class));
    }

    /**
     * Verifies that the session was closed.
     *
     * @param session mock WebSocketSession
     * @throws IOException if verification fails
     */
    public static void verifySessionClosed(WebSocketSession session) throws IOException {
        verify(session, atLeastOnce()).close(any());
    }

    /**
     * Verifies that the session was closed with a specific reason.
     *
     * @param session mock WebSocketSession
     * @param code expected close status code
     * @throws IOException if verification fails
     */
    public static void verifySessionClosedWithCode(WebSocketSession session, int code) throws IOException {
        verify(session, atLeastOnce()).close(argThat(status -> status.getCode() == code));
    }

    // ========== Reset Helpers ==========

    /**
     * Resets all interactions on the mock session.
     *
     * @param session mock WebSocketSession
     */
    public static void resetSession(WebSocketSession session) {
        reset(session);
        when(session.isOpen()).thenReturn(true);
    }
}
