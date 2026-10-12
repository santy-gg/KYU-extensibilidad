package pp2.kyu;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class SelectorEstrategia {

	/**
	 * Selecciona una estrategia de la lista en base al criterio (nombre de la estrategia).
	 *
	 * @param criterio nombre identificador de la estrategia buscada.
	 * @param estrategias lista de estrategias candidatas disponibles.
	 * @return la estrategia seleccionada.
	 * @throws IllegalArgumentException si no se encuentra la estrategia o si los argumentos son inválidos.
	 * @throws IllegalStateException si no hay ninguna estrategia disponible o si existen múltiples
	 *         estrategias con el mismo nombre.
	 */
	public EstrategiaDespacho seleccionarEstrategia(String criterio, List<EstrategiaDespacho> estrategias) {
		if (criterio == null || criterio.isBlank()) {
			throw new IllegalArgumentException("El criterio de selección no puede ser nulo ni vacío");
		}
		Objects.requireNonNull(estrategias, "La lista de estrategias no puede ser nula");
		if (estrategias.isEmpty()) {
			throw new IllegalStateException("No se descubrió ninguna estrategia de despacho");
		}

		String criterioNormalizado = criterio.trim().toLowerCase(Locale.ROOT);
		List<EstrategiaDespacho> candidatas = estrategias.stream()
				.filter(Objects::nonNull)
				.filter(estrategia -> estrategia.getNombre().trim().toLowerCase(Locale.ROOT)
						.equals(criterioNormalizado))
				.toList();

		if (candidatas.size() == 1) {
			return candidatas.get(0);
		}
		if (candidatas.size() > 1) {
			throw new IllegalStateException("Hay más de una estrategia con el nombre: " + criterio);
		}

		String disponibles = estrategias.stream()
				.filter(Objects::nonNull)
				.map(EstrategiaDespacho::getNombre)
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList()
				.toString();

		throw new IllegalArgumentException(
				"No se encontró la estrategia '" + criterio + "'. Disponibles: " + disponibles);
	}
}
