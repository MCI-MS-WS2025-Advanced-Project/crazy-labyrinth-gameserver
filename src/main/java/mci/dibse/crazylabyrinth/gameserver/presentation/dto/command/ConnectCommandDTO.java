package mci.dibse.crazylabyrinth.gameserver.presentation.dto.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.CommandTypeDTO;
import mci.dibse.crazylabyrinth.gameserver.presentation.validation.SafeString;

/**
 * WebSocket DTO for player connection commands.
 * This DTO includes the player's username and an optional identifier token for reconnection.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ConnectCommandDTO(
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 1, max = 50, message = "Username must be between 1 and 50 characters")
    @SafeString(allowHyphenUnderscore = true, message = "Username contains unsafe characters")
    String username,

    @SafeString(allowPunctuation = true, message = "Identifier token contains unsafe characters")
    String identifierToken  // Optional: for reconnection to running games
) implements CommandDTO {

    @JsonCreator
    public ConnectCommandDTO(
            @JsonProperty("username") String username,
            @JsonProperty("identifierToken") String identifierToken) {
        this.username = username;
        this.identifierToken = identifierToken;
    }

    @Override
    public CommandTypeDTO getType() {
        return CommandTypeDTO.CONNECT;
    }
}


