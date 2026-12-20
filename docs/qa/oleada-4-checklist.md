# QA checklist — Oleada 4 (Búsqueda + Navegación TBT con voz)

Build flavor: `dev` / debug. APK: `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## Pre-requisitos del dispositivo

- [ ] MAPBOX_ACCESS_TOKEN configurado en `local.properties` y MAPBOX_DOWNLOADS_TOKEN en `~/.gradle/gradle.properties`.
- [ ] Idioma de la app en español, vehículo CAR (configurados en onboarding).
- [ ] Permiso de ubicación concedido.
- [ ] Tarjeta SIM o Wi-Fi con conexión a Internet.

## Búsqueda

- [ ] Tocar la barra "Buscar destino" abre el modo de búsqueda con teclado.
- [ ] Escribir "Calle Mayor Madrid" devuelve sugerencias en < 1 s.
- [ ] Cada sugerencia muestra nombre primario, dirección secundaria, distancia.
- [ ] Borrar con la X vacía la lista.
- [ ] Botón atrás cierra la búsqueda y vuelve a Idle.

## Preview de ruta

- [ ] Al tocar una sugerencia, la cámara hace `fitBounds` mostrando origen, ruta y destino.
- [ ] La polyline azul (#1976D2) es visible sobre el mapa.
- [ ] La tarjeta inferior muestra distancia (km/m) y duración (min).
- [ ] "Cancelar" vuelve a Idle y limpia la polyline.

## Navegación TBT

- [ ] "Iniciar navegación" arranca: cámara entra en FOLLOW_3D, voz dice la primera maniobra.
- [ ] Si Android ≥ 13 y POST_NOTIFICATIONS no estaba concedido, aparece el prompt y luego la notificación.
- [ ] La notificación persistente muestra título "ADAS-GPS — Navegando", próxima maniobra y "HH:MM · N min".
- [ ] El maneuver banner superior muestra icono direccional + texto + distancia.
- [ ] La voz se interrumpe entre instrucciones sucesivas (FLUSH).
- [ ] La voz queda silenciada bajo una llamada entrante (audio ducks).

## Background / lock

- [ ] Bloquear pantalla → la navegación sigue (audio + notificación).
- [ ] Desbloquear → mapa restaurado, cámara FOLLOW_3D, sin re-init.
- [ ] Cambiar a Chrome → volver a la app → estado correcto.
- [ ] Tap en la notificación abre la app.

## Re-routing

- [ ] Desviarse intencionalmente (girar donde no toca) → al cabo de pocos segundos:
  - banner muestra "Recalculando…"
  - voz anuncia recalcular o emite nueva instrucción
  - nueva polyline reemplaza la anterior.
- [ ] El re-route NO se dispara más de una vez cada 5 s.

## Llegada

- [ ] Al acercarse al destino, `progress.isComplete=true` → snackbar "Has llegado a tu destino" + vuelta a Idle + notificación desaparece.

## Stop manual

- [ ] Tocar X en BottomEtaCard → vuelve a Idle, polyline desaparece, voz se para, notificación desaparece.

## Idioma

- [ ] Cambiar idioma en Ajustes → re-abrir HomeScreen → al iniciar navegación, la voz habla en el nuevo idioma.

## Modo avión

- [ ] Activar modo avión durante navegación:
  - voz sigue hablando con instrucciones ya cacheadas
  - GPS sigue (depende del dispositivo)
  - re-route falla silenciosamente.
- [ ] Activar modo avión y buscar → snackbar "Sin conexión".

## Rotación

- [ ] Rotar a paisaje mid-navegación → MapView se recrea, engine sigue, banner+ETA siguen actualizándose.

## Deviations conocidas

- **RouterOrigin**: en Mapbox Navigation SDK v3.11.6 es `String`, no un tipo. Adaptado en `MapboxNavigationEngine`.
- **VoiceInstructions.distanceAlongGeometry()**: devuelve `Double?` (nullable), no `Double`. Se usa `?: 0.0` en mapper.
- **SearchSuggestion.featureType**: se setea a `null` en lugar de `type::class.simpleName` (que sería frágil ante refactors del SDK). `Place.featureType` sigue usando `SearchResultType.name` (estable).
- **Notification icon**: usa `android.R.drawable.ic_menu_directions` (system drawable) en lugar del vector custom para evitar dependencia de recursos cross-module.
- **Instrumented tests** para HomeScreen no se ampliaron en esta oleada — el `HomeScreenTest` existente (LocationDeniedOverlay smoke) sigue verde.

## Notas conocidas

- Voces TTS pueden requerir descarga de paquete de Google TTS la primera vez. Si la voz no funciona, abrir Ajustes Android → Idiomas y entrada → Salida texto a voz → descargar paquete.
- Algunos OEMs (Xiaomi, Huawei) matan foreground services agresivamente. Documentado en spec Riesgo #4. Whitelist manual de batería puede ser necesaria.
- Free tier Mapbox: vigilar cuota MAU + sessions en dashboard https://account.mapbox.com.
- Tras instalar la app, conceder permisos de ubicación y notificaciones cuando se soliciten.
