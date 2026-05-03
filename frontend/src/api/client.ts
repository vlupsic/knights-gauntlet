import type {
  RunConfig, HeroState, StartBattleResponse, PlayerMoveResponse,
  NextMoveResponse, EndBattleResponse,
} from './types';

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const res = await fetch(path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!res.ok) {
    let errMsg = `HTTP ${res.status}`;
    try {
      const data = await res.json();
      if (data && typeof data === 'object' && 'message' in data) errMsg = String(data.message);
    } catch { /* ignore */ }
    throw new Error(errMsg);
  }
  return res.json() as Promise<T>;
}

export const api = {
  getRunConfig: () => request<RunConfig>('GET', '/api/run/config'),
  startBattle: (encounterIndex: number, hero: HeroState) =>
    request<StartBattleResponse>('POST', '/api/battles', { encounterIndex, hero }),
  playerMove: (battleId: string, moveId: string) =>
    request<PlayerMoveResponse>('POST', `/api/battles/${battleId}/player-move`, { moveId }),
  nextMonsterMove: (battleId: string) =>
    request<NextMoveResponse>('GET', `/api/battles/${battleId}/next-move`),
  endBattle: (battleId: string) =>
    request<EndBattleResponse>('POST', `/api/battles/${battleId}/end`, {}),
};
