package mci.dibse.crazylabyrinth.gameserver.idea.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import mci.dibse.crazylabyrinth.gameserver.idea.shared.model.enums.BonusType;

@Data
@AllArgsConstructor
public class Bonus {
    private int id;
    private BonusType type;
}
