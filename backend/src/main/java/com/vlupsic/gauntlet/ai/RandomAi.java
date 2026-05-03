package com.vlupsic.gauntlet.ai;

import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleState;
import java.util.List;
import java.util.Random;

public class RandomAi implements MonsterAi {
    private final Random rng;
    public RandomAi(Random rng) { this.rng = rng; }
    public RandomAi() { this(new Random()); }

    @Override
    public MoveDef chooseMove(BattleState state, List<MoveDef> available) {
        return available.get(rng.nextInt(available.size()));
    }
}
