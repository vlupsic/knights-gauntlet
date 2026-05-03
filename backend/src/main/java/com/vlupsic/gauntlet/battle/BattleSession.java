package com.vlupsic.gauntlet.battle;

import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.domain.BattleEvent;
import com.vlupsic.gauntlet.domain.BattleState;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class BattleSession {
    private final BattleState state;
    private final Instant createdAt;
    private MoveDef cachedMonsterMove;     // resolved once per monster turn
    private List<BattleEvent> cachedMonsterEvents;
    private int cachedMonsterTurn = -1;

    public BattleSession(BattleState state) {
        this.state = state;
        this.createdAt = Instant.now();
    }

    public BattleState state() { return state; }
    public Instant createdAt() { return createdAt; }

    public boolean hasCachedMonsterMoveForTurn(int turn) {
        return cachedMonsterMove != null && cachedMonsterTurn == turn;
    }

    public void cacheMonsterMove(int turn, MoveDef move, List<BattleEvent> events) {
        this.cachedMonsterTurn = turn;
        this.cachedMonsterMove = move;
        this.cachedMonsterEvents = new ArrayList<>(events);
    }

    public MoveDef cachedMonsterMove() { return cachedMonsterMove; }
    public List<BattleEvent> cachedMonsterEvents() { return cachedMonsterEvents; }
}
