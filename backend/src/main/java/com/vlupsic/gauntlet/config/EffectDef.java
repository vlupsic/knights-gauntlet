package com.vlupsic.gauntlet.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.vlupsic.gauntlet.domain.StatType;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
    @JsonSubTypes.Type(value = EffectDef.Damage.class,     name = "damage"),
    @JsonSubTypes.Type(value = EffectDef.Heal.class,       name = "heal"),
    @JsonSubTypes.Type(value = EffectDef.Buff.class,       name = "buff"),
    @JsonSubTypes.Type(value = EffectDef.Debuff.class,     name = "debuff"),
    @JsonSubTypes.Type(value = EffectDef.Drain.class,      name = "drain"),
    @JsonSubTypes.Type(value = EffectDef.SelfDamage.class, name = "selfDamage"),
})
public sealed interface EffectDef {
    record Damage(int base) implements EffectDef {}
    record Heal(int base) implements EffectDef {}
    record Buff(StatType stat, int duration) implements EffectDef {}
    record Debuff(StatType stat, int duration) implements EffectDef {}
    record Drain(int base) implements EffectDef {}
    record SelfDamage(int base) implements EffectDef {}
}
