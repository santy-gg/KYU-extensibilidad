package pp2.kyu;

import java.util.List;

/**
 * Interfaz de extensión para las estrategias de despacho de turnos en KYU.
 */
public interface EstrategiaDespacho {

	/**
	 * Retorna el nombre identificador de la estrategia (ej. "FIFO", "ConConfirmacion").
	 */
	String getNombre();

	/**
	 * Evalúa los recursos coordinados y el turno, seleccionando el recurso adecuado para despacharlo.
	 * 
	 * @param recursos lista de recursos coordinados disponibles y ocupados.
	 * @param turno el turno a despachar.
	 * @return el Recurso asignado, o null si no se puede despachar (ej. sin disponibilidad o no confirma).
	 */
	Recurso despacharTurno(List<Recurso> recursos, Turno turno);
}
