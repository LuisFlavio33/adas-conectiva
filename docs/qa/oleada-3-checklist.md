# QA Checklist — Oleada 3 (Mapa Mapbox + ubicación)

## Pre-requisitos
- Tokens Mapbox configurados (`~/.gradle/gradle.properties` con `MAPBOX_DOWNLOADS_TOKEN`, `local.properties` con `MAPBOX_ACCESS_TOKEN`).
- Dispositivo Android API 26+ con Google Play Services y GPS.
- Desinstalar APK previo (para empezar con DataStore limpio y forzar onboarding).

## Build
- [ ] `./gradlew clean && ./gradlew :app:assembleDevDebug test` → BUILD SUCCESSFUL.
- [ ] Logs Gradle muestran descarga de `com.mapbox.maps:android:11.8.0` la primera vez.
- [ ] APK generado en `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## Camino feliz (permiso ya concedido)
- [ ] Instalar APK → onboarding → conceder permisos → llegar a HomeScreen.
- [ ] Mapa Mapbox visible con estilo `navigation-day-v1` (día) o `navigation-night-v1` (noche, según sistema).
- [ ] TopAppBar visible y semi-transparente arriba con título "ADAS-GPS".
- [ ] Puck (indicador azul de ubicación con flecha) aparece tras 3-10s (primer GPS fix).
- [ ] Cámara hace zoom a la ubicación con pitch ~45° (vista 3D), heading-up.
- [ ] Al moverte físicamente (o usar simulador GPS), el puck se mueve y la cámara gira siguiendo el bearing.

## Controles
- [ ] FAB "Vista 2D" (icono mapa) visible abajo-derecha → pulsar → cámara pasa a pitch=0, norte arriba.
- [ ] FAB cambia a "Vista 3D" (icono AR) → pulsar → vuelve a pitch=45°.
- [ ] Panear el mapa con el dedo → modo FREE; aparece FAB "MyLocation".
- [ ] Pulsar FAB MyLocation → cámara vuelve a centrarse en la ubicación, modo FOLLOW_3D.

## Permiso revocado en runtime
- [ ] Settings sistema → revocar permiso de ubicación de la app → volver a la app → ver `LocationDeniedOverlay`.
- [ ] Texto "Sin permiso de ubicación" visible con icono de error.
- [ ] Pulsar "Conceder" → sistema pide permiso → conceder → mapa vuelve a aparecer.
- [ ] Pulsar "Abrir Ajustes del sistema" → llega a la página de la app en Ajustes Android.

## GPS sistema desactivado
- [ ] Desactivar ubicación global del sistema → reabrir app → el puck no aparece pero el mapa carga.

## TopAppBar / Settings
- [ ] Tap icono engranaje → llega a SettingsScreen normalmente.
- [ ] Cambiar idioma desde Settings → al volver, mapa sigue funcionando.

## Tema
- [ ] Cambiar tema del sistema a oscuro → mapa carga estilo `navigation-night-v1`.

## Lifecycle
- [ ] Rotación de pantalla → no crash, estado cameraMode preservado.
- [ ] Pulsar Home, volver a la app → mapa donde estaba.
- [ ] Pantalla NO se apaga mientras HomeScreen está activa (`keepScreenOn`).

## Resultados
Anotar build (commit SHA), dispositivo (modelo + API), pass/fail por cada item.
