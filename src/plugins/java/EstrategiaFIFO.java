// Sin package: el EstrategiaDiscoverer carga las clases por nombre simple desde un directorio.
// Se compila con la tarea de Gradle compilarEstrategias (ver build.gradle), no con main.
import java.util.List;

import pp2.kyu.EstrategiaDespacho;
import pp2.kyu.Recurso;
import pp2.kyu.Turno;

/**
 * Estrategia de despacho en orden de llegada (FIFO).
 * Asigna el turno al primer recurso disponible.
 */
public class EstrategiaFIFO implements EstrategiaDespacho {

	@Override
	public String getNombre() {
		return "FIFO";
	}

	@Override
	public Recurso despacharTurno(List<Recurso> recursos, Turno turno) {
		if (recursos == null || turno == null) {
			return null;
		}
		for (Recurso recurso : recursos) {
			if (recurso != null && recurso.estaDisponible()) {
				return recurso;
			}
		}
		return null;
	}

	@Override
	public String toString() {
		return getNombre();
	}
}
