package mci.dibse.crazylabyrinth.gameserver.application.usecase;

/**
 * Base interface for all use cases following the Use Case pattern.
 * A use case represents a single business operation with clear inputs and outputs.
 *
 * @param <Request> The input type for the use case
 * @param <Response> The output type for the use case
 */
public interface UseCase<Request, Response> {

    /**
     * Executes the use case with the given request.
     * @param request the input parameters for the use case
     * @return the result of executing the use case
     */
    Response execute(Request request);
}

