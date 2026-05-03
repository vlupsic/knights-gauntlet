import { useEffect, useRef, useState } from 'react';
import { api } from '../api/client';
import { useGameStore } from '../store/gameStore';
import { CombatantCard } from '../components/CombatantCard';
import { MoveButton } from '../components/MoveButton';

export function Battle() {
  const { config, run, battle, setBattle, applyBattleResult, setError } = useGameStore();
  const [busy, setBusy] = useState(false);
  const [flash, setFlash] = useState<string | null>(null);
  const startedRef = useRef(false);

  useEffect(() => {
    if (!config || !run || startedRef.current) return;
    const encIdx = useGameStore.getState().currentEncounter ?? run.encounterIndex;
    startedRef.current = true;
    (async () => {
      try {
        const res = await api.startBattle(encIdx, {
          id: config.hero.id,
          level: run.level,
          stats: run.stats,
          equippedMoveIds: run.equippedMoveIds,
        });
        setBattle(res.state);
      } catch (e) {
        setError((e as Error).message);
        useGameStore.setState({ scene: 'map' });
      }
    })();
  }, [config, run, setBattle, setError]);

  if (!config || !run || !battle) {
    return <div className="h-full flex items-center justify-center text-slate-300">Preparing battle…</div>;
  }

  const heroMoves = run.equippedMoveIds.map(id => config.moves.find(m => m.id === id)!).filter(Boolean);

  const onMoveClick = async (moveId: string) => {
    if (busy || battle.phase !== 'HERO_TURN') return;
    setBusy(true);
    setFlash(null);
    try {
      const playerRes = await api.playerMove(battle.battleId, moveId);
      setBattle(playerRes.state);

      if (playerRes.state.phase === 'FINISHED') {
        await finalize(playerRes.state.battleId);
        return;
      }

      // briefly show the hero's effect, then trigger monster turn
      await sleep(450);
      const monsterRes = await api.nextMonsterMove(battle.battleId);
      setBattle(monsterRes.state);
      setFlash(monsterRes.moveId ? `Monster used ${monsterRes.moveId}` : null);

      if (monsterRes.state.phase === 'FINISHED') {
        await finalize(monsterRes.state.battleId);
      }
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };

  const finalize = async (battleId: string) => {
    try {
      const result = await api.endBattle(battleId);
      applyBattleResult({
        victory: result.victory,
        encounterIndex: battle.encounterIndex,
        xpAwarded: result.xpAwarded,
        learnedMoveId: result.learnedMoveId,
        leveledUp: false,    // recomputed in store
      });
    } catch (e) {
      setError((e as Error).message);
    }
  };

  const isHeroTurn = battle.phase === 'HERO_TURN';

  return (
    <div className="h-full p-6 max-w-5xl mx-auto flex flex-col gap-6">
      <div className="flex justify-between items-center">
        <h2 className="text-2xl font-bold text-amber-300">Encounter {battle.encounterIndex + 1}</h2>
        <div className="text-slate-400 text-sm">
          Turn {battle.turn} · {isHeroTurn ? 'Your turn' : battle.phase === 'MONSTER_TURN' ? 'Monster acts' : 'Battle over'}
        </div>
      </div>

      <div className="flex justify-between items-center gap-6">
        <CombatantCard data={battle.hero} side="hero" isActive={isHeroTurn} />
        <div className="text-3xl">⚔️</div>
        <CombatantCard data={battle.monster} side="monster" isActive={!isHeroTurn && battle.phase !== 'FINISHED'} />
      </div>

      {flash && <div className="text-center text-amber-200">{flash}</div>}

      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        {heroMoves.map(m => (
          <MoveButton key={m.id} move={m} disabled={busy || !isHeroTurn} onClick={() => onMoveClick(m.id)} />
        ))}
      </div>
    </div>
  );
}

function sleep(ms: number) { return new Promise(r => setTimeout(r, ms)); }
