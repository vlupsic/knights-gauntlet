import { useGameStore } from '../store/gameStore';

export function PostBattle() {
  const { postBattle, config, setScene, setPostBattle } = useGameStore();
  if (!postBattle || !config) return null;

  const learnedMove = postBattle.learnedMoveId
    ? config.moves.find(m => m.id === postBattle.learnedMoveId)
    : null;

  const onContinue = () => {
    setPostBattle(null);
    setScene('map');
  };

  return (
    <div className="h-full flex items-center justify-center">
      <div className="bg-slate-800 border border-slate-700 rounded-xl p-8 max-w-md text-center flex flex-col gap-4">
        {postBattle.victory ? (
          <>
            <h2 className="text-3xl font-extrabold text-emerald-400">Victory!</h2>
            <div className="text-slate-200">+{postBattle.xpAwarded} XP</div>
            {postBattle.leveledUp && (
              <div className="bg-slate-900 border border-amber-500 rounded p-3">
                <div className="text-amber-300 font-bold">Level up! Now level {postBattle.newLevel}</div>
                {postBattle.statGains && (
                  <div className="text-xs text-slate-300 mt-2 flex flex-wrap justify-center gap-x-3 gap-y-1">
                    {postBattle.statGains.health > 0 && <span><span className="text-emerald-300">+{postBattle.statGains.health}</span> HP</span>}
                    {postBattle.statGains.attack > 0 && <span><span className="text-emerald-300">+{postBattle.statGains.attack}</span> ATK</span>}
                    {postBattle.statGains.defense > 0 && <span><span className="text-emerald-300">+{postBattle.statGains.defense}</span> DEF</span>}
                    {postBattle.statGains.magic > 0 && <span><span className="text-emerald-300">+{postBattle.statGains.magic}</span> MAG</span>}
                  </div>
                )}
              </div>
            )}
            {learnedMove && (
              <div className="bg-slate-900 border border-amber-500 rounded p-3">
                <div className="text-xs uppercase text-amber-400 mb-1">Move learned</div>
                <div className="font-bold">{learnedMove.name}</div>
                <div className="text-xs text-slate-400 mt-1">{learnedMove.description}</div>
              </div>
            )}
          </>
        ) : (
          <>
            <h2 className="text-3xl font-extrabold text-rose-400">Defeated</h2>
            <div className="text-slate-300">No XP, no new moves. Try again?</div>
          </>
        )}
        <button onClick={onContinue}
          className="bg-amber-500 hover:bg-amber-400 text-slate-900 font-bold py-2 rounded">
          Return to map
        </button>
      </div>
    </div>
  );
}
