#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

echo "==> [1/4] Installing frontend deps..."
(cd frontend && npm install --no-audit --no-fund)

echo "==> [2/4] Building frontend (Vite production)..."
(cd frontend && npm run build)

echo "==> [3/4] Copying frontend bundle into backend static dir..."
STATIC_DIR="$ROOT/backend/src/main/resources/static"
rm -rf "$STATIC_DIR"
mkdir -p "$STATIC_DIR"
cp -R "$ROOT/frontend/dist/." "$STATIC_DIR/"

echo "==> [4/4] Packaging backend JAR..."
(cd backend && ./mvnw -q clean package)

JAR_PATH="$(ls -1 "$ROOT/backend/target/"*.jar 2>/dev/null | grep -v sources | grep -v javadoc | head -n1)"
echo
echo "Build complete."
echo "  JAR: $JAR_PATH"
echo "  Run: java -jar \"$JAR_PATH\""
