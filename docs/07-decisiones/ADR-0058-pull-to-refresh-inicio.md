# ADR-0058 — Pull-to-refresh en Inicio (S01)

**Estado:** ACEPTADO — 2026-12-08
**Relacionado:** ADR-0016, ADR-0056, ADR-0063.

## Contexto

La sincronización es continua y automática: `SyncRecoveryCoordinator` drena la cola de mutaciones hacia Supabase solo cuando hay cuenta conectada. El pull-to-refresh de Inicio solo reaplicaba el filtro de búsqueda, sin feedback correcto ni funcionamiento fiable dentro del `LazyColumn`.

## Decisión

El gesto **recarga los datos locales** (`DestinationAction.Search(state.query)`) con feedback `Cargando` (`isRefreshing`) y funciona dentro del `LazyColumn`. No dispara ni reemplaza la sincronización: con cuenta, la vista refleja lo ya espejado por `SyncRecoveryCoordinator`; sin cuenta, recarga datos locales.

## Consecuencias

Se evita la expectativa de que el gesto «sincronice ahora». La geometría del gesto dentro de la lista virtualizada la verifica `LayoutReferenceTest`.
