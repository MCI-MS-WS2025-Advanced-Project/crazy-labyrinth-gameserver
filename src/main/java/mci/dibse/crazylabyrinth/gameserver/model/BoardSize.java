package mci.dibse.crazylabyrinth.gameserver.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BoardSize {
    private int rows = 7;
    private int cols = 7;
}
