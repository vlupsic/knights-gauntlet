package com.vlupsic.gauntlet.config;

import com.vlupsic.gauntlet.domain.MoveType;
import java.util.List;

public record MoveDef(String id, String name, MoveType type, String description, List<EffectDef> effects) {}
