import { useGameStore } from '../store/gameStore';

export function MoveManagement() {
  const { config, run, setEquipped, toggleMoveManagement } = useGameStore();
  if (!config || !run) return null;

  const cap = config.hero.equippedSlots;
  const equipped = run.equippedMoveIds;
  const known = run.learnedMoveIds;

  // dedupe for display while preserving order; allow duplicates in collection
  const knownDisplay = known;

  const toggle = (moveId: string) => {
    const isEquipped = equipped.includes(moveId);
    if (isEquipped) {
      if (equipped.length === 1) return; // must keep at least 1
      setEquipped(equipped.filter(m => m !== moveId));
    } else {
      if (equipped.length >= cap) return; // capped
      setEquipped([...equipped, moveId]);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/70 flex items-center justify-center z-50">
      <div className="bg-slate-800 border border-slate-700 rounded-xl p-6 max-w-2xl w-full max-h-[85vh] overflow-y-auto">
        <div className="flex justify-between items-center mb-4">
          <h2 className="text-2xl font-bold text-amber-300">Manage Moves</h2>
          <button onClick={() => toggleMoveManagement(false)} className="text-slate-300 hover:text-white">✕</button>
        </div>
        <p className="text-sm text-slate-400 mb-4">
          Equip up to {cap}. {equipped.length}/{cap} equipped.
        </p>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
          {knownDisplay.map((moveId, idx) => {
            const move = config.moves.find(m => m.id === moveId);
            if (!move) return null;
            const isEquipped = equipped.includes(moveId);
            return (
              <button
                key={moveId + idx}
                onClick={() => toggle(moveId)}
                className={[
                  'text-left p-3 rounded border transition',
                  isEquipped ? 'border-amber-400 bg-slate-900' : 'border-slate-700 bg-slate-800 hover:bg-slate-700',
                ].join(' ')}
              >
                <div className="flex justify-between items-start">
                  <div className="font-semibold">{move.name}</div>
                  <span className="text-xs uppercase text-slate-400 capitalize">{move.type}</span>
                </div>
                <div className="text-xs text-slate-400 mt-1">{move.description}</div>
                {isEquipped && <div className="text-amber-300 text-xs mt-2">✓ Equipped</div>}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
