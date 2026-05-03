package com.vlupsic.gauntlet.combat;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class DamageCalculatorTest {
    @Test
    void physicalDamageScalesWithAttackAndIsReducedByDefense() {
        // base 14, attack 10, defense 5 → 14 + (10-5) = 19; floor = max(1, ...)
        assertThat(DamageCalculator.physical(14, 10, 5, 1)).isEqualTo(19);
    }

    @Test
    void physicalDamageNeverGoesBelowOne_whenDefenseExceedsAttack() {
        assertThat(DamageCalculator.physical(5, 4, 20, 1)).isEqualTo(1);
    }

    @Test
    void physicalDamageHonorsConfigurableMinDamage() {
        // raw would be 5 + 4 - 20 = -11, but minDamage=3 floors it
        assertThat(DamageCalculator.physical(5, 4, 20, 3)).isEqualTo(3);
    }

    @Test
    void magicDamageScalesWithMagicAndIgnoresDefense() {
        // base 20 + magic 8 = 28
        assertThat(DamageCalculator.magic(20, 8, 1)).isEqualTo(28);
    }

    @Test
    void healScalesWithMagic() {
        assertThat(DamageCalculator.heal(12, 8)).isEqualTo(20);
    }
}
