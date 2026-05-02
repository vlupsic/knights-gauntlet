package com.vlupsic.gauntlet.domain;

public class Modifier {
    private final StatType stat;
    private final double multiplier;
    private int remainingTurns;

    public Modifier(StatType stat, double multiplier, int remainingTurns) {
        this.stat = stat;
        this.multiplier = multiplier;
        this.remainingTurns = remainingTurns;
    }

    public StatType stat() { return stat; }
    public double multiplier() { return multiplier; }
    public int remainingTurns() { return remainingTurns; }
    public boolean isBuff() { return multiplier > 1.0; }
    public boolean isDebuff() { return multiplier < 1.0; }
    public void refresh(int duration) { this.remainingTurns = duration; }
    public void tick() { if (remainingTurns > 0) remainingTurns--; }
    public boolean expired() { return remainingTurns <= 0; }
}
