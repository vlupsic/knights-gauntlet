package com.vlupsic.gauntlet.config;

import com.vlupsic.gauntlet.domain.Stats;

public record LevelCurveEntry(int level, int xpToNext, Stats statIncrease) {}
