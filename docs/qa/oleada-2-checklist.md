# QA Checklist — Oleada 2 (Onboarding + Settings)

## Pre-requisitos
- Instalar el APK `app-dev-debug.apk` en dispositivo Android API 26+.
- Desinstalar versión previa si existe (para empezar con DataStore limpio).

## Flujo de wizard end-to-end
- [ ] Al abrir por primera vez aparece la pantalla "Bienvenido a ADAS-GPS" con selector de idioma.
- [ ] Seleccionar "English" → la UI siguiente debe estar en inglés (botón "Continue", textos).
- [ ] Continuar → solicita permiso de ubicación (FG). Conceder → avanza automático a BG.
- [ ] Conceder permiso de ubicación en segundo plano → avanza a Cámara.
- [ ] Pulsar "Skip" en cámara → avanza a Notificaciones.
- [ ] Conceder notificaciones (API 33+) → avanza a Unidades.
- [ ] Seleccionar Imperial → continuar.
- [ ] Seleccionar Camión → continuar.
- [ ] Pantalla "All set!" con check verde y botón "Enter".
- [ ] Pulsar Enter → llega a HomeScreen con TopAppBar "ADAS-GPS" + icono engranaje + texto centrado "ADAS-GPS — Home".

## Persistencia
- [ ] Matar la app desde recientes y reabrir → va directo a HomeScreen (NO al wizard).
- [ ] Reabrir tras minimizarla → HomeScreen.

## Settings
- [ ] Pulsar engranaje en HomeScreen → llega a SettingsScreen.
- [ ] Verificar que muestra: Idioma=English, Unidades=Imperial, Vehículo=Truck.
- [ ] Sección "Acerca de": Versión, Build (`debug · dev`), Paquete (`uk.conectiva.adasgps.dev`).
- [ ] Sección "Desarrollo" visible (es build debug).
- [ ] Cambiar Idioma a "Português" en el diálogo → la UI cambia a portugués inmediatamente.
- [ ] Cambiar Unidades a Métricas → fila actualiza.
- [ ] Cambiar Vehículo a Coche → fila actualiza.
- [ ] Matar app y reabrir → SettingsScreen mantiene los nuevos valores (en portugués).

## Reset onboarding (debug)
- [ ] Pulsar "Resetear onboarding" → confirmar → la Activity se recrea y aparece el wizard.
- [ ] Las preferencias previas (idioma, unidades, vehículo) NO se borran — solo el flag.
- [ ] Completar wizard nuevo → vuelve a HomeScreen.

## Casos límite
- [ ] Rechazar permiso de ubicación FG → mensaje de error visible; no avanza.
- [ ] En API < 33 (Android 12 o anterior): la pantalla de notificaciones se salta sin mostrarse.

## Resultados
Anotar build (commit SHA), dispositivo (modelo + API), pass/fail por cada item.
