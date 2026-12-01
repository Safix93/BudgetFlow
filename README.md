<p align="center"><img src="docs/icon_512.png" width="112" alt="Icône BudgetFlow"></p>

<h1 align="center">BudgetFlow</h1>
<p align="center"><b>Suivez vos dépenses et tenez votre budget mensuel.</b><br>
100 % gratuit · sans publicité · sans compte · aucune donnée envoyée sur Internet</p>

<p align="center">
  <a href="https://github.com/Safix93/BudgetFlow/releases/latest/download/budgetflow.apk"><b>⬇ Télécharger l'APK (dernière version)</b></a>
  &nbsp;·&nbsp; <a href="https://github.com/Safix93/BudgetFlow/releases">Toutes les versions</a>
</p>

<p align="center">
  <img src="docs/screenshots/phone_1_accueil.png" width="200" alt="Accueil">
  <img src="docs/screenshots/phone_2_ajout.png" width="200" alt="Ajout d'une dépense">
  <img src="docs/screenshots/phone_3_stats.png" width="200" alt="Statistiques">
  <img src="docs/screenshots/phone_4_analyse.png" width="200" alt="Analyse intelligente">
</p>

## Fonctionnalités

- **Accueil :** solde mensuel restant, dépenses du mois, budget total, nombre de transactions, prévision de fin de mois
- **Ajout rapide :** montant, catégorie, date, description, avec vérification de chaque champ
- **8 catégories :** 🍔 Alimentation · 🚗 Transport · 🏠 Logement · 🎮 Loisirs · 🛒 Shopping · ❤️ Santé · 🎓 Éducation · 📦 Autres
- **Historique :** dépenses groupées par mois, recherche instantanée, modification et suppression avec annulation
- **Statistiques interactives :** camembert par catégorie, évolution sur 6 mois, comparaison avec le mois précédent
- **Analyse intelligente :** prévision de fin de mois, habitudes de dépense, conseils d'économie, catégories les plus coûteuses
- **Alertes budget :** notification à 50 %, 75 % et 100 % du budget
- **Export :** PDF et Excel (.xlsx)
- **Confort :** mode clair, sombre ou automatique ; smartphones et tablettes (Android 8.0 et plus)

## Confidentialité

BudgetFlow **ne demande pas l'accès à Internet** : l'application ne peut techniquement rien envoyer.
Vos dépenses sont stockées uniquement sur votre téléphone. Pas de compte, pas de publicité, pas de traceur.
Seule permission demandée : les notifications, pour les alertes budget (facultatif).

## Installer l'APK

1. Sur votre téléphone Android, touchez le lien **Télécharger l'APK** ci-dessus.
2. Ouvrez le fichier téléchargé. Android demande d'autoriser votre navigateur à installer des applications : acceptez.
3. Touchez **Installer**.

**Mise à jour :** téléchargez la nouvelle version et installez-la par-dessus. Vos données sont conservées.

**Vérifier le fichier (facultatif) :** chaque version publie `budgetflow.apk.sha256`, l'empreinte du fichier à comparer avec celle de votre téléchargement.

---

## Pour le développeur : publier une version

Tout se fait sur GitHub, sans installer Android Studio.

### 1. Une seule fois : la clé de signature

Créez votre clé (Java requis) :

```
keytool -genkeypair -v -keystore budgetflow.jks -keyalg RSA -keysize 2048 -validity 10000 -alias budgetflow
```

⚠️ **Conservez `budgetflow.jks` et ses mots de passe en lieu sûr.** Sans eux, impossible de publier une mise à jour installable par-dessus l'ancienne version.
Ne mettez **jamais** ce fichier dans le dépôt (il est exclu par `.gitignore`).

Convertissez-la en texte :
- Mac / Linux : `base64 -i budgetflow.jks` (Linux : `base64 -w0 budgetflow.jks`)
- Windows (PowerShell) : `[Convert]::ToBase64String([IO.File]::ReadAllBytes("budgetflow.jks"))`

Puis dans **Settings › Secrets and variables › Actions › New repository secret**, ajoutez :

| Secret | Valeur |
|---|---|
| `KEYSTORE_BASE64` | le texte obtenu ci-dessus |
| `KEYSTORE_PASSWORD` | le mot de passe du keystore |
| `KEY_ALIAS` | `budgetflow` |
| `KEY_PASSWORD` | le mot de passe de la clé |

### 2. À chaque version

**Releases › Draft a new release** → *Choose a tag* : tapez `v1.0.0` (puis `v1.0.1`, `v1.1.0`…) → *Create new tag* → décrivez les nouveautés → **Publish release**.

En 5 minutes environ, GitHub construit l'APK signé et l'ajoute à la Release (suivi dans l'onglet **Actions**).
Le lien `releases/latest/download/budgetflow.apk` pointe toujours vers la dernière version.

Pour tester sans publier : **Actions › Construire l'APK › Run workflow** (l'APK apparaît dans *Artifacts* en bas de la page).

### Développer en local (facultatif)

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
