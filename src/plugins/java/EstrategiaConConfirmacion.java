// Sin package: el EstrategiaDiscoverer carga las clases por nombre simple desde un directorio.
// Se compila con la tarea de Gradle compilarEstrategias (ver build.gradle), no con main.
import java.util.List;
import java.util.function.Predicate;

import pp2.kyu.EstrategiaDespacho;
import pp2.kyu.Recurso;
import pp2.kyu.Turno;

/**
 * Estrategia de despacho con confirmación.
 * El turno solo se asigna a un recurso si el usuario ha confirmado su presencia.
 */
public class EstrategiaConConfirmacion implements EstrategiaDespacho {

	private final Predicate<Turno> validadorConfirmacion;

	// El EstrategiaDiscoverer instancia por reflexión con el constructor sin argumentos.
	public EstrategiaConConfirmacion() {
		this(Turno::estaConfirmado);
	}

	public EstrategiaConConfirmacion(Predicate<Turno> validadorConfirmacion) {
		this.validadorConfirmacion = (validadorConfirmacion != null) ? validadorConfirmacion : Turno::estaConfirmado;
	}

	@Override
	public String getNombre() {
		return "ConConfirmacion";
	}

	@Override
	public Recurso despacharTurno(List<Recurso> recursos, Turno turno) {
		if (recursos == null || turno == null) {
			return null;
		}
		// Requiere que el turno confirme presencia
		if (!validadorConfirmacion.test(turno)) {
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
