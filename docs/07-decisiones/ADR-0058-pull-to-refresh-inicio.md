# ADR-0058 — Pull-to-refresh en Inicio (S01)

**Estado:** ACEPTADO — 2026-12-08  
**Relacionado:** ADR-0063, ADR-0056, ADR-0016 (identidad local sin cuenta), arquitectura §8 (cola de sincronización).

## 1. Contexto

`AqPullToRefresh` en `DestinationsScreen` llamaba a `onAction(DestinationAction.Search(state.query))`, que solo reaplica el filtro de búsqueda sin sincronizar nada (D9). Además, el gesto debía funcionar dentro del contenedor de scroll resultante tras la migración a `LazyColumn` (D8).

La sincronización es continua y automática a través de `SyncRecoveryCoordinator` (drena la cola de mutaciones hacia Supabase solo cuando hay cuenta conectada; sin cuenta no hay cola remota que drenar).

## 2. Decisión

El gesto de pull-to-refresh fuerza una **recarga de datos locales** (`DestinationAction.Search(state.query)`), que refleja el espejo de sincronización continua cuando hay cuenta/nube y recarga datos locales cuando no. El drenado de la cola lo gestiona `SyncRecoveryCoordinator` de forma continua; el gesto no lo reemplaza ni lo dispara explícitamente, ya que la sincronización es continua y no un evento bajo demanda del usuario.

Se documenta así (ADR-0058) para evitar la expectativa de que PTR "sincronice ahora" de forma puntual: la sincronización es continua, el gesto refresca la vista local con feedback `Cargando` y funciona dentro del `LazyColumn` resultante (verificación de geometría en `LayoutReferenceTest`).

## 3. Consecuencias

- PTR en Inicio recarga los datos locales con feedback `Cargando` y `isRefreshing`, dentro del `LazyColumn` virtualizado.
- Con cuenta conectada, los datos ya espejados por `SyncRecoveryCoordinator` se ven reflejados tras el refresco.
- Sin cuenta, se recargan los datos locales (comportamiento idéntico al anterior, ahora con feedback visual correcto).
- El gesto funciona dentro del contenedor de scroll del `LazyColumn` (AqPullToRefresh envía la lista completa).
