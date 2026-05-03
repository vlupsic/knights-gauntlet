package com.vlupsic.gauntlet.combat;

import com.vlupsic.gauntlet.config.EffectDef;
import com.vlupsic.gauntlet.config.GameConfig;
import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleEvent;
import com.vlupsic.gauntlet.domain.Combatant;
import com.vlupsic.gauntlet.domain.MoveType;
import com.vlupsic.gauntlet.domain.StatType;
import java.util.ArrayList;
import java.util.List;

public class CombatResolver {
    private final GameConfig.Balance balance;

    public CombatResolver(GameConfig.Balance balance) {
        this.balance = balance;
    }

    public List<BattleEvent> apply(MoveDef move, Combatant caster, Combatant target) {
        List<BattleEvent> events = new ArrayList<>();
        events.add(BattleEvent.movePlayed(caster.side(), move.id(), caster.name()));
        for (EffectDef effect : move.effects()) {
            applyEffect(effect, move.type(), caster, target, events);
        }
        return events;
    }

    private void applyEffect(EffectDef effect, MoveType moveType, Combatant caster, Combatant target, List<BattleEvent> events) {
        switch (effect) {
            case EffectDef.Damage d -> {
                int dmg = computeDamage(d.base(), moveType, caster, target);
                int actual = target.dealDamage(dmg);
                events.add(BattleEvent.damage(caster.side(), actual));
            }
            case EffectDef.Heal h -> {
                int amount = DamageCalculator.heal(h.base(), ModifierEngine.effective(caster, StatType.MAGIC));
                int actual = caster.heal(amount);
                events.add(BattleEvent.heal(caster.side(), actual));
            }
            case EffectDef.Buff b -> {
                ModifierEngine.applyOrRefresh(caster, b.stat(), balance.buffMultiplier(), b.duration());
                events.add(BattleEvent.buff(caster.side(), b.stat(), b.duration()));
            }
            case EffectDef.Debuff d -> {
                ModifierEngine.applyOrRefresh(target, d.stat(), balance.debuffMultiplier(), d.duration());
                events.add(BattleEvent.debuff(target.side(), d.stat(), d.duration()));
            }
            case EffectDef.Drain d -> {
                int dmg = DamageCalculator.magic(d.base(), ModifierEngine.effective(caster, StatType.MAGIC), balance.minDamage());
                int actual = target.dealDamage(dmg);
                events.add(BattleEvent.damage(caster.side(), actual));
                int healed = caster.heal(actual);
                events.add(BattleEvent.heal(caster.side(), healed));
            }
            case EffectDef.SelfDamage sd -> {
                int actual = caster.dealDamage(sd.base());
                events.add(BattleEvent.selfDamage(caster.side(), actual));
            }
        }
    }

    private int computeDamage(int base, MoveType type, Combatant caster, Combatant target) {
        return switch (type) {
            case PHYSICAL -> DamageCalculator.physical(
                base,
                ModifierEngine.effective(caster, StatType.ATTACK),
                ModifierEngine.effective(target, StatType.DEFENSE),
                balance.minDamage());
            case MAGIC -> DamageCalculator.magic(
                base,
                ModifierEngine.effective(caster, StatType.MAGIC),
                balance.minDamage());
        };
    }
}
