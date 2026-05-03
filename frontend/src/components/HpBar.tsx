interface Props { current: number; max: number; }

export function HpBar({ current, max }: Props) {
  const pct = max === 0 ? 0 : Math.max(0, Math.min(100, (current / max) * 100));
  const color = pct > 50 ? 'bg-emerald-500' : pct > 25 ? 'bg-amber-500' : 'bg-red-500';
  return (
    <div className="w-full">
      <div className="flex justify-between text-xs text-slate-300 mb-1">
        <span>HP</span><span>{current} / {max}</span>
      </div>
      <div className="w-full h-3 bg-slate-700 rounded overflow-hidden">
        <div className={`h-full ${color} transition-all duration-500`} style={{ width: `${pct}%` }} />
      </div>
    </div>
  );
}
