import type { CombatantDto } from '../api/types';
import { HpBar } from './HpBar';
import { ModifierBadge } from './ModifierBadge';

interface Props {
  data: CombatantDto;
  side: 'hero' | 'monster';
  isActive: boolean;
}

export function CombatantCard({ data, side, isActive }: Props) {
  const portraitSrc = `/monsters/${data.id}.png`;
  return (
    <div className={[
      'rounded-xl border-2 bg-slate-800 p-4 flex flex-col gap-3 w-72',
      isActive ? 'border-amber-400 shadow-lg shadow-amber-500/30' : 'border-slate-700',
    ].join(' ')}>
      <div className="flex items-center justify-between">
        <div className="font-bold text-lg">{data.name}</div>
        <div className="text-xs text-slate-400 uppercase">{side}</div>
      </div>
      <div className={[
        'h-40 rounded flex items-center justify-center overflow-hidden',
        side === 'hero' ? 'bg-gradient-to-br from-blue-900/60 to-slate-900' : 'bg-gradient-to-br from-rose-900/60 to-slate-900',
      ].join(' ')}>
        <img
          src={portraitSrc}
          alt={data.name}
          className="h-full w-auto"
          style={{ imageRendering: 'pixelated' }}
          onError={(e) => { (e.currentTarget as HTMLImageElement).style.display = 'none'; }}
        />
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
