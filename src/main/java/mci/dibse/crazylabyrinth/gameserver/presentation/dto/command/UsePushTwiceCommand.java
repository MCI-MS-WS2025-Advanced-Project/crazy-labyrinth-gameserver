package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Bonus command to push a second time this turn.
 * According to API spec, this command takes no parameters.
 * Matches API spec UsePushTwiceCommandPayload.
 * Note: 'type' field is ignored as it's already extracted by the handler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsePushTwiceCommand() {}

