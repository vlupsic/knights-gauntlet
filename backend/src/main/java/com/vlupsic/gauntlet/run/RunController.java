package com.vlupsic.gauntlet.run;

import com.vlupsic.gauntlet.api.ApiTypes;
import com.vlupsic.gauntlet.config.GameConfig;
import com.vlupsic.gauntlet.config.GameConfigLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/run")
public class RunController {
    private final GameConfigLoader loader;

    public RunController(GameConfigLoader loader) { this.loader = loader; }

    @GetMapping("/config")
    public ApiTypes.RunConfigDto config() {
        GameConfig cfg = loader.get();
        var hero = cfg.hero();
        var encounters = cfg.encounters().stream()
            .map(id -> ApiTypes.MonsterDto.of(cfg.monstersById().get(id)))
            .toList();
        return new ApiTypes.RunConfigDto(
            new ApiTypes.HeroBaseDto(hero.id(), hero.name(), hero.baseStats(), hero.defaultMoveIds(), hero.equippedSlots()),
            cfg.moves(),
            encounters,
            cfg.levelCurve(),
            cfg.xpRewards(),
            new ApiTypes.BalanceDto(cfg.balance().buffMultiplier(), cfg.balance().debuffMultiplier(), cfg.balance().minDamage())
        );
    }
}
