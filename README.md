# ClimatScope

Application Android de météo : la météo actuelle et les prévisions sur 5 jours de vos villes favorites, y compris hors ligne grâce au dernier relevé mis en cache. Elle s'appuie sur l'API OpenWeatherMap et s'adapte au thème clair ou sombre du système.

## Captures

Les captures attendues dans `docs/screenshots/` :

- `docs/screenshots/clair.png` : écran d'accueil en thème clair
- `docs/screenshots/sombre.png` : écran d'accueil en thème sombre
- `docs/screenshots/accessibilite.png` : rendu à 200 % de taille de police

## Fonctionnalités

- Météo actuelle d'une ville, ou de votre position (permission de localisation demandée)
- Prévisions heure par heure et sur 5 jours
- Actualisation par geste (pull-to-refresh) avec l'heure de la dernière mise à jour
- Mode hors ligne : affichage du dernier relevé connu, avec un bandeau d'information
- Liste de villes favorites et recherche mondiale de villes
- Thème clair et sombre, couleurs dynamiques sur Android 12 et plus
- Accessibilité : libellés TalkBack, cibles tactiles d'au moins 48 dp, contrastes WCAG AA

## Architecture

```
presentation/   écrans Compose, composants, ViewModels (StateFlow + états scellés), thème
   │
domain/         entités, cas d'usage, interfaces des dépôts (aucune dépendance Android)
   │
data/           implémentations des dépôts
                ├── remote  : Retrofit + Gson vers OpenWeatherMap
                ├── local   : favoris (SQLite) et cache météo (Room)
                └── location: géolocalisation
di/             DependencyContainer : injection manuelle des dépendances
```

Le flux est à sens unique : les ViewModels exposent un `StateFlow` d'état immuable (`WeatherUiState`, `CitiesUiState`, `CitySearchUiState`), que les écrans observent avec `collectAsStateWithLifecycle`.

## Choix techniques

- **Kotlin 2.0** et **Jetpack Compose** avec **Material 3** (BOM `2024.09.02`)
- **Injection manuelle** dans `DependencyContainer` : suffisante pour la taille du projet, sans code généré supplémentaire
- **Room** (via KSP) pour le cache hors ligne, **Retrofit + Gson** pour le réseau
- **Erreurs typées** (`UiErrorKind`) : les ViewModels ne manipulent pas de chaînes, l'écran les traduit
- **Textes** en français par défaut (`values/`), anglais fourni (`values-en/`)
- **R8** et réduction des ressources activés en release
- **Journalisation réseau** uniquement en debug, avec la clé API masquée

## Lancer le projet

1. Créez une clé gratuite sur [OpenWeatherMap](https://openweathermap.org/api).
2. Copiez `local.properties.example` en `local.properties` à la racine et renseignez votre clé :

   ```properties
   OPENWEATHER_API_KEY=votre_cle
   ```

   Le fichier `local.properties` est ignoré par Git. Sans clé, l'application se lance mais affiche un message explicite.

3. Compilez et lancez les tests :

   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:ktlintCheck
   ```

La même suite (lint, tests, build) est exécutée par GitHub Actions à chaque push, sans secret.

## Tests

- Tests unitaires des cas d'usage et des ViewModels, avec des fakes (aucun appel réseau réel), `kotlinx-coroutines-test` et Turbine
- Test de contraste WCAG AA sur les deux thèmes
- Tests Compose sur JVM (Robolectric) des composants de l'accueil

## Limites et reste à faire

- La clé API est intégrée au `BuildConfig` : elle se retrouve donc dans l'APK. Une version publique devrait passer par un proxy côté serveur.
- Réglages des unités °C / °F : non implémentés.
- Réorganisation des villes favorites : non implémentée.
- Tests d'interface instrumentés (émulateur) : non ajoutés ; le test Compose tourne sur JVM.
- Validation sur appareil réel, TalkBack et rendu à 200 % : à vérifier manuellement.
