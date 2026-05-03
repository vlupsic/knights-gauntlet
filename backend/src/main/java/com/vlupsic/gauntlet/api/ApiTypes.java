package com.vlupsic.gauntlet.api;

import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.config.MonsterDef;
import com.vlupsic.gauntlet.config.LevelCurveEntry;
import com.vlupsic.gauntlet.domain.BattleEvent;
import com.vlupsic.gauntlet.domain.Stats;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class ApiTypes {
    private ApiTypes() {}

    public record HeroBaseDto(String id, String name, Stats baseStats, List<String> defaultMoveIds, int equippedSlots) {}

    public record RunConfigDto(
        HeroBaseDto hero,
        List<MoveDef> moves,
        List<MonsterDto> encounters,
        List<LevelCurveEntry> levelCurve,
        List<Integer> xpRewards,
        BalanceDto balance
    ) {}

    public record MonsterDto(String id, String name, Stats stats, List<String> moveIds) {
        public static MonsterDto of(MonsterDef m) {
            return new MonsterDto(m.id(), m.name(), m.stats(), m.moveIds());
        }
    }

    public record BalanceDto(double buffMultiplier, double debuffMultiplier, int minDamage) {}

    public record HeroStateDto(
        @NotBlank String id,
        @Min(1) int level,
        @NotNull Stats stats,
        @NotNull @Size(min = 1, max = 4) List<String> equippedMoveIds
    ) {}

    public record StartBattleRequest(
        @Min(0) int encounterIndex,
        @NotNull @Valid HeroStateDto hero
    ) {}

    public record CombatantDto(String id, String name, int currentHp, int maxHp, List<ActiveModifierDto> modifiers) {}

    public record ActiveModifierDto(String stat, double multiplier, int remainingTurns) {}

    public record BattleStateDto(
        String battleId,
        int encounterIndex,
        int turn,
        String phase,         // HERO_TURN | MONSTER_TURN | FINISHED
        String winner,        // HERO | MONSTER | null
        CombatantDto hero,
        CombatantDto monster,
        List<String> heroEquippedMoves,
        List<BattleEvent> recentEvents,
        List<BattleEvent> log
    ) {}

    public record StartBattleResponse(BattleStateDto state) {}

    public record PlayerMoveRequest(@NotBlank String moveId) {}

    public record PlayerMoveResponse(BattleStateDto state) {}

    public record NextMoveResponse(String moveId, BattleStateDto state) {}

    public record EndBattleResponse(boolean victory, int xpAwarded, String learnedMoveId) {}
}
