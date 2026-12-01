#!/usr/bin/env bash
# Génère les images du README (et le Gradle Wrapper s'il manque), puis les enregistre sur main.
set -eu
cd "$(dirname "$0")/.."

sudo apt-get update -q > /dev/null
sudo apt-get install -yq fonts-inter fonts-noto-color-emoji > /dev/null
pip install --quiet pillow

python3 docs/generate_assets.py
python3 - <<'PY'
from PIL import Image
import glob
for p in glob.glob("docs/screenshots/phone_*.png"):
    Image.open(p).convert("RGB").resize((540, 960), Image.LANCZOS).save(p, optimize=True)
PY

if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
  (mkdir -p /tmp/wr && cd /tmp/wr && touch settings.gradle && gradle wrapper --gradle-version 8.13 --no-validate-url -q)
  cp /tmp/wr/gradlew /tmp/wr/gradlew.bat .
  mkdir -p gradle/wrapper && cp /tmp/wr/gradle/wrapper/gradle-wrapper.jar gradle/wrapper/
fi

git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add docs gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar
if git diff --cached --quiet; then echo "Rien à enregistrer"; exit 0; fi
git commit -qm "Images du README et Gradle Wrapper (générés automatiquement)"
git pull --rebase -q origin main
git push -q
