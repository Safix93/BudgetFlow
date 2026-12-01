#!/usr/bin/env bash
# Compilation de contrôle + tests. Rapport publié sur la branche « ci-logs » (build-report.md).
set -u
cd "$(dirname "$0")/.."
source scripts/ci-common.sh

LOG=build.log
{
  install_android_sdk || echo "ERROR: installation du SDK Android impossible"
  echo "== Gradle"
  chmod +x gradlew
  ./gradlew assembleDebug testDebugUnitTest --console=plain --stacktrace
} > "$LOG" 2>&1
CODE=$?

tail -40 "$LOG"
write_report "Rapport de compilation" "$LOG" "$CODE" build-report.md
[ -n "${GITHUB_STEP_SUMMARY:-}" ] && cat build-report.md >> "$GITHUB_STEP_SUMMARY"
publish_report build-report.md
exit "$CODE"
