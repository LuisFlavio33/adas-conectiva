# QA checklist — Oleada 5 (AR overlay sin Vision SDK)

Build flavor: `dev` / debug. APK: `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## Pre-requisitos del dispositivo

- [ ] MAPBOX_ACCESS_TOKEN en `local.properties`, MAPBOX_DOWNLOADS_TOKEN en `~/.gradle/gradle.properties`.
- [ ] Permiso de ubicación concedido.
- [ ] Idioma de la app en español, vehículo CAR.

## Activación AR

- [ ] FAB cámara visible en esquina superior derecha (excepto en Searching).
- [ ] Pulsar FAB con permiso CAMERA no concedido → diálogo de permiso del sistema. Conceder → entra a AR.
- [ ] Pulsar FAB con permiso concedido → cambia inmediatamente a AR.
- [ ] FAB cambia el icono a "Map" cuando estás en AR; pulsando vuelves a MAP.

## Orientación

- [ ] Entrar a AR en portrait: pantalla negra + icono de rotación + texto "Gira el dispositivo a horizontal" + botón "Volver al mapa".
- [ ] Rotar el dispositivo a landscape: aparece preview de la cámara con overlays.
- [ ] Estando en AR landscape, rotar a portrait: vuelve al hint de rotación, cámara se libera.

## Overlays — Idle + AR (modo "dashcam-lite")

- [ ] Cámara trasera visible.
- [ ] Velocímetro abajo a la izquierda con "-- km/h" si no hay GPS, o velocidad real si hay.
- [ ] Sin banner de maniobra, sin cinta, sin flecha (no hay ruta).
- [ ] Línea de horizonte fina blanca semi-transparente visible, se mueve con el pitch.

## Overlays — RoutePreview + AR

- [ ] Calcula una ruta a un destino y antes de iniciar pulsa AR.
- [ ] Cinta azul de la ruta visible proyectada sobre la carretera.
- [ ] Flecha del icono de maniobra (girar derecha/izq) sobre el punto de maniobra.
- [ ] `RoutePreviewCard` (Iniciar/Cancelar) visible abajo.

## Overlays — Navigating + AR

- [ ] Iniciar navegación, pulsar AR.
- [ ] Banner de maniobra arriba ("En 200m gire a la derecha" + icono).
- [ ] Cinta de carretera + flecha 3D sobre punto de maniobra.
- [ ] `BottomEtaCard` (ETA + minutos + km + botón X) abajo.
- [ ] Voz sigue hablando (foreground service de Oleada 4 sigue activo).
- [ ] Velocímetro siempre visible.

## Heading bajo (parado/velocidad baja)

- [ ] Cuando `speed < 5 km/h`: cinta + flecha 3D desaparecen, banner + ETA + horizonte siguen.
- [ ] Cuando aceleras: cinta + flecha reaparecen.

## Background y llamadas

- [ ] Bloquear pantalla en AR: navegación sigue (notificación), cámara se libera.
- [ ] Desbloquear: AR vuelve sin recargar (CameraX se rebindea).
- [ ] Llamada entrante: cámara se libera, audio nav baja (TTS ducks). Tras colgar, AR retoma.

## Permisos

- [ ] Denegar CAMERA en el prompt: `CameraDeniedOverlay` con botones Conceder/Ajustes/Volver al mapa.
- [ ] Ir a Ajustes del sistema, conceder, volver: AR se activa.
- [ ] Permiso location ya gestionado por Oleada 3.

## Consistencia con MAP

- [ ] Estado de búsqueda no permite AR (búsqueda fuerza MAP).
- [ ] Iniciar nav desde RoutePreview en MAP, luego pulsar AR: la ruta sigue activa, banner y voz iguales.
- [ ] Volver a MAP desde AR mid-navegación: la cámara MapView se restaura con cámara FOLLOW_3D.

## Deviations conocidas

- **Mapbox Vision SDK descontinuado**: esta oleada implementa el fallback CameraX previsto en Riesgo #1 del spec maestro. No hay computer vision (sin lane/sign/vehicle detection).
- **FOV via Camera2 interop**: se computa desde `LENS_INFO_AVAILABLE_FOCAL_LENGTHS` + `SENSOR_INFO_PHYSICAL_SIZE`. Si la API falla, fallback 60°/45° con log warning.
- **`SensorOrientationProvider` no testeado en JVM**: depende de `SensorManager`. Verificación solo en QA.
- **Sensor jitter** sin Kalman; solo low-pass α=0.2. Puede temblar en dispositivos con sensores ruidosos.
- **No persiste `viewMode`** entre sesiones (al abrir la app, siempre MAP). Trivial de añadir si molesta.
- **`androidx-camera-bom` no existe**: CameraX no ships BOM; versionado por librería individualmente.

## Notas

- Consumo batería ~30-40% más alto en AR (cámara + sensores + GPS + mapa idle).
- Algunos dispositivos requieren "calibración en figura 8" para que el azimuth del rotation vector sea fiable.
- Free tier Mapbox: AR no aumenta consumo (sin más llamadas a Mapbox).
