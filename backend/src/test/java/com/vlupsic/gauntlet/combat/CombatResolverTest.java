package com.vlupsic.gauntlet.combat;

import static org.assertj.core.api.Assertions.assertThat;

import com.vlupsic.gauntlet.config.EffectDef;
import com.vlupsic.gauntlet.config.GameConfig;
import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CombatResolverTest {
    private CombatResolver resolver;
    private Combatant hero;
    private Combatant monster;

    @BeforeEach
    void setup() {
        GameConfig.Balance balance = new GameConfig.Balance(1.5, 0.6, 1);
        resolver = new CombatResolver(balance);
        hero = new Combatant(Combatant.Side.HERO, "knight", "Knight", new Stats(50, 10, 8, 8));
        monster = new Combatant(Combatant.Side.MONSTER, "spider", "Spider", new Stats(40, 9, 6, 2));
    }

    @Test
    void physicalDamageMoveAppliesAttackVsDefense() {
        MoveDef slash = new MoveDef("slash", "Slash", MoveType.PHYSICAL, "", List.of(new EffectDef.Damage(14)));
        var events = resolver.apply(slash, hero, monster);
        // 14 + (10 - 6) = 18
        assertThat(monster.currentHp()).isEqualTo(40 - 18);
        assertThat(events).extracting(BattleEvent::kind).contains(BattleEvent.Kind.DAMAGE);
    }

    @Test
    void buffMoveAddsModifierAndDoesNotDamageTarget() {
        MoveDef shieldUp = new MoveDef("shield_up", "Shield Up", MoveType.PHYSICAL, "", List.of(new EffectDef.Buff(StatType.DEFENSE, 2)));
        resolver.apply(shieldUp, hero, monster);
        assertThat(hero.modifiers()).hasSize(1);
        assertThat(monster.currentHp()).isEqualTo(40);
    }

    @Test
    void drainDealsDamageAndHealsCasterForSameAmount() {
        // hero takes some damage first so we can read drain damage
        hero.dealDamage(20);
        int heroHpBefore = hero.currentHp();

        // witch starts wounded so the drain heal is observable
        Combatant witch = new Combatant(Combatant.Side.MONSTER, "witch", "Witch", new Stats(40, 4, 5, 14));
        witch.dealDamage(25); // witch at 15/40
        int witchHpBefore = witch.currentHp();

        MoveDef drain = new MoveDef("drain_life", "Drain Life", MoveType.MAGIC, "", List.of(new EffectDef.Drain(9)));
        resolver.apply(drain, witch, hero);

        // damage = 9 + 14 = 23 magic (ignores defense)
        int expectedDamage = 23;
        int actualDealt = Math.min(heroHpBefore, expectedDamage);
        assertThat(hero.currentHp()).isEqualTo(heroHpBefore - actualDealt);
        // witch heals for the actual damage dealt; cap at maxHp 40
        int expectedHeal = Math.min(40 - witchHpBefore, actualDealt);
        assertThat(witch.currentHp()).isEqualTo(witchHpBefore + expectedHeal);
    }

    @Test
    void selfDamagePlusBuffComposes() {
        MoveDef darkPact = new MoveDef("dark_pact", "Dark Pact", MoveType.MAGIC, "",
            List.of(new EffectDef.SelfDamage(6), new EffectDef.Buff(StatType.MAGIC, 2)));
        Combatant witch = new Combatant(Combatant.Side.MONSTER, "witch", "Witch", new Stats(40, 4, 5, 14));
        resolver.apply(darkPact, witch, hero);
        assertThat(witch.currentHp()).isEqualTo(40 - 6);
        assertThat(witch.modifiers()).hasSize(1);
    }
}
