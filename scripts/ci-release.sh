#!/usr/bin/env bash
# Construit l'APK signé d'une Release. Variables attendues :
#   TAG (ex. v1.0.0), RUN_NUMBER, KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD
set -u
cd "$(dirname "$0")/.."
source scripts/ci-common.sh

if [ -z "${KEYSTORE_BASE64:-}" ]; then
  echo "::error::Secret KEYSTORE_BASE64 manquant. Ajoutez les 4 secrets de signature (voir README)."
  exit 1
fi

# Tag « v1.2.3 » ou « V1.2.3 » → version 1.2.3 ; tout autre tag → version 1.0.<numéro d'exécution>
if [[ "$TAG" =~ ^[vV]?([0-9]+(\.[0-9]+)*)$ ]]; then
  export VERSION_NAME="${BASH_REMATCH[1]}"
else
  export VERSION_NAME="1.0.${RUN_NUMBER}"
fi
export VERSION_CODE="${RUN_NUMBER}"
trap 'rm -f app/release.jks keystore.properties' EXIT

echo "$KEYSTORE_BASE64" | tr -d ' \r\n' | base64 -d > app/release.jks
cat > keystore.properties <<PROPS
storeFile=release.jks
storePassword=${KEYSTORE_PASSWORD}
keyAlias=${KEY_ALIAS}
keyPassword=${KEY_PASSWORD}
PROPS

LOG=release.log
{
  install_android_sdk || echo "ERROR: installation du SDK Android impossible"
  echo "== Gradle (version $VERSION_NAME, code $VERSION_CODE)"
  chmod +x gradlew
  ./gradlew assembleRelease --console=plain --stacktrace
} > "$LOG" 2>&1
CODE=$?

if [ "$CODE" = "0" ]; then
  cp app/build/outputs/apk/release/app-release.apk budgetflow.apk
  sha256sum budgetflow.apk > budgetflow.apk.sha256
  cat budgetflow.apk.sha256
fi
tail -40 "$LOG"
write_report "Rapport de publication $TAG" "$LOG" "$CODE" release-report.md
publish_report release-report.md
exit "$CODE"
