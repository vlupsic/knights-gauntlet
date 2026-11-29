# Knight's Gauntlet

A turn-based RPG built as a full-stack game-dev challenge. The Knight fights through a 5-monster gauntlet; combat is server-authoritative, the moveset is config-driven, and the whole thing ships as one fat JAR.

## Quick run (already-built JAR)

```bash
java -jar backend/target/knights-gauntlet.jar
# Open http://localhost:8080
```

Binds to `0.0.0.0:8080` so it works behind tunnels/reverse proxies without further config.

## Build from source

Prereqs: JDK 21, Node 18+, npm, bash.

```bash
./build.sh
```

The script runs `npm install` and `npm run build` in `frontend/`, copies the Vite output into `backend/src/main/resources/static/`, then runs `./mvnw clean package`. Final JAR lands at `backend/target/knights-gauntlet.jar`.

## Dev mode (two processes, hot reload on the frontend)

```bash
# terminal 1 — backend on :8080
cd backend && ./mvnw spring-boot:run

# terminal 2 — frontend on :5173 (Vite proxies /api → :8080)
cd frontend && npm install && npm run dev
# Open http://localhost:5173
```

## Configuration

All game data — hero, moves, monsters, level curve, balance multipliers, encounter order — lives in **`backend/src/main/resources/game-config.yml`**. Edit the file and restart the server (or rebuild the JAR) to apply balance changes. New moves can be added by config alone as long as they compose from the existing effect kinds: `damage`, `heal`, `buff`, `debuff`, `drain`, `selfDamage`. Only a genuinely novel mechanic would require code.

Server config (port, log level) lives in `backend/src/main/resources/application.properties` and can be overridden via environment variables (`SERVER_PORT`, etc.) or JVM args (`--server.port=…`).

## Architecture

**Backend (Java 21, Spring Boot 3, Maven wrapper):** A typed YAML config is loaded once at startup into immutable records (`GameConfig`, `MoveDef`, `EffectDef` sealed hierarchy). `BattleService` holds active battles in an in-memory map keyed by UUID. The hero submits moves via `POST /api/battles/{id}/player-move`; the server resolves them. The required `GET /api/battles/{id}/next-move` is idempotent — the server picks AND resolves the monster's move (via a pluggable `MonsterAi` interface, currently `SituationalAi`), caches the result per turn, and returns the same payload on repeat reads within the same turn. **Frontend (React 18 / TypeScript / Vite / Tailwind / Zustand):** A scene state machine (`MainMenu → RunMap → Battle → PostBattle`, with a `MoveManagement` modal) controlled by one Zustand store. Run progression (level, XP, learned moves, equipped moves) lives client-side; all combat resolution is server-authoritative. The production build bakes the Vite output directly into the JAR's classpath so everything runs on one port.

## API

All endpoints live under `http://localhost:8080/api/`.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/run/config` | Full game config: hero, all moves, all monsters, level curve |
| POST | `/api/battles` | Start a new battle; returns `battleId` and initial state |
| POST | `/api/battles/{id}/player-move` | Hero plays a move; returns updated battle state |
| GET | `/api/battles/{id}/next-move` | Monster picks and resolves its move (idempotent per turn) |
| POST | `/api/battles/{id}/end` | Finalize a finished battle; returns XP reward |

Errors are JSON: `{"code":"BATTLE_NOT_FOUND","message":"…"}` with appropriate HTTP status codes (400 for invalid input, 404 for missing battle).

### curl examples

```bash
# Run config — call once at the start of a run
curl -s http://localhost:8080/api/run/config | jq .

# Start a battle
curl -s -X POST http://localhost:8080/api/battles \
  -H 'Content-Type: application/json' \
  -d '{"encounterIndex":0,"hero":{"id":"knight","level":1,
        "stats":{"health":50,"attack":10,"defense":8,"magic":8},
        "equippedMoveIds":["slash","shield_up","battle_cry","second_wind"]}}'

# Substitute the returned battleId:
ID=<battleId>

# Hero plays a move
curl -s -X POST http://localhost:8080/api/battles/$ID/player-move \
  -H 'Content-Type: application/json' -d '{"moveId":"slash"}'

# Monster's response (safe to call multiple times — same result within a turn)
curl -s http://localhost:8080/api/battles/$ID/next-move

# Finalize when battle phase is FINISHED
curl -s -X POST http://localhost:8080/api/battles/$ID/end
```

## Implemented bonuses

1. **Move tooltips** — hovering a move button shows its description and effect summary.
2. **Battle log** — a running, color-coded list of every action both sides take is shown during combat and persists until the next battle starts.
3. **Situational monster AI** — heals when HP is low, buffs when no buff is active, exploits a debuffed hero with heavier attacks, otherwise picks a high-damage option with some variance. Implemented as `SituationalAi`, swappable via the `MonsterAi` interface.

## Tests

```bash
cd backend && ./mvnw test
```

25 tests covering damage formulas (`DamageCalculatorTest`), modifier system (`ModifierEngineTest`), combat resolver (`CombatResolverTest`), AI heuristics (`SituationalAiTest`), service-layer logic (`BattleServiceTest`), and REST round-trips (`BattleControllerIT`).

## Project layout

```
backend/                 Spring Boot app (game logic, REST API, fat JAR packaging)
  src/main/java/
    com/vlupsic/gauntlet/
      config/            GameConfig, MoveDef, EffectDef, MonsterDef, HeroDef, …
      domain/            BattleState, Combatant, Modifier, BattleEvent, …
      combat/            CombatResolver, DamageCalculator, ModifierEngine
      ai/                MonsterAi interface, RandomAi, SituationalAi
      battle/            BattleSession, BattleService, BattleController
      run/               RunController, ProgressionService
      api/               ApiTypes, ErrorResponse
      error/             GameException hierarchy, GlobalExceptionHandler
  src/main/resources/
    game-config.yml      All tunable game data
    application.properties
    static/              (generated — frontend dist copied here by build.sh)
  src/test/java/         25 unit + integration tests

frontend/                Vite + React 18 + TypeScript + Tailwind + Zustand
  src/
    scenes/              MainMenu, RunMap, Battle, PostBattle, MoveManagement
    components/          HpBar, CombatantCard, MoveButton, ModifierBadge, BattleLog, MoveTooltip
    store/               gameStore.ts (Zustand — run + battle state)
    api/                 client.ts (typed fetch wrappers), types.ts

build.sh                 One-shot production build (frontend → JAR)
```

## Art

The character portraits in `frontend/public/monsters/` are original pixel art drawn in code. `tools/generate_portraits.py` defines each sprite as a 24×24 grid and renders it at 9× scale:

```bash
python tools/generate_portraits.py   # requires Pillow; writes to frontend/public/monsters/
```
