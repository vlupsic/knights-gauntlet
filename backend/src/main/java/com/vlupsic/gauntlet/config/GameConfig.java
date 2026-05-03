package com.vlupsic.gauntlet.config;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record GameConfig(
    HeroDef hero,
    Balance balance,
    List<LevelCurveEntry> levelCurve,
    List<Integer> xpRewards,
    List<MoveDef> moves,
    List<MonsterDef> monsters,
    List<String> encounters
) {
    public record Balance(double buffMultiplier, double debuffMultiplier, int minDamage) {}

    private static final class Cache {
        Map<String, MoveDef> movesById;
        Map<String, MonsterDef> monstersById;
    }

    // Per-instance cache, populated on first access. Records can't hold non-component
    // state directly, so we route through an IdentityHashMap of cache holders. The map
    // only ever contains the single GameConfig loaded at startup, so it stays size 1
    // in production.
    private static final Map<GameConfig, Cache> CACHES =
        Collections.synchronizedMap(new IdentityHashMap<>());

    public Map<String, MoveDef> movesById() {
        Cache c = CACHES.computeIfAbsent(this, k -> new Cache());
        if (c.movesById == null) {
            c.movesById = moves.stream()
                .collect(Collectors.toUnmodifiableMap(MoveDef::id, m -> m));
        }
        return c.movesById;
    }

    public Map<String, MonsterDef> monstersById() {
        Cache c = CACHES.computeIfAbsent(this, k -> new Cache());
        if (c.monstersById == null) {
            c.monstersById = monsters.stream()
                .collect(Collectors.toUnmodifiableMap(MonsterDef::id, m -> m));
        }
        return c.monstersById;
    }
}
