import type { ActiveModifier } from '../api/types';

export function ModifierBadge({ mod }: { mod: ActiveModifier }) {
  const isBuff = mod.multiplier > 1;
  const arrow = isBuff ? '▲' : '▼';
  const color = isBuff ? 'bg-emerald-700/60 border-emerald-500 text-emerald-200'
                       : 'bg-rose-800/60 border-rose-500 text-rose-200';
  const label = mod.stat.charAt(0) + mod.stat.slice(1).toLowerCase();
  return (
    <span className={`inline-flex items-center gap-1 border px-2 py-0.5 rounded text-xs ${color}`}>
      <span>{arrow}</span>
      <span>{label}</span>
      <span className="opacity-70">{mod.remainingTurns}t</span>
    </span>
  );
}
