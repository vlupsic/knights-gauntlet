export type StatType = 'HEALTH' | 'ATTACK' | 'DEFENSE' | 'MAGIC';
export type MoveType = 'PHYSICAL' | 'MAGIC';

export interface Stats { health: number; attack: number; defense: number; magic: number; }

export type EffectKind = 'damage' | 'heal' | 'buff' | 'debuff' | 'drain' | 'selfDamage';

export interface Effect {
  kind: EffectKind;
  base?: number;
  stat?: StatType;
  duration?: number;
}

export interface Move {
  id: string;
  name: string;
  type: MoveType;
  description: string;
  effects: Effect[];
}

export interface Monster {
  id: string;
  name: string;
  stats: Stats;
  moveIds: string[];
}

export interface HeroBase {
  id: string;
  name: string;
  baseStats: Stats;
  defaultMoveIds: string[];
  equippedSlots: number;
}

export interface LevelCurveEntry {
  level: number;
  xpToNext: number;
  statIncrease: Stats;
}

export interface RunConfig {
  hero: HeroBase;
  moves: Move[];
  encounters: Monster[];
  levelCurve: LevelCurveEntry[];
  xpRewards: number[];
  balance: { buffMultiplier: number; debuffMultiplier: number; minDamage: number; };
}

export interface ActiveModifier { stat: StatType; multiplier: number; remainingTurns: number; }

export interface CombatantDto {
  id: string;
  name: string;
  currentHp: number;
  maxHp: number;
  modifiers: ActiveModifier[];
}

export type BattleEventKind =
  | 'MOVE_PLAYED' | 'DAMAGE' | 'HEAL' | 'SELF_DAMAGE'
  | 'BUFF_APPLIED' | 'DEBUFF_APPLIED' | 'MODIFIER_EXPIRED' | 'BATTLE_END';

export interface BattleEvent {
  actor: 'HERO' | 'MONSTER';
  kind: BattleEventKind;
  moveId: string | null;
  stat: StatType | null;
  amount: number | null;
  duration: number | null;
  message: string;
}

export type BattlePhase = 'HERO_TURN' | 'MONSTER_TURN' | 'FINISHED';

export interface BattleState {
  battleId: string;
  encounterIndex: number;
  turn: number;
  phase: BattlePhase;
  winner: 'HERO' | 'MONSTER' | null;
  hero: CombatantDto;
  monster: CombatantDto;
  heroEquippedMoves: string[];
  recentEvents: BattleEvent[];
  log: BattleEvent[];
}

export interface HeroState {
  id: string;
  level: number;
  stats: Stats;
  equippedMoveIds: string[];
}

export interface StartBattleResponse { state: BattleState; }
export interface PlayerMoveResponse { state: BattleState; }
export interface NextMoveResponse { moveId: string | null; state: BattleState; }
export interface EndBattleResponse { victory: boolean; xpAwarded: number; learnedMoveId: string | null; }
