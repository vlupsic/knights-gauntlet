package com.vlupsic.gauntlet.config;

import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Component
public class GameConfigLoader {
    private final ResourceLoader resourceLoader;
    private GameConfig config;

    public GameConfigLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Value("${game.config-path:classpath:game-config.yml}")
    private String configPath;

    @PostConstruct
    public void load() throws Exception {
        Resource resource = resourceLoader.getResource(configPath);
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);
        try (InputStream in = resource.getInputStream()) {
            this.config = mapper.readValue(in, GameConfig.class);
        }
        validate();
    }

    public GameConfig get() { return config; }

    private void validate() {
        if (config.encounters().size() != 5) throw new IllegalStateException("encounters must have 5 entries");
        if (config.xpRewards() == null || config.xpRewards().size() != 5) {
            throw new IllegalStateException("xpRewards must have 5 entries (one per encounter)");
        }
        if (config.levelCurve() == null || config.levelCurve().isEmpty()) {
            throw new IllegalStateException("levelCurve must not be empty");
        }
        if (config.levelCurve().stream().noneMatch(e -> e.level() == 1)) {
            throw new IllegalStateException("levelCurve must include level 1");
        }
        if (config.hero().equippedSlots() <= 0) {
            throw new IllegalStateException("hero.equippedSlots must be positive");
        }
        if (config.hero().defaultMoveIds().size() > config.hero().equippedSlots()) {
            throw new IllegalStateException("hero.defaultMoveIds size exceeds equippedSlots");
        }
        var monstersById = config.monstersById();
        var movesById = config.movesById();
        for (String mid : config.encounters()) {
            if (!monstersById.containsKey(mid)) throw new IllegalStateException("unknown monster id in encounters: " + mid);
        }
        for (var monster : config.monsters()) {
            for (String moveId : monster.moveIds()) {
                if (!movesById.containsKey(moveId)) throw new IllegalStateException("unknown move id: " + moveId);
            }
        }
        for (String moveId : config.hero().defaultMoveIds()) {
            if (!movesById.containsKey(moveId)) throw new IllegalStateException("unknown hero move id: " + moveId);
        }
    }
}
