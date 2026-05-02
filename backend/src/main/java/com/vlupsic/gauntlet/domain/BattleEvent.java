package com.vlupsic.gauntlet.domain;

public record BattleEvent(
    Combatant.Side actor,
    Kind kind,
    String moveId,
    StatType stat,
    Integer amount,
    Integer duration,
    String message
) {
    public enum Kind { MOVE_PLAYED, DAMAGE, HEAL, SELF_DAMAGE, BUFF_APPLIED, DEBUFF_APPLIED, MODIFIER_EXPIRED, BATTLE_END }

    public static BattleEvent movePlayed(Combatant.Side actor, String moveId, String name) {
        return new BattleEvent(actor, Kind.MOVE_PLAYED, moveId, null, null, null, name + " used " + moveId);
    }
    public static BattleEvent damage(Combatant.Side actor, int amount) {
        return new BattleEvent(actor, Kind.DAMAGE, null, null, amount, null, "Dealt " + amount + " damage");
    }
    public static BattleEvent heal(Combatant.Side actor, int amount) {
        return new BattleEvent(actor, Kind.HEAL, null, null, amount, null, "Healed " + amount);
    }
    public static BattleEvent selfDamage(Combatant.Side actor, int amount) {
        return new BattleEvent(actor, Kind.SELF_DAMAGE, null, null, amount, null, "Lost " + amount + " HP");
    }
    public static BattleEvent buff(Combatant.Side actor, StatType s, int duration) {
        return new BattleEvent(actor, Kind.BUFF_APPLIED, null, s, null, duration, s + " up for " + duration + " turns");
    }
    public static BattleEvent debuff(Combatant.Side actor, StatType s, int duration) {
        return new BattleEvent(actor, Kind.DEBUFF_APPLIED, null, s, null, duration, s + " down for " + duration + " turns");
    }
    public static BattleEvent end(Combatant.Side winner) {
        return new BattleEvent(winner, Kind.BATTLE_END, null, null, null, null, winner + " wins");
    }
}
