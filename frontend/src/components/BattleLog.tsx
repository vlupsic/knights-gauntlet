import { useEffect, useRef } from 'react';
import type { BattleEvent } from '../api/types';

export function BattleLog({ events, moveNameById }: { events: BattleEvent[]; moveNameById: (id: string) => string; }) {
  const ref = useRef<HTMLDivElement>(null);
  useEffect(() => {
    ref.current?.scrollTo({ top: ref.current.scrollHeight, behavior: 'smooth' });
  }, [events.length]);

  return (
    <div ref={ref} className="bg-slate-900/60 border border-slate-700 rounded p-3 h-40 overflow-y-auto text-sm">
      <ol className="flex flex-col gap-1">
        {events.map((e, i) => <li key={i} className={lineColor(e)}>{format(e, moveNameById)}</li>)}
      </ol>
    </div>
  );
}

function lineColor(e: BattleEvent): string {
  switch (e.kind) {
    case 'DAMAGE':         return e.actor === 'HERO' ? 'text-emerald-300' : 'text-rose-300';
    case 'HEAL':           return 'text-emerald-200';
    case 'SELF_DAMAGE':    return 'text-rose-200';
    case 'BUFF_APPLIED':   return 'text-sky-300';
    case 'DEBUFF_APPLIED': return 'text-fuchsia-300';
    case 'BATTLE_END':     return 'text-amber-300 font-bold';
    case 'MOVE_PLAYED':    return 'text-slate-200';
    default:               return 'text-slate-400';
  }
}

function format(e: BattleEvent, moveNameById: (id: string) => string): string {
  const who = e.actor === 'HERO' ? 'You' : 'Monster';
  switch (e.kind) {
    case 'MOVE_PLAYED':    return `${who} used ${e.moveId ? moveNameById(e.moveId) : '?'}`;
    case 'DAMAGE':         return `  → dealt ${e.amount} damage`;
    case 'HEAL':           return `  → healed ${e.amount}`;
    case 'SELF_DAMAGE':    return `  → lost ${e.amount} HP`;
    case 'BUFF_APPLIED':   return `  → ${who} ${e.stat} ↑ (${e.duration}t)`;
    case 'DEBUFF_APPLIED': return `  → opponent ${e.stat} ↓ (${e.duration}t)`;
    case 'BATTLE_END':     return `${e.actor} wins`;
    default:               return e.message;
  }
}
