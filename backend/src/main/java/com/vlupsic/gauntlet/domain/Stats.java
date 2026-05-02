package com.vlupsic.gauntlet.domain;

public record Stats(int health, int attack, int defense, int magic) {
    public Stats {
        if (health < 0 || attack < 0 || defense < 0 || magic < 0) {
            throw new IllegalArgumentException("stats must be non-negative");
        }
    }
    public Stats plus(Stats other) {
        return new Stats(health + other.health, attack + other.attack, defense + other.defense, magic + other.magic);
    }
    public int get(StatType s) {
        return switch (s) {
            case HEALTH -> health;
            case ATTACK -> attack;
            case DEFENSE -> defense;
            case MAGIC -> magic;
        };
    }
}
