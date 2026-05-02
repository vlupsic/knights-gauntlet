package com.vlupsic.gauntlet.domain;

import java.util.ArrayList;
import java.util.List;

public class BattleState {
    public enum Phase { HERO_TURN, MONSTER_TURN, FINISHED }

    private final String battleId;
    private final int encounterIndex;
    private final Combatant hero;
    private final Combatant monster;
    private final List<String> heroEquippedMoves;
    private Phase phase = Phase.HERO_TURN;
    private int turn = 1;
    private Combatant.Side winner;
    private final List<BattleEvent> log = new ArrayList<>();

    public BattleState(String battleId, int encounterIndex, Combatant hero, Combatant monster, List<String> heroEquippedMoves) {
        this.battleId = battleId;
        this.encounterIndex = encounterIndex;
        this.hero = hero;
        this.monster = monster;
        this.heroEquippedMoves = List.copyOf(heroEquippedMoves);
    }

    public String battleId() { return battleId; }
    public int encounterIndex() { return encounterIndex; }
    public Combatant hero() { return hero; }
    public Combatant monster() { return monster; }
    public List<String> heroEquippedMoves() { return heroEquippedMoves; }
    public Phase phase() { return phase; }
    public int turn() { return turn; }
    public Combatant.Side winner() { return winner; }
    public List<BattleEvent> log() { return log; }

    public void appendLog(BattleEvent e) { log.add(e); }
    public void setPhase(Phase p) { this.phase = p; }
    public void setWinner(Combatant.Side w) { this.winner = w; this.phase = Phase.FINISHED; }
    public void incrementTurn() { this.turn++; }
}
