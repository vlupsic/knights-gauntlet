package com.vlupsic.gauntlet.combat;

public final class DamageCalculator {
    private DamageCalculator() {}

    public static int physical(int base, int effectiveAttack, int effectiveDefense) {
        return Math.max(1, base + effectiveAttack - effectiveDefense);
    }

    public static int magic(int base, int effectiveMagic) {
        return Math.max(1, base + effectiveMagic);
    }

    public static int heal(int base, int effectiveMagic) {
        return Math.max(0, base + effectiveMagic);
    }
}
