#!/usr/bin/env bash
# Fonctions partagées par les scripts d'intégration continue.

# Installe la plateforme Android 36 avec le sdkmanager préinstallé sur les machines GitHub.
install_android_sdk() {
  local sdkm=""
  for c in "${ANDROID_HOME:-}/cmdline-tools/latest/bin/sdkmanager" \
           "${ANDROID_SDK_ROOT:-}/cmdline-tools/latest/bin/sdkmanager" \
           "$(command -v sdkmanager || true)"; do
    if [ -n "$c" ] && [ -x "$c" ]; then sdkm="$c"; break; fi
  done
  echo "== SDK Android (sdkmanager : ${sdkm:-introuvable}, ANDROID_HOME=${ANDROID_HOME:-})"
  [ -n "$sdkm" ] || return 1
  yes | "$sdkm" --licenses > /dev/null 2>&1 || true
  "$sdkm" --install "platforms;android-36" "build-tools;36.0.0" 2>&1 | grep -v "^\[" | tail -5
}

# Publie un rapport Markdown sur la branche « ci-logs » (lisible sans connexion GitHub).
publish_report() {
  local file name wt
  file="$(realpath "$1")"; name="$(basename "$file")"; wt="$(mktemp -d)"
  (
    cd "${GITHUB_WORKSPACE:-$PWD}"
    git config user.name "github-actions[bot]"
    git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
    if git fetch -q origin ci-logs 2>/dev/null; then
      git worktree add -q --detach "$wt" FETCH_HEAD
    else
      git worktree add -q --detach "$wt" HEAD
      git -C "$wt" checkout -q --orphan ci-logs-tmp
      git -C "$wt" rm -rqf . > /dev/null 2>&1 || true
    fi
    cp "$file" "$wt/$name"
    git -C "$wt" add "$name"
    git -C "$wt" commit -qm "Rapport ${GITHUB_SHA:-}" || true
    git -C "$wt" push -qf origin HEAD:ci-logs || echo "Impossible de publier le rapport"
    git worktree remove --force "$wt" || true
  )
}

# Construit un rapport à partir d'un journal.
write_report() {
  local title="$1" log="$2" code="$3" out="$4"
  local ws="${GITHUB_WORKSPACE:-$PWD}"
  {
    echo "# $title"
    echo
    echo "- Commit : ${GITHUB_SHA:-?}"
    echo "- Date : $(date -u +%Y-%m-%dT%H:%M:%SZ)"
    if [ "$code" = "0" ]; then echo "- Résultat : SUCCÈS"; else echo "- Résultat : ÉCHEC (code $code)"; fi
    echo
    echo "## Erreurs Kotlin / ressources"
    echo '```'
    grep -E "^e: |error: |ERROR:|AAPT: error|Unresolved reference" "$log" | sed "s#file://$ws/##; s#$ws/##g" | head -150
    echo '```'
    echo
    echo "## Tests"
    echo '```'
    grep -E "Test.*(FAILED|PASSED)|tests completed|AssertionError|Expected|but was" "$log" | head -60
    echo '```'
    echo
    echo "## Ce qui a échoué"
    echo '```'
    grep -A 25 "What went wrong" "$log" | sed "s#$ws/##g" | head -80
    echo '```'
    echo
    echo "## Début du journal"
    echo '```'
    head -40 "$log" | sed "s#$ws/##g"
    echo '```'
    echo
    echo "## Fin du journal"
    echo '```'
    tail -80 "$log" | sed "s#$ws/##g"
    echo '```'
  } > "$out"
}
