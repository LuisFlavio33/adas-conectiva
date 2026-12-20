# Adas Conectiva

Native Android GPS navigation with an AR camera view, built for in-car use on phones and Android head units. Kotlin, Jetpack Compose, Hilt, Mapbox Navigation and CameraX.

*Português abaixo.*

## Features

- Mapbox map as the home screen, live user location, 2D/3D perspective
- Destination search, route preview and turn-by-turn navigation with voice guidance
- AR view: live camera feed with maneuver banner, speed and ETA on top
- Camera selection in Settings: automatic (external USB camera first, then rear), or a specific camera; prompts to restart the app when a camera is plugged in after startup
- Landscape-first HUD layout tested down to 1024×600 head-unit screens (~683×400 dp)
- App language Portuguese, Spanish or English, independent of the system language
- Screen kept on while navigating or in AR

## Requirements

- JDK 17
- Android SDK with API 36 (compileSdk) and API 26 (minSdk)
- Gradle wrapper included

## Structure

```
app/                Application, MainActivity, navigation host
build-logic/        Convention plugins (kotlin/android/compose/hilt)
domain/             Pure Kotlin: models, repository interfaces, use cases
core/
  ar/               CameraX preview and camera catalog
  common/           Dispatchers, app locales, app restart
  datastore/        User preferences (DataStore)
  designsystem/     Material 3 theme and shared components
  location/         Location provider
  mapbox/           Mapbox setup
  navigation/       Navigation engine and foreground service
  permissions/      Permission helpers
  search/           Place search
  tts/              Voice guidance
  testing/          Fakes for tests
feature/
  home/             Map, AR view and HUD
  onboarding/       First-run flow
  settings/         Settings screen
```

## Build and run

```bash
./gradlew :app:assembleDevDebug          # build the dev APK
./gradlew :app:installDevDebug           # install on a connected device
./gradlew test                           # unit tests for all modules
./gradlew connectedDevDebugAndroidTest   # instrumented tests (device needed)
```

Build flavors: `dev` (local mock server), `staging`, `prod`, each with `debug` / `release`.

## Mapbox setup (required)

Each developer needs two Mapbox tokens of their own from https://account.mapbox.com/access-tokens/:

1. **Secret download token** with the `DOWNLOADS:READ` scope (starts with `sk.`), in `~/.gradle/gradle.properties`:
   ```
   MAPBOX_DOWNLOADS_TOKEN=sk.your_token_here
   ```
2. **Public access token** (starts with `pk.`), in `local.properties` at the project root (ignored by git):
   ```
   sdk.dir=/path/to/Android/Sdk
   MAPBOX_ACCESS_TOKEN=pk.your_token_here
   ```

Without these tokens the build fails with `401 Unauthorized` while downloading the SDK.

---

## Português

Navegação GPS nativa para Android com visão AR pela câmera, feita para uso no carro, em celular ou multimídia Android. Kotlin, Jetpack Compose, Hilt, Mapbox Navigation e CameraX.

**Recursos:** mapa Mapbox na tela inicial com localização em tempo real e perspectiva 2D/3D; busca de destino, prévia da rota e navegação curva a curva com voz; visão AR com a imagem da câmera e, por cima, a manobra, a velocidade e a chegada; escolha da câmera em Configurações (automática: câmera USB externa primeiro, depois a traseira); layout em paisagem testado até telas de multimídia 1024×600; idioma do app em português, espanhol ou inglês; tela ligada durante a navegação e no AR.

**Compilar:** JDK 17 e Android SDK (API 36). Use `./gradlew :app:assembleDevDebug` e, para os testes, `./gradlew test`.

**Mapbox:** são necessários dois tokens próprios. O de download (`sk.`, com `DOWNLOADS:READ`) vai em `~/.gradle/gradle.properties` como `MAPBOX_DOWNLOADS_TOKEN`. O público (`pk.`) vai em `local.properties` como `MAPBOX_ACCESS_TOKEN`. Sem eles o build falha com `401 Unauthorized`.
