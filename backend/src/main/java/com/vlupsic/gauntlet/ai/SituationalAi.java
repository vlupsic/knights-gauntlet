package com.vlupsic.gauntlet.ai;

import com.vlupsic.gauntlet.config.EffectDef;
import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleState;
import com.vlupsic.gauntlet.domain.Combatant;
import com.vlupsic.gauntlet.domain.Modifier;
import com.vlupsic.gauntlet.domain.StatType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SituationalAi implements MonsterAi {
    private final Random rng;

    public SituationalAi(Random rng) { this.rng = rng; }

    @Override
    public MoveDef chooseMove(BattleState state, List<MoveDef> available) {
        Combatant me = state.monster();
        Combatant foe = state.hero();

        // 1) heal when low and a heal is available
        double hpRatio = me.maxHp() == 0 ? 0 : (double) me.currentHp() / me.maxHp();
        if (hpRatio <= 0.35) {
            MoveDef heal = firstWith(available, e -> e instanceof EffectDef.Heal || e instanceof EffectDef.Drain);
            if (heal != null) return heal;
        }

        // 2) prefer self-buff if no current buff and a buff move exists
        boolean haveBuff = me.modifiers().stream().anyMatch(Modifier::isBuff);
        if (!haveBuff) {
            MoveDef buff = firstWith(available, e -> e instanceof EffectDef.Buff);
            if (buff != null && rng.nextDouble() < 0.5) return buff;
        }

        // 3) if foe has no debuff and a debuff move exists, ~30% pick it
        boolean foeDebuffed = foe.modifiers().stream().anyMatch(Modifier::isDebuff);
        if (!foeDebuffed) {
            MoveDef debuff = firstWith(available, e -> e instanceof EffectDef.Debuff);
            if (debuff != null && rng.nextDouble() < 0.3) return debuff;
        }

        // 4) prefer the highest-base damage move available, with some randomness
        List<MoveDef> damaging = new ArrayList<>();
        for (MoveDef m : available) {
            if (m.effects().stream().anyMatch(e -> e instanceof EffectDef.Damage || e instanceof EffectDef.Drain)) {
                damaging.add(m);
            }
        }
        if (!damaging.isEmpty()) {
            damaging.sort((a, b) -> Integer.compare(maxBase(b), maxBase(a)));
            int top = Math.min(2, damaging.size());
            return damaging.get(rng.nextInt(top));
        }

        // 5) fallback random
        return available.get(rng.nextInt(available.size()));
    }

    private static MoveDef firstWith(List<MoveDef> moves, java.util.function.Predicate<EffectDef> pred) {
        for (MoveDef m : moves) {
            for (EffectDef e : m.effects()) {
                if (pred.test(e)) return m;
            }
        }
        return null;
    }

    private static int maxBase(MoveDef m) {
        int best = 0;
        for (EffectDef e : m.effects()) {
            if (e instanceof EffectDef.Damage d) best = Math.max(best, d.base());
            if (e instanceof EffectDef.Drain d)  best = Math.max(best, d.base());
        }
        return best;
    }
}
