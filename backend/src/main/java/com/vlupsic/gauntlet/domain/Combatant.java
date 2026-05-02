package com.vlupsic.gauntlet.domain;

import java.util.ArrayList;
import java.util.List;

public class Combatant {
    public enum Side { HERO, MONSTER }

    private final Side side;
    private final String id;
    private final String name;
    private final Stats baseStats;
    private int currentHp;
    private final List<Modifier> modifiers = new ArrayList<>();

    public Combatant(Side side, String id, String name, Stats baseStats) {
        this.side = side;
        this.id = id;
        this.name = name;
        this.baseStats = baseStats;
        this.currentHp = baseStats.health();
    }

    public Side side() { return side; }
    public String id() { return id; }
    public String name() { return name; }
    public Stats baseStats() { return baseStats; }
    public int currentHp() { return currentHp; }
    public int maxHp() { return baseStats.health(); }
    public List<Modifier> modifiers() { return modifiers; }
    public boolean isAlive() { return currentHp > 0; }

    public int dealDamage(int amount) {
        int actual = Math.min(currentHp, Math.max(0, amount));
        currentHp -= actual;
        return actual;
    }

    public int heal(int amount) {
        int actual = Math.min(maxHp() - currentHp, Math.max(0, amount));
        currentHp += actual;
        return actual;
    }
}
