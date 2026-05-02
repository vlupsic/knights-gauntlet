package com.vlupsic.gauntlet.config;

import com.vlupsic.gauntlet.domain.Stats;
import java.util.List;

public record HeroDef(String id, String name, Stats baseStats, List<String> defaultMoveIds, int equippedSlots) {}
