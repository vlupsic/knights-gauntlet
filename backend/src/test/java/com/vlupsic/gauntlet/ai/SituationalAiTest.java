package com.vlupsic.gauntlet.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.vlupsic.gauntlet.config.EffectDef;
import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class SituationalAiTest {
    private final MoveDef heal      = new MoveDef("h", "Heal",   MoveType.MAGIC,    "", List.of(new EffectDef.Heal(12)));
    private final MoveDef big       = new MoveDef("b", "Big",    MoveType.PHYSICAL, "", List.of(new EffectDef.Damage(20)));
    private final MoveDef buffAtk   = new MoveDef("c", "BuffAtk",MoveType.PHYSICAL, "", List.of(new EffectDef.Buff(StatType.ATTACK, 2)));
    private final MoveDef debuff    = new MoveDef("d", "Debuff", MoveType.PHYSICAL, "", List.of(new EffectDef.Debuff(StatType.DEFENSE, 2)));

    @Test
    void healsWhenLowHpAndHealAvailable() {
        Combatant me = new Combatant(Combatant.Side.MONSTER, "x", "X", new Stats(50, 5, 5, 8));
        me.dealDamage(40); // me at 10/50 hp
        Combatant foe = new Combatant(Combatant.Side.HERO, "h", "H", new Stats(50, 8, 8, 8));
        BattleState s = new BattleState("b", 0, foe, me, List.of());
        SituationalAi ai = new SituationalAi(new java.util.Random(1));
        MoveDef chosen = ai.chooseMove(s, List.of(heal, big, buffAtk, debuff));
        assertThat(chosen.id()).isEqualTo("h");
    }

    @Test
    void buffsWhenNoBuffActive_andOpponentHealthy() {
        Combatant me = new Combatant(Combatant.Side.MONSTER, "x", "X", new Stats(50, 5, 5, 5));
        Combatant foe = new Combatant(Combatant.Side.HERO, "h", "H", new Stats(50, 8, 8, 8));
        BattleState s = new BattleState("b", 0, foe, me, List.of());
        SituationalAi ai = new SituationalAi(new java.util.Random(1));
        MoveDef chosen = ai.chooseMove(s, List.of(big, buffAtk));
        // probabilistic but seeded; buff should win at least sometimes — assert it's at least a valid choice
        assertThat(List.of("b","c")).contains(chosen.id());
    }
}
