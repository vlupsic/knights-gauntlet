import type { Move } from '../api/types';
import { MoveTooltip } from './MoveTooltip';

interface Props {
  move: Move;
  onClick: () => void;
  disabled: boolean;
}

export function MoveButton({ move, onClick, disabled }: Props) {
  const typeColor = move.type === 'PHYSICAL' ? 'border-orange-500/60' : 'border-violet-500/60';
  return (
    <div className="group relative">
      <button
        onClick={onClick}
        disabled={disabled}
        className={[
          'w-full bg-slate-800 border-2 px-3 py-2 rounded text-left transition',
          'hover:bg-slate-700 disabled:opacity-50 disabled:cursor-not-allowed',
          typeColor,
        ].join(' ')}
      >
        <div className="font-semibold">{move.name}</div>
        <div className="text-xs text-slate-400 capitalize">{move.type.toLowerCase()}</div>
      </button>
      <MoveTooltip move={move} />
    </div>
  );
}
