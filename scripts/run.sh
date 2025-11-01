#!/usr/bin/env bash
set -euo pipefail

# Contextual project run helper
# Usage:
#   scripts/run.sh [build|install|clean|test] [extra gradle args]

ROOT="$(cd "$(dirname "$0")"/.. && pwd)"
cd "$ROOT"

CMD="${1:-build}"
shift || true
EXTRA="$*"

LOG_DIR="$ROOT/build_logs"
mkdir -p "$LOG_DIR"
TS="$(date +'%Y%m%d-%H%M%S')"
LOG_FILE="$LOG_DIR/${CMD}-${TS}.log"

run() {
  echo "[info] Running: $*"
  echo "[info] Log: $LOG_FILE"
  "$@" | tee "$LOG_FILE"
}

case "$CMD" in
  build)
    run ./gradlew assembleDebug --warning-mode all $EXTRA
    ;;
  install)
    run ./gradlew installDebug --warning-mode all $EXTRA
    ;;
  clean)
    run ./gradlew clean $EXTRA
    ;;
  test)
    run ./gradlew test --warning-mode all $EXTRA
    ;;
  *)
    echo "Usage: $(basename "$0") [build|install|clean|test] [extra gradle args]"
    exit 1
    ;;
esac