package com.vlupsic.gauntlet.combat;

import com.vlupsic.gauntlet.domain.Combatant;
import com.vlupsic.gauntlet.domain.Modifier;
import com.vlupsic.gauntlet.domain.StatType;

public final class ModifierEngine {
    private ModifierEngine() {}

    public static int effective(Combatant c, StatType stat) {
        double value = c.baseStats().get(stat);
        for (Modifier m : c.modifiers()) {
            if (m.stat() == stat) value *= m.multiplier();
        }
        return Math.max(0, (int) Math.round(value));
    }

    public static void applyOrRefresh(Combatant c, StatType stat, double multiplier, int duration) {
        for (Modifier m : c.modifiers()) {
            if (m.stat() == stat && Double.compare(m.multiplier(), multiplier) == 0) {
                m.refresh(duration);
                return;
            }
        }
        c.modifiers().add(new Modifier(stat, multiplier, duration));
    }

    public static void tick(Combatant c) {
        c.modifiers().forEach(Modifier::tick);
        c.modifiers().removeIf(Modifier::expired);
    }
}
