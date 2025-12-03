package mci.dibse.crazylabyrinth.gameserver.presentation.dto.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mci.dibse.crazylabyrinth.gameserver.presentation.dto.enums.Direction;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PushActionInfoDTO {
    private int index;
    private Direction direction;
}
