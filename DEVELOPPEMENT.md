# BudgetFlow : notes de développement

## Publier une version

**Releases › Draft a new release** → *Choose a tag* : tapez `v1.0.0` (puis `v1.0.1`, `v1.1.0`…) → *Create new tag* → décrivez les nouveautés → **Publish release**.

En 5 minutes environ, GitHub construit l'APK signé et l'ajoute à la Release (suivi dans l'onglet **Actions**).
Le lien `releases/latest/download/budgetflow.apk` pointe toujours vers la dernière version.
Le rapport de chaque construction est publié sur la branche `ci-logs`.

## Clé de signature

La signature utilise 4 secrets (Settings › Secrets and variables › Actions) :
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

⚠️ Conservez `budgetflow.jks` et son mot de passe en lieu sûr. Sans eux, impossible de publier une mise à jour installable par-dessus l'ancienne version. Ne les mettez jamais dans le dépôt (exclus par `.gitignore`).

## Automatisation

- `.github/workflows/build.yml` : déclencheurs uniquement.
- `scripts/ci-check.sh` : compilation de contrôle et tests à chaque envoi sur `main`.
- `scripts/ci-release.sh` : APK signé pour chaque Release.
- `scripts/ci-assets.sh` : images du README (`docs/generate_assets.py`) et Gradle Wrapper.

## Développer en local

Ouvrez le dossier dans Android Studio (JDK 17). Tests : `./gradlew test`.

```
app/src/main/java/com/budgetflow/app/
├── data/            Room (dépenses), DataStore (réglages), catégories
├── domain/          Statistiques, prévisions, habitudes, conseils
├── notifications/   Alertes 50 / 75 / 100 %
├── export/          PDF et Excel
└── ui/              Écrans Compose, graphiques, thème
```

Kotlin · Jetpack Compose · Material Design 3 · Room · aucune dépendance tierce hors AndroidX.
