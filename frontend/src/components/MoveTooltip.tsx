import type { Move } from '../api/types';
import type { Effect } from '../api/types';

export function MoveTooltip({ move }: { move: Move }) {
  return (
    <div className="absolute bottom-full mb-2 left-1/2 -translate-x-1/2 w-64 z-10 hidden group-hover:block">
      <div className="bg-slate-900 border border-slate-600 rounded p-3 shadow-xl text-left">
        <div className="flex justify-between items-center mb-1">
          <span className="font-bold">{move.name}</span>
          <span className="text-xs uppercase text-slate-400 capitalize">{move.type.toLowerCase()}</span>
        </div>
        <div className="text-xs text-slate-300">{move.description}</div>
        <div className="mt-2 flex flex-col gap-1">
          {move.effects.map((e, i) => (
            <div key={i} className="text-[11px] text-slate-400">
              {effectSummary(e, move.type.toLowerCase())}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function effectSummary(e: Effect, moveType: string): string {
  switch (e.kind) {
    case 'damage':     return `· Damage (base ${e.base ?? 0}, ${moveType})`;
    case 'heal':       return `· Heal (base ${e.base ?? 0}, scales Magic)`;
    case 'buff':       return `· +${e.stat} for ${e.duration ?? 2} turns`;
    case 'debuff':     return `· -${e.stat} on target for ${e.duration ?? 2} turns`;
    case 'drain':      return `· Drain ${e.base ?? 0} HP (heals caster)`;
    case 'selfDamage': return `· Costs ${e.base ?? 0} HP`;
  }
}
