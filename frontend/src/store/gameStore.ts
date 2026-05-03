import { create } from 'zustand';
import type { BattleState, HeroState, Move, Monster, RunConfig, Stats } from '../api/types';

export type Scene = 'menu' | 'map' | 'battle' | 'postBattle' | 'moveManagement';

export interface RunState {
  level: number;
  xp: number;
  stats: Stats;
  encounterIndex: number;          // next encounter to attempt
  learnedMoveIds: string[];
  equippedMoveIds: string[];
  completed: boolean;
}

export interface PostBattleInfo {
  victory: boolean;
  encounterIndex: number;
  xpAwarded: number;
  learnedMoveId: string | null;
  leveledUp: boolean;
  newLevel?: number;
  statGains?: Stats;
}

interface GameStore {
  scene: Scene;
  config: RunConfig | null;
  run: RunState | null;
  battle: BattleState | null;
  postBattle: PostBattleInfo | null;
  showMoveManagement: boolean;
  currentEncounter: number | null;
  loading: boolean;
  error: string | null;

  setScene: (s: Scene) => void;
  setConfig: (c: RunConfig) => void;
  startNewRun: (c: RunConfig) => void;
  setBattle: (b: BattleState | null) => void;
  setPostBattle: (p: PostBattleInfo | null) => void;
  setEquipped: (ids: string[]) => void;
  toggleMoveManagement: (open: boolean) => void;
  setCurrentEncounter: (idx: number | null) => void;
  setLoading: (b: boolean) => void;
  setError: (e: string | null) => void;
  applyBattleResult: (info: PostBattleInfo) => void;
  resetRun: () => void;

  // selectors
  moveById: (id: string) => Move | undefined;
  monsterById: (id: string) => Monster | undefined;
}

export const useGameStore = create<GameStore>((set, get) => ({
  scene: 'menu',
  config: null,
  run: null,
  battle: null,
  postBattle: null,
  showMoveManagement: false,
  currentEncounter: null,
  loading: false,
  error: null,

  setScene: (s) => set({ scene: s }),
  setConfig: (c) => set({ config: c }),
  startNewRun: (c) => set({
    config: c,
    run: {
      level: 1,
      xp: 0,
      stats: { ...c.hero.baseStats },
      encounterIndex: 0,
      learnedMoveIds: [...c.hero.defaultMoveIds],
      equippedMoveIds: [...c.hero.defaultMoveIds],
      completed: false,
    },
    currentEncounter: 0,
    scene: 'map',
    error: null,
  }),
  setBattle: (b) => set({ battle: b }),
  setPostBattle: (p) => set({ postBattle: p }),
  setEquipped: (ids) => {
    const run = get().run;
    if (!run) return;
    set({ run: { ...run, equippedMoveIds: ids } });
  },
  toggleMoveManagement: (open) => set({ showMoveManagement: open }),
  setCurrentEncounter: (idx) => set({ currentEncounter: idx }),
  setLoading: (b) => set({ loading: b }),
  setError: (e) => set({ error: e }),
  applyBattleResult: (info) => {
    const run = get().run;
    const config = get().config;
    if (!run || !config) return;
    if (!info.victory) {
      set({ postBattle: info, scene: 'postBattle' });
      return;
    }
    // award XP, possibly level up, add learned move (allowing duplicates), advance encounter
    let xp = run.xp + info.xpAwarded;
    let level = run.level;
    let stats = { ...run.stats };
    let leveledUp = false;
    let newLevel: number | undefined;
    const statGains: Stats = { health: 0, attack: 0, defense: 0, magic: 0 };
    while (true) {
      const curEntry = config.levelCurve.find(e => e.level === level);
      if (!curEntry || xp < curEntry.xpToNext) break;
      xp -= curEntry.xpToNext;
      level += 1;
      const nextEntry = config.levelCurve.find(e => e.level === level);
      if (nextEntry) {
        stats = {
          health: stats.health + nextEntry.statIncrease.health,
          attack: stats.attack + nextEntry.statIncrease.attack,
          defense: stats.defense + nextEntry.statIncrease.defense,
          magic: stats.magic + nextEntry.statIncrease.magic,
        };
        statGains.health += nextEntry.statIncrease.health;
        statGains.attack += nextEntry.statIncrease.attack;
        statGains.defense += nextEntry.statIncrease.defense;
        statGains.magic += nextEntry.statIncrease.magic;
      }
      leveledUp = true;
      newLevel = level;
    }
    const learned = info.learnedMoveId ? [...run.learnedMoveIds, info.learnedMoveId] : run.learnedMoveIds;
    // advance only if the just-fought encounter was the frontier
    const frontier = run.encounterIndex;
    const isFrontierWin = info.encounterIndex === frontier;
    const nextEncounter = isFrontierWin ? Math.min(frontier + 1, config.encounters.length) : frontier;
    set({
      run: {
        ...run,
        level,
        xp,
        stats,
        learnedMoveIds: learned,
        encounterIndex: nextEncounter,
        completed: nextEncounter >= config.encounters.length,
      },
      postBattle: { ...info, leveledUp, newLevel, statGains: leveledUp ? statGains : undefined },
      scene: 'postBattle',
    });
  },
  resetRun: () => set({ run: null, battle: null, postBattle: null, currentEncounter: null, scene: 'menu' }),

  moveById: (id) => get().config?.moves.find(m => m.id === id),
  monsterById: (id) => get().config?.encounters.find(m => m.id === id),
}));

// Export HeroState builder helper for use in Battle scene
export function buildHeroState(run: RunState, config: { hero: { id: string; name: string } }): HeroState {
  return {
    id: config.hero.id,
    level: run.level,
    stats: run.stats,
    equippedMoveIds: run.equippedMoveIds,
  };
}
