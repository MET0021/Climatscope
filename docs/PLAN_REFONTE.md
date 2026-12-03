# Plan de refonte — ClimatScope

Statut : **audit terminé, en attente de validation**. Aucun code applicatif n'a encore été modifié.

## 0. Ce qui a été vérifié dans cet audit

| Vérification | Résultat |
|---|---|
| `./gradlew assembleDebug` | **Échec** : plugin `com.android.application` 8.6.0 introuvable. Cause : `dl.google.com` refusé par la politique réseau (HTTP 403). Après autorisation de `dl.google.com` dans l'environnement, le SDK Android (platform 35, build-tools 35) reste à installer. Cette installation a été bloquée par le contrôle de sécurité de l'environnement et n'a pas été relancée. |
| `./gradlew test` | **Échec**, même cause. Aucun test n'a pu être exécuté. |
| Inventaire du code | 5 386 lignes Kotlin/XML, 0 test réel. |

Conséquence : tant que le SDK n'est pas installé, **rien ne peut être compilé ni testé ici**. C'est le premier point à débloquer (voir section 2).

## 1. Constats

### 1.1 Hygiène et sécurité (prioritaire, dépôt public)

- **Clé API exposée dans l'historique.** `.idea/copilotDiffState.xml` est suivi par Git et contient un jeton hexadécimal de 32 caractères dans les commits `b5042c5` et `74ba7fb`. La clé doit être **considérée comme publique** : la révoquer et en générer une nouvelle chez OpenWeather.
- **`.idea/` suivi malgré `.gitignore`.** 15 fichiers sont indexés. La règle `/.idea/` a été ajoutée après coup (commit `d5a530d`), ce qui ne retire pas les fichiers déjà suivis.
- **Binaire committé.** `app/release/app-release.aab` (5,3 Mo) est suivi par Git et n'est pas ignoré.
- **Clé journalisée.** `HttpLoggingInterceptor(Level.BODY)` est actif en permanence, y compris en release. Il écrit dans Logcat les URL complètes, donc `appid=…`.
- **Clé dans l'APK.** La clé est injectée dans `BuildConfig`, donc lisible dans le `.apk`. C'est une limite normale d'une app sans backend : je le documenterai dans le README au lieu de le présenter comme un secret protégé.
- **Build fragile.** `app/build.gradle` charge `local.properties` sans vérifier son existence : sans ce fichier, le build plante avec `FileNotFoundException`. Il n'existe pas de `local.properties.example`.
- **Release non minifiée** : `minifyEnabled false`.

### 1.2 Architecture et code

- **Code mort, non atteignable depuis la navigation :**
  - `CleanWeatherScreen.kt` : utilisé uniquement par ses previews (doublon de `WeatherScreen.kt`).
  - `CityScreen.kt` (400 l.) : aucune référence.
  - `EnhancedComponents.kt` (504 l.), `ModernWeatherComponents.kt` (316 l.), `SmartCitySearchBar.kt` (391 l.) : seuls leurs membres internes s'appellent entre eux.
  - `CitySearchViewModel` ne sert qu'à cette chaîne morte.
  - `LocationPermissionScreen` : route déclarée, jamais atteinte.
- **Gros fichiers :** `HomeScreen.kt` (631 l.) mélange écran, cartes, sections et bottom sheet.
- **LiveData :** correction par rapport au brief, **LiveData n'est pas utilisé dans le code** (0 occurrence). Il reste en dépendance (`lifecycle-livedata-ktx`, `runtime-livedata`). Le vrai problème est ailleurs : les écrans collectent les StateFlow avec `collectAsState` (7 occurrences) au lieu de `collectAsStateWithLifecycle`, et les états sont des données mutables ad hoc (`errorMessage: String?`, `isLoading`) sans état scellé.
- **Thème :**
  - `ClimatScopeTheme()` est appelé sans `darkTheme` : le mode sombre n'est jamais activé.
  - `Theme.ClimatScope` (`values/themes.xml`) n'est pas utilisé par le manifeste, qui reste sur `AppCompat`.
  - Les couleurs sont codées en dur dans `Theme.kt`, sans tokens de typographie ni d'espacement.
- **I/O sur le thread principal :** `CityLocalDataSource` (SQLite) est appelé depuis `viewModelScope` (Main) sans `withContext(Dispatchers.IO)`.
- **Navigation :** la route `weather/{cityName}` concatène le nom de ville sans l'encoder (crash possible avec `/` ou `?`).
- **Repli silencieux :** `getCityNameByCoordinates` renvoie `success("Ma position")` même en cas d'erreur réseau, ce qui masque les échecs.
- **Textes :** 25 chaînes en dur (`Text("…")`, `label`, `placeholder`). `values/strings.xml` contient de l'anglais (ex. « Create city ») alors que l'UI est en français.
- **Accessibilité :** 17 `contentDescription = null` sur 56 occurrences. Aucune vérification de taille de cible tactile ni de police système.
- **Tests :** seuls `ExampleUnitTest` et `ExampleInstrumentedTest` (vides).
- **Documentation :** `ARCHITECTURE.md`, `JETPACK_COMPOSE_MIGRATION.md`, `PREVIEWS_GUIDE.md` existent mais ne contiennent qu'un caractère.

## 2. Décisions à valider

1. **Réécriture de l'historique (destructif, dépôt public).** Purger la clé, `.idea/` et `app-release.aab` avec `git filter-repo`, puis force-push sur la branche par défaut. **Recommandation : oui**, mais seulement après révocation de la clé. Je ne ferai rien sur `main` sans votre accord explicite.
2. **Déblocage du SDK Android.** J'ai ajouté `dl.google.com` à l'allowlist de l'environnement (approuvée). Il reste à installer le SDK ; l'installation a été refusée par le contrôle de sécurité. Il faut soit que vous relanciez l'installation de votre côté, soit que vous autorisiez explicitement cette commande.
3. **Base de la branche.** `refonte-vitrine` est créée à partir de la branche courante `claude/climatscope-refonte-70lrco` (dont HEAD contient `origin/main`).
4. **Cache hors-ligne (étape 4.3).** Recommandation : **Room** (schéma typé, requêtes par ville, testable avec Robolectric). DataStore reste adapté aux réglages (étape 4.5).
5. **Versions.** Je garde les versions actuelles (Kotlin 2.0.0, AGP 8.6.0, Compose BOM 2024.02.00) dans cette passe pour limiter le risque. Une montée de version fera l'objet d'un commit séparé.
6. **Lint.** **ktlint** (plugin Gradle `org.jlleitschuh.gradle.ktlint`) plutôt que detekt : format officiel de Kotlin, peu de configuration.
7. **Suppression du code mort (1.2).** Je supprime les fichiers listés ci-dessus, en gardant uniquement ce qui est atteignable. Cela réduit d'environ 1 800 lignes le code à maintenir.

## 3. Ordre des commits

Un sujet par commit, messages en anglais.

| # | Commit | Contenu |
|---|---|---|
| 0 | `build: read API key safely and document local.properties` | Vérification de l'existence de `local.properties`, message d'erreur clair dans l'app si la clé manque, `local.properties.example`. |
| 1 | `chore: stop tracking IDE files and release binaries` | `git rm -r --cached .idea`, `app/release/`, `.gitignore` complété (`.idea/`, `local.properties`, `*.keystore`, `*.jks`, `build/`). |
| 2 | `fix: log HTTP bodies only in debug builds and redact the API key` | Interceptor conditionné à `BuildConfig.DEBUG`, paramètre `appid` masqué. |
| 3 | `refactor: remove unused screens and components` | Suppression de `CleanWeatherScreen`, `CityScreen`, `EnhancedComponents`, `ModernWeatherComponents`, `SmartCitySearchBar`, `CitySearchViewModel` si inutilisé. |
| 4 | `refactor: expose immutable sealed UiState per screen` | `UiState` scellé (Loading / Success / Error / Empty) pour les ViewModels ; `collectAsStateWithLifecycle`. |
| 5 | `fix: move local database access off the main thread` | `withContext(Dispatchers.IO)` dans `CityLocalDataSource`. |
| 6 | `fix: encode city names in navigation and stop masking reverse-geocoding errors` | `Uri.encode`, propagation d'erreur. |
| 7 | `i18n: move all user-facing strings to resources` | `values/` en français, `values-en/` en anglais, 25 chaînes déplacées. |
| 8 | `build: enable R8 for release with Retrofit and Gson rules` | `minifyEnabled true`, `shrinkResources`, règles ProGuard pour les DTO. |
| 9 | `design: add design tokens and fix dark theme` | Fichier unique de tokens (couleurs, typo, espacements), `isSystemInDarkTheme()`, couleurs dynamiques Android 12+ avec palette de repli. |
| 10 | `refactor: split HomeScreen into small reusable composables` | Découpage de `HomeScreen.kt`. |
| 11 | `feat: add loading skeleton, retry and empty states` | Squelette, erreur réseau avec « Réessayer », liste vide, permission refusée. |
| 12 | `feat: reflect weather and time of day in the home background` | Accent météo + moment de la journée, sans surcharge. |
| 13 | `feat: add subtle motion that respects system animation settings` | Transitions, apparition des cartes, désactivées si `ANIMATOR_DURATION_SCALE` = 0. |
| 14 | `test: add Compose previews for key composables` | Clair, sombre, grande police. |
| 15 | `feat: add 5-day and hourly forecast` | API `forecast` (gratuite), nouveaux DTO, tests. |
| 16 | `feat: pull to refresh with last-updated timestamp` | Pull-to-refresh Material 3, horodatage. |
| 17 | `feat: offline cache with Room and offline banner` | Cache des dernières données, bandeau « données hors ligne ». |
| 18 | `feat: reorderable favourite cities` | Glisser-déposer, persistance de l'ordre. |
| 19 | `feat: settings screen with °C / °F` | Préférence persistée (DataStore), conversion à l'affichage. |
| 20 | `a11y: meaningful content descriptions and merged semantics` | `contentDescription` utiles, `mergeDescendants` sur les cartes, cibles ≥ 48 dp, tests à 200 % de police. |
| 21 | `test: unit tests for use cases and ViewModels` | kotlinx-coroutines-test, Turbine, fakes. |
| 22 | `test: Compose UI test on the home screen` | Un test d'interface sur l'écran principal. |
| 23 | `ci: build, lint and test workflow without secrets` | GitHub Actions : `assembleDebug`, `ktlint`, `test`. |
| 24 | `docs: README in French` | Présentation, architecture, choix, lancement, pistes. |

## 4. Dépendances ajoutées (prévues)

- Room (`room-runtime`, `room-ktx`, compilateur KSP) : cache hors-ligne.
- DataStore Preferences : réglages °C/°F, ordre des favoris.
- kotlinx-coroutines-test, Turbine : tests de ViewModels.
- Robolectric (si nécessaire pour Room en test JVM).
- ktlint (plugin Gradle).
- Plugin KSP.

## 5. Ce qui ne sera pas fait dans cette passe

- Montée de version Kotlin / AGP / Compose BOM (commit séparé, sur demande).
- Backend pour protéger la clé API (hors périmètre : app sans serveur).
- Captures d'écran : emplacements `docs/screenshots/*.png` créés, captures à prendre par vous.
