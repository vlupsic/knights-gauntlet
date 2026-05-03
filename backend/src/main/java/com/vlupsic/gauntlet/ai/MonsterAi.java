package com.vlupsic.gauntlet.ai;

import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleState;
import java.util.List;

public interface MonsterAi {
    MoveDef chooseMove(BattleState state, List<MoveDef> availableMoves);
}
