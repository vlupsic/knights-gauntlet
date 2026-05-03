import type { CombatantDto } from '../api/types';
import { HpBar } from './HpBar';
import { ModifierBadge } from './ModifierBadge';

interface Props {
  data: CombatantDto;
  side: 'hero' | 'monster';
  isActive: boolean;
}

export function CombatantCard({ data, side, isActive }: Props) {
  return (
    <div className={[
      'rounded-xl border-2 bg-slate-800 p-4 flex flex-col gap-3 w-72',
      isActive ? 'border-amber-400 shadow-lg shadow-amber-500/30' : 'border-slate-700',
    ].join(' ')}>
      <div className="flex items-center justify-between">
        <div className="font-bold text-lg">{data.name}</div>
        <div className="text-xs text-slate-400 uppercase">{side}</div>
      </div>
      <div className={`h-32 rounded bg-gradient-to-br ${side === 'hero' ? 'from-blue-700 to-slate-700' : 'from-rose-800 to-slate-700'} flex items-center justify-center text-4xl`}>
        {side === 'hero' ? '🛡' : '👹'}
      </div>
      <HpBar current={data.currentHp} max={data.maxHp} />
      {data.modifiers.length > 0 && (
        <div className="flex flex-wrap gap-1">
          {data.modifiers.map((m, i) => <ModifierBadge key={i} mod={m} />)}
        </div>
      )}
    </div>
  );
}
