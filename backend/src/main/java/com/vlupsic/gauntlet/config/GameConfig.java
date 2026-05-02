package com.vlupsic.gauntlet.config;

import java.util.List;
import java.util.Map;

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

    public Map<String, MoveDef> movesById() {
        return moves.stream().collect(java.util.stream.Collectors.toMap(MoveDef::id, m -> m));
    }
    public Map<String, MonsterDef> monstersById() {
        return monsters.stream().collect(java.util.stream.Collectors.toMap(MonsterDef::id, m -> m));
    }
}
