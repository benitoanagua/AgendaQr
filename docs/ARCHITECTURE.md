# Agenda QR — Arquitectura

Describe los módulos, el alcance local-only, el perfil local, el acceso con PIN,
los límites actuales de persistencia y los hosts de plataforma. El estado real
prevalece sobre las intenciones históricas de ADRs anteriores.

## 1. Overview

Agenda QR es una aplicación Kotlin Multiplatform con dos hosts de plataforma y
una capa compartida.

```text
androidApp/  → aplicación Android
      │
shared/      → runtime/capa KMP compartida
      │
feature/*    → dominio, datos y presentación
      │
core/*       → capacidades transversales

iosApp/      → aplicación iOS/Xcode
```

Regla de dependencia:

```text
presentation → domain
presentation → data (solo mediante wiring permitido)
data → domain
platform host → shared/features
```

El dominio no conoce Compose, Android, UIKit, SwiftUI ni almacenamiento concreto.

`androidApp` e `iosApp` son deliberadamente simétricos como hosts de plataforma:
el primero es un módulo Gradle Android; el segundo es el proyecto/host Xcode que
consume el framework KMP. Android se valida primero; iOS se mantiene
compilable/estructuralmente soportado, pero no se declara validado hasta una
ejecución real con Xcode.

## 2. Fuentes de verdad y precedencia

1. **Agenda QR — autoridad de producto.** Única fuente para producto,
   requisitos, dominio, alcance, decisiones y reglas de negocio. Cubre también
   el comportamiento funcional UX (contrato UX/UI V1 congelado).
2. **Design System spec-first (Aq\*) reimplementado en Kotlin.** Define
   paleta, superficies, texto, estados, radios, densidad, controles,
   iconografía y feedback a partir de la spec y los tokens del Design
   System. Android e iOS definen las convenciones de navegación y
   comportamiento. El contrato normativo es
   `docs/05-design-system/README.md`, `TOKENS.md` y `COMPONENTS.md`;
   [ADR-0063](07-decisiones/ADR-0063-diseno-sistema-spec-first.md) es la
   decisión vigente.
3. **WaraWerse — referencia técnica.** Solo para Kotlin Multiplatform, Compose,
   modularización, Gradle/build logic y prácticas de testing. No introduce
   lógica de negocio.

Matriz por área:

| Área | Fuente de verdad | Uso |
|---|---|---|
| Producto | Agenda QR | obligatorio |
| Dominio | Agenda QR | obligatorio |
| Requisitos | Agenda QR | obligatorio |
| Alcance y límites | Agenda QR | obligatorio |
| Decisiones | Agenda QR | obligatorio |
| UX funcional | Agenda QR | obligatorio |
| UI/UX visual | Contrato normativo AgendaQr | obligatorio |
| Tokens | Contrato normativo AgendaQr | obligatorio |
| Componentes y patrones | Contrato normativo AgendaQr | obligatorio |
| Accesibilidad y motion | Contrato normativo AgendaQr | obligatorio |
| Navegación y comportamiento | Android / iOS | obligatorio |
| Kotlin/KMP | WaraWerse | referencia técnica |
| Compose | WaraWerse | referencia técnica |
| Build logic | WaraWerse | referencia técnica |
| Testing practices | WaraWerse | referencia técnica |

Resolución de conflictos:

1. Negocio: Agenda QR gana.
2. UX funcional: Agenda QR gana.
3. Visual, componentes, tokens, motion y accesibilidad: el contrato normativo y
   los ADR aprobados ganan; las guías de implementación explican el cómo, no
   redefinen el qué.
4. Arquitectura técnica: WaraWerse es solo referencia.
5. Una implementación no puede introducir una variante visual local fuera de la
   referencia.

Regla de implementación: el código de producto combina reglas de negocio de
Agenda QR con la referencia visual vigente. Una discrepancia visual se resuelve
a favor de la referencia. Cuando una pantalla necesite una composición nueva, se
compone primero con los componentes existentes del sistema.

## 3. Kotlin way — política y excepciones

El repositorio NO contiene scripts shell/JS/TS/Python: toda la lógica de build,
verificación y testing es Kotlin/Gradle. La tarea `verifyNoScripts` (en
`verifyAgendaQrArchitecture`) lo garantiza.

Excepciones (no son scripts de producto):

| Archivo | Razón |
|---|---|
| `gradlew` | Wrapper estándar de Gradle (posix); requerido para ejecutar builds. |
| `gradlew.bat` | Wrapper estándar de Gradle (Windows). |

Tareas Gradle equivalentes:

| Verificación | Tarea Gradle |
|---|---|
| Gate de design system | `./gradlew verifyDesignSystemCompliance` + `:core:ui:testDebugUnitTest` (geometría y área táctil) |
| Aceptación de Supabase | `DATABASE_URL=... ./gradlew :supabase:acceptance:test` |

## 4. Alcance local-only

Por ADR-0069, Agenda QR no tiene cuenta remota, backend, respaldo en la nube ni
sincronización. El producto debe arrancar y operar sin red ni credenciales de
servicios externos. No existe cola de mutaciones ni job de aceptación Supabase.

La aplicación se inicia desde `AgendaQrApp`:

1. `createLocalProfileRepository()` obtiene o crea el perfil local.
2. `LocalProfileScope.activate(profile.id)` establece el namespace activo.
3. `createLocalProtectionRepository()` construye la protección por PIN.
4. `AgendaQrLocalApp` construye el grafo de presentación local.

No hay un estado de autenticación remota ni una condición de sesión para abrir la
aplicación.

## 5. Perfil local y namespace

El dominio define `LocalProfile` y `LocalProfileRepository`. El perfil tiene un
identificador propio y se conserva mediante `LocalProfileStore`. Las
implementaciones de plataforma actuales son:

- Android: archivos privados de la aplicación para perfil y credencial local.
- iOS: `NSUserDefaults` para perfil y credencial local.

`LocalProfileScope` mantiene el identificador activo. En ambos targets,
`profileScopedKey(key)` produce claves con el formato:

```text
agendaqr.local.v1.<profile_id>.<key>
```

La clave por perfil es la convención prevista para separar colecciones. Sin
embargo, los repositorios de dominio conectados actualmente no la utilizan de
forma efectiva; ver §7.

## 6. Acceso local y seguridad

`LocalProtectionRepository` gestiona el PIN: validación, verificación,
comparación en tiempo constante, intentos fallidos y bloqueo progresivo. El
contrato usa PBKDF2-HMAC-SHA256 con sal y 120 000 iteraciones.

- Android usa `SecureRandom` y `PBEKeySpec`/JCA.
- iOS tiene actualmente implementaciones provisionales que devuelven bytes
  aleatorios en cero y un hash de ceros. No son criptográficamente válidas y
  hacen que cualquier PIN derive el mismo resultado. No habilitar ni distribuir
  el flujo de PIN en iOS hasta sustituirlas.

El PIN es una puerta de acceso; no cifra los datos almacenados. La biometría
tampoco está integrada en el grafo productivo: `AgendaQrApp` inyecta
`StubBiometricGate`, que devuelve `Unavailable`. Los tests de la máquina de
estados no demuestran integración con hardware.

El modo demo usa el identificador fijo `demo-profile-v1` y debe permanecer
separado del perfil real. Su comportamiento de persistencia depende de los
repositorios locales, que actualmente son provisionales.

## 7. Persistencia local: estado de implementación

La composición de sesión está en
`feature/destinations/presentation/.../AuthenticatedSessionGraph.kt`. Este
grafo obtiene destinos, operaciones, contextos, comprobantes e historial a
través de fábricas de `LocalRepositoriesImpl.kt`.

**Bloqueo funcional actual:** las implementaciones conectadas son stubs:

- `observe()` devuelve `flow { }`;
- `get()` devuelve `null`;
- `save()`, `update()` y `delete()` no hacen nada.

Por tanto, no hay persistencia funcional de destinos, operaciones, contextos ni
comprobantes en el grafo productivo. La existencia de interfaces de dominio,
stores de perfil o pruebas con repositorios falsos no equivale a persistencia
real. Estas implementaciones deben sustituirse por adaptadores locales
persistentes y probarse antes de declarar terminado el modo local-only.

También hay otros límites concretos:

- `legacyLocalProfileIdOrNull()` devuelve siempre `null`; no hay una
  migración activa de datos heredados al namespace local.
- En iOS, `platformComprobanteFileStore()` y
  `platformImportPayloadStore()` son no-op: no guardan ni recuperan bytes.
- La integración de PIN en iOS utiliza un hasher y una fuente de aleatoriedad
  provisionales, descritos en §6.

No documentar migración, persistencia o protección multiplataforma como
implementadas hasta que existan adaptadores reales y pruebas que ejerciten el
almacenamiento de extremo a extremo.

## 8. Hosts de plataforma

**Android.** `androidApp/` contiene lifecycle, `Activity`, intents, permisos,
cámara/picker, Sharesheet, `FileProvider` e inicialización de dependencias
Android. La persistencia de ficheros Android vive en adaptadores de
`feature/destinations/data`.

**iOS.** `iosApp/` es el host SwiftUI/Xcode y los boundaries nativos de iOS.
Que los targets Kotlin compilen no demuestra que PIN, comprobantes, importación
o almacenamiento funcionen en runtime. Las implementaciones provisionales
enumeradas en §§6–7 deben resolverse antes de considerar iOS listo.

Regla: ningún host define reglas de negocio. Las reglas permanecen en dominio;
los hosts solo proporcionan capacidades nativas.

## 9. Límites de seguridad conocidos

- Los datos no están cifrados en reposo con el PIN.
- La implementación iOS actual del hasher y la aleatoriedad es insegura y no
  debe usarse en producción.
- Los repositorios locales no persisten datos; no prometer durabilidad.
- No hay backend ni sincronización. La pérdida del dispositivo no tiene
  recuperación remota.
- El PIN no tiene canal de recuperación.
- La biometría nativa no está conectada al flujo productivo.

## 10. Decisiones vigentes

- [ADR-0069](07-decisiones/ADR-0069-purga-supabase-modo-offline.md): alcance
  local-only; elimina cuenta, backend y sincronización.
- [ADR-0016](07-decisiones/ADR-0016-identidad-local-sin-cuenta.md): conserva las
  decisiones de perfil local y PIN; sus secciones de cuenta/nube quedaron
  supersedidas por ADR-0069.
- [ADR-0063](07-decisiones/ADR-0063-diseno-sistema-spec-first.md): Design System
  spec-first.
