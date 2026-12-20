# ADAS-GPS

Android-native AR GPS navigation app for fleet/internal use. Built with Jetpack Compose, Hilt, and Mapbox SDKs.

## Status

Oleada 3 — Mapa Mapbox como HomeScreen, ubicación del usuario en tiempo real, perspectivas 2D/3D, ajustes y onboarding.

## Requisitos

- JDK 17
- Android SDK con API 36 (compileSdk) y API 26 (minSdk)
- Gradle wrapper incluido (8.11.1)

## Estructura

```
app/                       Application + MainActivity + NavHost
build-logic/               Convention plugins (kotlin/android/compose/hilt)
core/
  common/                  DispatchersProvider, utilidades comunes
  designsystem/            Tema Material3
domain/                    Kotlin puro: modelos, repos (interfaces), usecases
feature/
  home/                    HomeScreen placeholder
```

## Build y ejecución

```bash
# Compilar APK de desarrollo
./gradlew :app:assembleDevDebug

# Instalar en dispositivo/emulador conectado
./gradlew :app:installDevDebug

# Tests unitarios de todos los módulos
./gradlew test

# Tests instrumentados (requiere device/emulador)
./gradlew connectedDevDebugAndroidTest
```

## Build variants

- `dev` → mock server local
- `staging` → backend staging
- `prod` → backend producción

Combinadas con `debug` / `release`.

## Configuración de Mapbox (requerida)

El proyecto usa Mapbox Maps SDK. Cada desarrollador necesita dos tokens propios:

1. **Secret download token** (scope `DOWNLOADS:READ`): obtén uno en https://account.mapbox.com/access-tokens/ → "Create a token" → marca `DOWNLOADS:READ`. Empieza por `sk.*`.
2. **Public access token**: el token público por defecto del dashboard. Empieza por `pk.*`.

Guárdalos así:

- `~/.gradle/gradle.properties` (crear si no existe):
  ```
  MAPBOX_DOWNLOADS_TOKEN=sk.tu_token_aqui
  ```
- `local.properties` (en raíz del proyecto, ignorado por git):
  ```
  sdk.dir=/path/to/Android/Sdk
  MAPBOX_ACCESS_TOKEN=pk.tu_token_aqui
  ```

Sin estos tokens el build falla con `401 Unauthorized` al descargar el SDK.

## Diseño y planes

Ver `docs/superpowers/specs/` y `docs/superpowers/plans/`.
