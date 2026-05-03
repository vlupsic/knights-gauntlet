package com.vlupsic.gauntlet.battle;

import com.vlupsic.gauntlet.api.ApiTypes;
import com.vlupsic.gauntlet.domain.*;
import java.util.List;

public final class BattleMapper {
    private BattleMapper() {}

    public static ApiTypes.BattleStateDto toDto(BattleState state, List<BattleEvent> recent) {
        return new ApiTypes.BattleStateDto(
            state.battleId(),
            state.encounterIndex(),
            state.turn(),
            state.phase().name(),
            state.winner() == null ? null : state.winner().name(),
            combatant(state.hero()),
            combatant(state.monster()),
            state.heroEquippedMoves(),
            recent,
            state.log()
        );
    }

    private static ApiTypes.CombatantDto combatant(Combatant c) {
        var mods = c.modifiers().stream()
            .map(m -> new ApiTypes.ActiveModifierDto(m.stat().name(), m.multiplier(), m.remainingTurns()))
            .toList();
        return new ApiTypes.CombatantDto(c.id(), c.name(), c.currentHp(), c.maxHp(), mods);
    }
}
