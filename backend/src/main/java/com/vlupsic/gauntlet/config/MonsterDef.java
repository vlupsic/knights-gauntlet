package com.vlupsic.gauntlet.config;

import com.vlupsic.gauntlet.domain.Stats;
import java.util.List;

public record MonsterDef(String id, String name, Stats stats, List<String> moveIds) {}
