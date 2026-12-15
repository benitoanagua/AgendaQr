# Agenda QR — Calidad

Fuente única de comandos de verificación, criterios de calidad y validación por
plataforma. Los escenarios funcionales viven en la especificación UX/UI y en
las pruebas ejecutables, no en un catálogo paralelo.

Cada comando de este documento corresponde a una tarea Gradle real. Distingue
entre ejecución local, CI y validación manual.

## 1. Estrategia de pruebas

Las pruebas se organizan por responsabilidad, no por una segunda máquina de
estados documentada:

- **Dominio y datos:** reglas de negocio y persistencia local en los source
  sets de test correspondientes.
- **Presentación:** estado observable, acciones, navegación y recuperación de
  flujos en las pruebas de la feature.
- **Plataforma:** instrumentación Android y verificación de compilación/runtime
  iOS según las capacidades disponibles.
- **Backend:** no forma parte del alcance vigente; Supabase, autenticación remota
  y sincronización se retiraron por ADR-0069.

Una funcionalidad se considera cubierta cuando existe una prueba ejecutable que
verifica su comportamiento y esa prueba pasa. Una lista conceptual de estados,
transiciones o invariantes no equivale a cobertura.

## 2. Fuente de escenarios

Los flujos y reglas UX se mantienen en la
[especificación UX/UI V1](04-ux/02-especificacion-ux-ui-v1.md). Las reglas de
negocio pertenecen al dominio y sus pruebas; los detalles visuales y de
accesibilidad pertenecen a Compose Fluent UI y sus pruebas oficiales.

No mantener aquí un segundo catálogo de estados, eventos o transiciones: cuando
un escenario requiera una garantía, expresarlo en una prueba del comportamiento
real. Este documento mantiene los comandos de verificación, no duplica los
contratos de producto.

## 3. Puertas de calidad

Ejecutar con `-PallowDebugSigningForRc=true` (el guard de firma de release se
evalúa en configuración).

| Puerta | Comando | Qué verifica |
|---|---|---|
| Arquitectura + no-scripts | `./gradlew verifyAgendaQrArchitecture` | `verifyDocs`, `verifyNoScripts`, `verifyArchitectureBoundaries`, `verifyScreenContract`, `verifyScreenContractFixtures` |
| Domain unit tests | `:feature:destinations:domain:testDebugUnitTest` | Reglas de negocio y persistencia local |
| Data unit tests | `:feature:destinations:data:testDebugUnitTest` | Persistencia local y repositorios |
| Presentation unit tests | `:feature:destinations:presentation:testDebugUnitTest` | Estado, acciones, navegación y recuperación de flujos |
| Android unit tests | `:androidApp:testDebugUnitTest` | Pruebas de UI Compose sobre Robolectric |
| Ensamblado Android | `:androidApp:assembleDebug` / `assembleRelease` | Compilación del host |
| Compilación iOS | `:feature:destinations:data:compileKotlinIosSimulatorArm64 :feature:destinations:presentation:compileKotlinIosSimulatorArm64` | Compila (runtime requiere Xcode) |
| Lint Android | `:androidApp:lint` | Sin problemas nuevos |

## 4. Validación por plataforma

### Android (runtime verificable en este entorno)

Pruebas unitarias JVM (Robolectric), gates estáticos, lint, ensamblado
debug y release. El arranque real se comprueba componiendo `AgendaQrApp()` en
Robolectric (`AgendaQrLocalStartupTest`).

### iOS

Se compila para `iosSimulatorArm64` (y `iosArm64` en presentación). **El runtime
iOS requiere Xcode y no se verifica en este entorno**: se registra como
`NO VERIFICADO`. La compilación iOS NO sustituye una prueba de runtime.

### Instrumentadas (androidTest)

Compilan y, con emulador/dispositivo, ejecutan los flujos de accesibilidad,
permisos de cámara, anuncios, háptica, movimiento reducido, rotación, fuentes y
compartir. Requieren dispositivo/emulador; sin ellos se registran como
`NO VERIFICADO`.

### CI

El workflow de Android (`android-validation.yml`) ejecuta las puertas y el
ensamblado. Si algún paso usa `continue-on-error`, esa limitación debe
considerarse al interpretar el resultado global. La ejecución de CI está fuera
del entorno local y se registra como `NO VERIFICADO` localmente.

## 5. Verificaciones manuales (requieren dispositivo)

No hay pantalla global de error; cada verificación lista pasos y criterio de
éxito.

### TalkBack (Android, dispositivo físico)

1. Orden de lectura en Inicio: título → barra de búsqueda → filas → fila con su
   badge/acción. **Éxito:** cero nodos duplicados.
2. Permiso de cámara denegado con «No volver a preguntar»: el banner anuncia el
   error y «Abrir ajustes» abre los ajustes de la app, alcanzable sin ver la
   pantalla.
3. Escanear un QR real: se oye «Código QR detectado» (liveRegion) y hay háptica
   ligera; un solo anuncio por lectura.
4. Guardar un lote: al llegar a Saved se oye «Guardado» una única vez.
5. Eliminar un destino: el foco inicial cae en «Cancelar» (destructivo);
   confirmar anuncia «Eliminado».
6. Error de campo en formularios: el mensaje se anuncia (liveRegion).

### VoiceOver (iOS, requiere Xcode + dispositivo)

1. Mismos flujos que TalkBack (1–6). **Éxito:** paridad de anuncios (los anuncios
   viven en semántica común; iOS runtime sin validar hasta aquí).
2. Permisos de cámara iOS: pedir por primera vez (NotDetermined), denegar y
   reintentar: el banner ofrece «Abrir ajustes».
3. Dynamic Type al máximo: Inicio y registro sin recortes.

### Predictive back (Android 14+, API 34+)

1. Con el gesto desde el borde: la vista previa de vuelta es progresiva y ninguna
   transición propia interfiere.
2. Durante un flujo con draft: la vista previa no consume el draft hasta soltar.
3. Raíz: el gesto cierra la app sin animación rota.
4. Reduced motion activado: la transición es instantánea.

### Fuente grande (Android, revisión manual)

`adb shell settings put system font_scale 1.5`: recorrer las pantallas en claro y
oscuro. **Éxito:** nada cortado ni solapado. No hay prueba instrumentada de
fuente; la cobertura JVM cubre 100 % y 150 %.

### Rotación

1. Una superficie abierta se conserva (Saver) y el foco es utilizable.
2. Un formulario lleno conserva el draft y los errores visibles.
3. La cámara se re-liga y sigue detectando.

## 6. Limitaciones del entorno de ejecución

- No hay Xcode: runtime iOS `NO VERIFICADO` (checklist en
  [OPERATIONS.md](OPERATIONS.md)).
- No hay dispositivo físico: TalkBack/VoiceOver interactivo, insets/notch,
  cámara, foco nativo, motion y predictive back reales `NO VERIFICADO` (ver §5).
- La revisión estética en dispositivo real queda fuera del gate y se declara
  como no verificada.
- El estado de implementación por plataforma se mantiene en
  [STATE.md](STATE.md).
