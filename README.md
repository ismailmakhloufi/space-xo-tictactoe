# Space X/O TicTacToe — Application Android

Application Android de **jeux à plusieurs modes** construite autour d'un
**morpion spatial (X/O)**, avec quiz, bingo géographique et suivi de statistiques.

Développée en **Java**, package `com.example.myapplication`.

## Modes de jeu

| Écran | Description |
|---|---|
| **Morpion (GameActivity)** | Le jeu classique X/O : partie **contre le robot** (avec choix de difficulté via `DifficulteActivity`) ou **contre un ami** (saisie des deux pseudos) |
| **Mode Bombe (BombeActivity)** | Variante du morpion où certaines cases sont des **bombes** (stockées sous forme `"i,j"`) : gagner demande de contourner les pièges |
| **Geo Bingo (GeoBingoActivity + GeoMap)** | Le mini-jeu le plus conséquent (800+ lignes) : **bingo géographique** s'appuyant sur une carte (`GeoMap`) |
| **Quiz (SelectionQuizActivity + QuizGameActivity)** | Sélection puis passage d'un **quiz** de questions |
| **Statistiques (StatsActivity + GameStatsManager)** | Tableau de bord des performances : stats par **joueur** et par **duel**, persistées en `SharedPreferences` |

## Aide intégrée

- `MainActivity` affiche une **dialogue d'aide au premier lancement** (marqueur `first_launch`).
- Bouton d'aide accessible à tout moment depuis l'écran d'accueil.

## Technique

- **Langage** : Java (compatibilité Java 11)
- **Android** : `compileSdk 36`, `minSdk 24` (Android 7.0) — compatible avec ~99 % des appareils
- **UI** : AndroidX, AppCompat, Material Components, ConstraintLayout
- **Persistance locale** : `SharedPreferences` (`app_prefs`, stats des parties)
- **Contenus de jeu** : banques de questions en JSON dans `src/main/assets/`
  (`culture.json`, `math.json`, `tunisie.json`) pour le quiz et le bingo géo
- **Tests** : JUnit + Espresso (androidTest)

## Structure du dépôt

```
(ce dépôt)
├── README.md
├── .gitignore
└── app/                    # module application Gradle
    ├── app-debug.apk       # APK debug compilé (à installer tel quel)
    ├── build.gradle.kts    # configuration du module
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml              # 9 activités déclarées
        ├── java/com/example/myapplication/   # 10 classes Java
        └── res/                              # layouts, thèmes, icônes
```

> ⚠️ Ce dépôt contient le **module application** (`app/`) seul. Pour le
> reconstruire dans Android Studio, il faut un projet racine : ajouter un
> fichier `settings.gradle.kts` à la racine et le catalog de versions
> `gradle/libs.versions.toml` (ou ouvrir le module depuis un projet existant).
> L'**APK debug** fourci dans le module permet d'installer l'application sans
> compiler.

## Installation

Transférer `app/app-debug.apk` sur un appareil Android (API 24+) et autoriser
l'installation d'applications inconnues, ou :

```bash
adb install app/app-debug.apk
```

## Lancer les tests

```bash
./gradlew test              # tests unitaires (JUnit)
./gradlew connectedAndroidTest   # tests instrumentés (Espresso, appareil/recepteur requis)
```

## Contenu conservé

- Code source complet des 9 activités/jeux
- APK debug compilé
- Ressources (layouts, thèmes clair/sombre, icônes Play Store `ic_launcher-playstore.png`)
- Dossiers de build Gradle (`.gradle/`, `build/intermediates/`) volontairement
  **ignorés par Git** : ce sont des artefacts reproductibles ; seul l'APK est conservé.
