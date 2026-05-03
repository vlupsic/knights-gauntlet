package com.vlupsic.gauntlet.combat;

import static org.assertj.core.api.Assertions.assertThat;
import com.vlupsic.gauntlet.domain.Combatant;
import com.vlupsic.gauntlet.domain.Modifier;
import com.vlupsic.gauntlet.domain.Stats;
import com.vlupsic.gauntlet.domain.StatType;
import org.junit.jupiter.api.Test;

class ModifierEngineTest {
    private Combatant fresh() {
        return new Combatant(Combatant.Side.HERO, "knight", "Knight", new Stats(50, 10, 8, 8));
    }

    @Test
    void effectiveStatAppliesBuffMultiplier() {
        Combatant c = fresh();
        c.modifiers().add(new Modifier(StatType.ATTACK, 1.5, 2));
        assertThat(ModifierEngine.effective(c, StatType.ATTACK)).isEqualTo(15);
    }

    @Test
    void effectiveStatAppliesDebuffMultiplier_withFloorAtZero() {
        Combatant c = new Combatant(Combatant.Side.MONSTER, "g", "Goblin", new Stats(20, 2, 2, 2));
        c.modifiers().add(new Modifier(StatType.ATTACK, 0.0, 2));
        assertThat(ModifierEngine.effective(c, StatType.ATTACK)).isEqualTo(0); // floor is 0 for stats other than HP
    }

    @Test
    void recastingSameStatBuffRefreshesDuration_doesNotStack() {
        Combatant c = fresh();
        ModifierEngine.applyOrRefresh(c, StatType.ATTACK, 1.5, 2);
        ModifierEngine.applyOrRefresh(c, StatType.ATTACK, 1.5, 2);
        assertThat(c.modifiers()).hasSize(1);
        assertThat(c.modifiers().get(0).remainingTurns()).isEqualTo(2);
    }

    @Test
    void buffAndDebuffOnSameStatCoexist() {
        Combatant c = fresh();
        ModifierEngine.applyOrRefresh(c, StatType.ATTACK, 1.5, 2);
        ModifierEngine.applyOrRefresh(c, StatType.ATTACK, 0.6, 2);
        assertThat(c.modifiers()).hasSize(2);
        // 10 * 1.5 * 0.6 = 9
        assertThat(ModifierEngine.effective(c, StatType.ATTACK)).isEqualTo(9);
    }

    @Test
    void tickDecrementsAndRemovesExpired() {
        Combatant c = fresh();
        ModifierEngine.applyOrRefresh(c, StatType.DEFENSE, 1.5, 1);
        ModifierEngine.tick(c);
        assertThat(c.modifiers()).isEmpty();
    }
}
