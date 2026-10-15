# Iteración 0

## Estrategias de despacho como extensiones de `kyu-core`

Este proyecto consume `com.ungs.kyu:kyu-core` para el modelo, el descubrimiento,
la selección y el despacho. `src/main/java` contiene únicamente implementaciones
de `model.EstrategiaDespacho`:

- `EstrategiaDirecta`: asigna el primer recurso disponible.
- `EstrategiaConfirmacion`: solicita confirmación antes de asignar un recurso.

Las clases del core (`KYU`, `KyuFactory`, `EstrategiaDiscoverer`,
`CoordinadorDespacho`, `Recurso` y `Turno`) pertenecen a `kyu-core`.
