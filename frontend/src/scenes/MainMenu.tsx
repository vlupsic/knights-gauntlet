import { api } from '../api/client';
import { useGameStore } from '../store/gameStore';

export function MainMenu() {
  const { setLoading, setError, startNewRun, loading, error } = useGameStore();

  const onStart = async () => {
    setLoading(true);
    setError(null);
    try {
      const cfg = await api.getRunConfig();
      startNewRun(cfg);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  const onExit = () => {
    window.close();
    // window.close only works on windows opened by script; otherwise show message
    setError("Use your browser's close tab/window control to exit.");
  };

  return (
    <div className="h-full flex flex-col items-center justify-center gap-6">
      <h1 className="text-5xl font-extrabold tracking-tight text-amber-300">Knight's Gauntlet</h1>
      <p className="text-slate-300 max-w-md text-center">
        Five monsters stand between you and victory. Choose your moves, learn from your foes, level up.
      </p>
      <div className="flex flex-col gap-3 w-64">
        <button
          onClick={onStart}
          disabled={loading}
          className="bg-amber-500 hover:bg-amber-400 disabled:opacity-50 text-slate-900 font-bold py-3 rounded-lg shadow"
        >
          {loading ? 'Loading…' : 'Start a New Run'}
        </button>
        <button
          onClick={onExit}
          className="bg-slate-700 hover:bg-slate-600 text-slate-100 font-semibold py-3 rounded-lg"
        >
          Exit
        </button>
      </div>
      {error && <div className="text-red-400 text-sm">{error}</div>}
    </div>
  );
}
