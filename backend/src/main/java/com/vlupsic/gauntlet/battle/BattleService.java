package com.vlupsic.gauntlet.battle;

import com.vlupsic.gauntlet.ai.MonsterAi;
import com.vlupsic.gauntlet.ai.RandomAi;
import com.vlupsic.gauntlet.api.ApiTypes;
import com.vlupsic.gauntlet.combat.CombatResolver;
import com.vlupsic.gauntlet.combat.ModifierEngine;
import com.vlupsic.gauntlet.config.GameConfig;
import com.vlupsic.gauntlet.config.GameConfigLoader;
import com.vlupsic.gauntlet.config.MoveDef;
import com.vlupsic.gauntlet.config.MonsterDef;
import com.vlupsic.gauntlet.domain.*;
import com.vlupsic.gauntlet.error.BattleNotFoundException;
import com.vlupsic.gauntlet.error.InvalidMoveException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class BattleService {
    private static final Duration TTL = Duration.ofMinutes(30);

    private final GameConfigLoader configLoader;
    private final CombatResolver resolver;
    private final MonsterAi ai;
    private final Random rng;
    private final Map<String, BattleSession> sessions = new ConcurrentHashMap<>();

    public BattleService(GameConfigLoader configLoader) {
        this.configLoader = configLoader;
        GameConfig cfg = configLoader.get();
        this.resolver = new CombatResolver(cfg.balance());
        this.rng = new Random();
        this.ai = new RandomAi(rng);     // Phase 6 swaps in SituationalAi
    }

    public BattleState startBattle(int encounterIndex, ApiTypes.HeroStateDto heroState) {
        GameConfig cfg = configLoader.get();
        if (encounterIndex < 0 || encounterIndex >= cfg.encounters().size()) {
            throw new InvalidMoveException("encounterIndex out of range");
        }
        validateHeroMoves(cfg, heroState);

        String monsterId = cfg.encounters().get(encounterIndex);
        MonsterDef monsterDef = cfg.monstersById().get(monsterId);

        Combatant hero = new Combatant(Combatant.Side.HERO, cfg.hero().id(), cfg.hero().name(), heroState.stats());
        Combatant monster = new Combatant(Combatant.Side.MONSTER, monsterDef.id(), monsterDef.name(), monsterDef.stats());

        String battleId = UUID.randomUUID().toString();
        BattleState state = new BattleState(battleId, encounterIndex, hero, monster, heroState.equippedMoveIds());
        sessions.put(battleId, new BattleSession(state));
        evictExpired();
        return state;
    }

    public BattleState playerMove(String battleId, String moveId) {
        BattleSession session = require(battleId);
        BattleState state = session.state();
        if (state.phase() != BattleState.Phase.HERO_TURN) {
            throw new InvalidMoveException("Not hero's turn");
        }
        if (!state.heroEquippedMoves().contains(moveId)) {
            throw new InvalidMoveException("Move not equipped: " + moveId);
        }
        MoveDef move = configLoader.get().movesById().get(moveId);
        if (move == null) throw new InvalidMoveException("Unknown move: " + moveId);

        List<BattleEvent> events = resolver.apply(move, state.hero(), state.monster());
        events.forEach(state::appendLog);

        if (!state.monster().isAlive()) {
            state.setWinner(Combatant.Side.HERO);
            state.appendLog(BattleEvent.end(Combatant.Side.HERO));
            return state;
        }
        state.setPhase(BattleState.Phase.MONSTER_TURN);
        return state;
    }

    public NextMoveResolution nextMonsterMove(String battleId) {
        BattleSession session = require(battleId);
        BattleState state = session.state();

        // Idempotency: the cache is keyed against the turn during which the monster acted.
        // The expected key depends on the current phase, because incrementTurn() runs only
        // on the survival path:
        //   - MONSTER_TURN, repeat call mid-turn:                expected == state.turn()
        //   - HERO_TURN, repeat call after monster survived:     expected == state.turn() - 1
        //   - FINISHED, repeat call after monster killed hero:   expected == state.turn() (turn was not incremented on kill)
        int expected = switch (state.phase()) {
            case MONSTER_TURN, FINISHED -> state.turn();
            case HERO_TURN -> state.turn() - 1;
        };
        if (session.hasCachedMonsterMoveForTurn(expected)) {
            return new NextMoveResolution(session.cachedMonsterMove().id(), session.cachedMonsterEvents(), state);
        }

        // Battle finished without a cached monster action for this turn (only when the hero
        // killed the monster on a hero turn — the monster never acted, so there's nothing to return).
        if (state.phase() == BattleState.Phase.FINISHED) {
            return new NextMoveResolution(null, List.of(), state);
        }
        if (state.phase() != BattleState.Phase.MONSTER_TURN) {
            throw new InvalidMoveException("Not monster's turn");
        }

        GameConfig cfg = configLoader.get();
        MonsterDef monsterDef = cfg.monstersById().get(state.monster().id());
        List<MoveDef> available = monsterDef.moveIds().stream().map(cfg.movesById()::get).toList();

        int monsterTurn = state.turn(); // capture before state mutations

        MoveDef chosen = ai.chooseMove(state, available);
        List<BattleEvent> events = resolver.apply(chosen, state.monster(), state.hero());
        events.forEach(state::appendLog);

        // tick modifiers at end of round (after monster acts)
        ModifierEngine.tick(state.hero());
        ModifierEngine.tick(state.monster());

        if (!state.hero().isAlive()) {
            state.setWinner(Combatant.Side.MONSTER);
            state.appendLog(BattleEvent.end(Combatant.Side.MONSTER));
        } else {
            state.setPhase(BattleState.Phase.HERO_TURN);
            state.incrementTurn();
        }

        session.cacheMonsterMove(monsterTurn, chosen, events);
        return new NextMoveResolution(chosen.id(), events, state);
    }

    public ApiTypes.EndBattleResponse endBattle(String battleId) {
        BattleSession session = require(battleId);
        BattleState state = session.state();
        if (state.phase() != BattleState.Phase.FINISHED) {
            throw new InvalidMoveException("Battle not yet finished");
        }
        sessions.remove(battleId);
        boolean victory = state.winner() == Combatant.Side.HERO;
        if (!victory) {
            return new ApiTypes.EndBattleResponse(false, 0, null);
        }
        GameConfig cfg = configLoader.get();
        int xp = cfg.xpRewards().get(state.encounterIndex());
        // pick a random move from the monster's pool to teach the hero
        MonsterDef monsterDef = cfg.monstersById().get(state.monster().id());
        String learned = monsterDef.moveIds().get(rng.nextInt(monsterDef.moveIds().size()));
        return new ApiTypes.EndBattleResponse(true, xp, learned);
    }

    public BattleState getState(String battleId) {
        return require(battleId).state();
    }

    private BattleSession require(String id) {
        BattleSession s = sessions.get(id);
        if (s == null) throw new BattleNotFoundException(id);
        return s;
    }

    private void evictExpired() {
        Instant cutoff = Instant.now().minus(TTL);
        sessions.entrySet().removeIf(e -> e.getValue().createdAt().isBefore(cutoff));
    }

    private void validateHeroMoves(GameConfig cfg, ApiTypes.HeroStateDto hero) {
        if (hero.equippedMoveIds().size() > cfg.hero().equippedSlots()) {
            throw new InvalidMoveException("Too many equipped moves; max " + cfg.hero().equippedSlots());
        }
        var movesById = cfg.movesById();
        for (String mid : hero.equippedMoveIds()) {
            if (!movesById.containsKey(mid)) throw new InvalidMoveException("Unknown move: " + mid);
        }
    }

    public record NextMoveResolution(String moveId, List<BattleEvent> events, BattleState state) {}
}
