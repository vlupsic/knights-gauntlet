import { useGameStore } from '../store/gameStore';

export function RunMap() {
  const { config, run, toggleMoveManagement, resetRun } = useGameStore();
  if (!config || !run) return null;

  const enterBattle = (idx: number) => {
    if (idx > run.encounterIndex) return;
    useGameStore.setState({ scene: 'battle', battle: null, currentEncounter: idx });
  };

  return (
    <div className="h-full p-6 flex flex-col gap-6 max-w-5xl mx-auto">
      <header className="flex justify-between items-center">
        <div>
          <h2 className="text-3xl font-bold text-amber-300">{config.hero.name}</h2>
          <div className="text-slate-300 text-sm">
            Level {run.level} · XP {run.xp} ·
            HP {run.stats.health} · ATK {run.stats.attack} · DEF {run.stats.defense} · MAG {run.stats.magic}
          </div>
        </div>
        <div className="flex gap-2">
          <button onClick={() => toggleMoveManagement(true)} className="bg-slate-700 hover:bg-slate-600 px-4 py-2 rounded">Manage Moves</button>
          <button onClick={resetRun} className="bg-slate-800 hover:bg-slate-700 px-4 py-2 rounded">Quit Run</button>
        </div>
      </header>

      <section>
        <h3 className="text-lg font-semibold text-slate-200 mb-2">Equipped moves</h3>
        <div className="flex gap-2 flex-wrap">
          {run.equippedMoveIds.map(id => {
            const m = config.moves.find(mm => mm.id === id);
            return (
              <span key={id} className="bg-slate-800 border border-slate-700 px-3 py-1 rounded text-sm">{m?.name ?? id}</span>
            );
          })}
        </div>
      </section>

      <section>
        <h3 className="text-lg font-semibold text-slate-200 mb-2">Encounters</h3>
        <div className="grid grid-cols-1 md:grid-cols-5 gap-3">
          {config.encounters.map((monster, idx) => {
            const isCompleted = idx < run.encounterIndex;
            const isCurrent = idx === run.encounterIndex;
            const isLocked = idx > run.encounterIndex;
            return (
              <button
                key={monster.id + idx}
                onClick={() => enterBattle(idx)}
                disabled={isLocked}
                className={[
                  'rounded-lg p-3 text-left border transition flex flex-col items-center gap-2',
                  isCurrent ? 'border-amber-400 bg-slate-800 hover:bg-slate-700' :
                  isCompleted ? 'border-emerald-700 bg-slate-800 hover:bg-slate-700' :
                  'border-slate-700 bg-slate-900 opacity-50 cursor-not-allowed',
                ].join(' ')}
              >
                <div className="text-xs uppercase tracking-wider text-slate-400 self-start">Encounter {idx + 1}</div>
                <div className="h-24 w-24 rounded bg-slate-900/80 flex items-center justify-center overflow-hidden">
                  <img
                    src={`/monsters/${monster.id}.png`}
                    alt={monster.name}
                    className={['h-full w-auto', isLocked ? 'grayscale' : ''].join(' ')}
                    style={{ imageRendering: 'pixelated' }}
                    onError={(e) => { (e.currentTarget as HTMLImageElement).style.display = 'none'; }}
                  />
                </div>
                <div className="text-base font-bold">{monster.name}</div>
                <div className="text-[11px] text-slate-400 self-start">
                  HP {monster.stats.health} · ATK {monster.stats.attack} · DEF {monster.stats.defense} · MAG {monster.stats.magic}
                </div>
                {isCompleted && <div className="text-emerald-400 text-xs">✓ Cleared (replay for XP)</div>}
                {isCurrent && <div className="text-amber-300 text-xs">Next up</div>}
              </button>
            );
          })}
        </div>
      </section>

      {run.completed && (
        <div className="mt-4 p-4 bg-emerald-900/40 border border-emerald-700 rounded">
          <div className="text-emerald-200 font-bold">Run complete! All five monsters defeated.</div>
        </div>
      )}
    </div>
  );
}
