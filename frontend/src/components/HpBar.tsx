import { useEffect, useRef, useState } from 'react';

interface Props { current: number; max: number; }

interface Delta { id: number; value: number; }

let nextDeltaId = 0;

export function HpBar({ current, max }: Props) {
  const pct = max === 0 ? 0 : Math.max(0, Math.min(100, (current / max) * 100));
  const color = pct > 50 ? 'bg-emerald-500' : pct > 25 ? 'bg-amber-500' : 'bg-red-500';

  const prevRef = useRef(current);
  const [deltas, setDeltas] = useState<Delta[]>([]);
  const [hitFlash, setHitFlash] = useState(false);

  useEffect(() => {
    const change = current - prevRef.current;
    if (change !== 0) {
      const id = ++nextDeltaId;
      setDeltas(d => [...d, { id, value: change }]);
      if (change < 0) {
        setHitFlash(true);
        const f = setTimeout(() => setHitFlash(false), 220);
        const r = setTimeout(() => setDeltas(d => d.filter(x => x.id !== id)), 1100);
        prevRef.current = current;
        return () => { clearTimeout(f); clearTimeout(r); };
      } else {
        const r = setTimeout(() => setDeltas(d => d.filter(x => x.id !== id)), 1100);
        prevRef.current = current;
        return () => clearTimeout(r);
      }
    }
  }, [current]);

  return (
    <div className="w-full relative">
      <div className="flex justify-between text-xs text-slate-300 mb-1">
        <span>HP</span><span>{current} / {max}</span>
      </div>
      <div className={[
        'w-full h-3 bg-slate-700 rounded overflow-hidden transition-shadow duration-200',
        hitFlash ? 'ring-2 ring-rose-400/80 shadow-[0_0_12px_2px_rgba(244,63,94,0.6)]' : '',
      ].join(' ')}>
        <div className={`h-full ${color} transition-all duration-500`} style={{ width: `${pct}%` }} />
      </div>
      {deltas.map(d => (
        <span
          key={d.id}
          className={[
            'absolute right-2 -top-1 text-base font-extrabold pointer-events-none animate-hp-rise',
            d.value < 0 ? 'text-rose-400 drop-shadow-[0_0_4px_rgba(244,63,94,0.8)]'
                        : 'text-emerald-300 drop-shadow-[0_0_4px_rgba(16,185,129,0.8)]',
          ].join(' ')}
        >
          {d.value > 0 ? `+${d.value}` : d.value}
        </span>
      ))}
    </div>
  );
}
