package mci.dibse.crazylabyrinth.gameserver.presentation.api;

/**
 * Wrapper for API responses to provide a clear boundary and consistent response format.
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 * @param <T> the type of the response data
 */
public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String errorCode;
    private final String errorMessage;
    private final String requestId;

    /**
     * Creates a successful API response.
     * @param data the response data
     */
    private ApiResponse(T data) {
        this.success = true;
        this.data = data;
        this.errorCode = null;
        this.errorMessage = null;
        this.requestId = null;
    }

    /**
     * Creates an error API response.
     * @param errorCode the error code
     * @param errorMessage the error message
     */
    private ApiResponse(String errorCode, String errorMessage) {
        this.success = false;
        this.data = null;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.requestId = null;
    }

    /**
     * Creates an error API response with request ID.
     * @param errorCode the error code
     * @param errorMessage the error message
     * @param requestId the request ID
     */
    private ApiResponse(String errorCode, String errorMessage, String requestId) {
        this.success = false;
        this.data = null;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.requestId = requestId;
    }

    /**
     * Creates a successful response.
     * @param data the response data
     * @param <T> the type of the response data
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data);
    }

    /**
     * Creates a successful response with no data.
     * @param <T> the type of the response data
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(null);
    }

    /**
     * Creates an error response.
     * @param errorCode the error code
     * @param errorMessage the error message
     * @param <T> the type of the response data
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(String errorCode, String errorMessage) {
        return new ApiResponse<>(errorCode, errorMessage);
    }

    /**
     * Creates an error response with request ID.
     * @param errorCode the error code
     * @param errorMessage the error message
     * @param requestId the request ID
     * @param <T> the type of the response data
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(String errorCode, String errorMessage, String requestId) {
        return new ApiResponse<>(errorCode, errorMessage, requestId);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getRequestId() {
        return requestId;
    }
}

