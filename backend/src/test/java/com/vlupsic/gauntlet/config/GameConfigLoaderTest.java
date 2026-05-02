package com.vlupsic.gauntlet.config;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GameConfigLoaderTest {
    @Autowired GameConfigLoader loader;

    @Test
    void loadsAllSpecMoves() {
        GameConfig c = loader.get();
        assertThat(c.moves()).extracting(MoveDef::id)
            .contains("slash","shield_up","battle_cry","second_wind",
                "shadow_bolt","drain_life","curse","dark_pact",
                "bite","web_throw","pounce","skitter",
                "flame_breath","claw_swipe","intimidate","dragon_scales",
                "rusty_blade","dirty_kick","frenzy","headbutt",
                "firebolt","arcane_surge","mana_drain","hex_shield");
        assertThat(c.encounters()).hasSize(5);
        assertThat(c.hero().id()).isEqualTo("knight");
    }
}
