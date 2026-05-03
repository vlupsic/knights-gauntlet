package com.vlupsic.gauntlet.battle;

import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleEvent;
import com.vlupsic.gauntlet.domain.BattleState;
import java.time.Instant;
import java.util.List;

public class BattleSession {
    private final BattleState state;
    private final Instant createdAt;
    private volatile CachedMove cache; // single-reference write makes reads atomic

    private record CachedMove(int turn, MoveDef move, List<BattleEvent> events) {}

    public BattleSession(BattleState state) {
        this.state = state;
        this.createdAt = Instant.now();
    }

    public BattleState state() { return state; }
    public Instant createdAt() { return createdAt; }

    public boolean hasCachedMonsterMoveForTurn(int turn) {
        CachedMove c = cache;
        return c != null && c.turn() == turn;
    }

    public void cacheMonsterMove(int turn, MoveDef move, List<BattleEvent> events) {
        this.cache = new CachedMove(turn, move, List.copyOf(events));
    }

    public MoveDef cachedMonsterMove() {
        CachedMove c = cache;
        return c == null ? null : c.move();
    }

    public List<BattleEvent> cachedMonsterEvents() {
        CachedMove c = cache;
        return c == null ? List.of() : c.events();
    }
}
