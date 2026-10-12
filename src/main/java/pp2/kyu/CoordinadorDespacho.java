package pp2.kyu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CoordinadorDespacho {

	private final List<Recurso> recursos = new ArrayList<>();
	private final Map<Recurso, Turno> asignaciones = new LinkedHashMap<>();
	private final EstrategiaDespacho estrategia;

	public CoordinadorDespacho(EstrategiaDespacho estrategia) {
		this.estrategia = Objects.requireNonNull(estrategia, "La estrategia no puede ser nula");
	}

	public void registrarRecurso(String idRecurso) {
		if (idRecurso == null || idRecurso.isBlank()) {
			throw new IllegalArgumentException("El id del recurso no puede ser nulo ni vacío");
		}
		registrarRecurso(new Recurso(idRecurso));
	}

	public void registrarRecurso(Recurso recurso) {
		Objects.requireNonNull(recurso, "El recurso no puede ser nulo");
		recursos.add(recurso);
	}

	public boolean asignar(Turno turno) {
		if (turno == null) {
			return false;
		}

		Recurso recursoAsignado = estrategia.despacharTurno(recursos, turno);
		if (recursoAsignado != null && recursoAsignado.estaDisponible()) {
			recursoAsignado.ocupar();
			asignaciones.put(recursoAsignado, turno);
			if (turno.estaEnEspera()) {
				turno.cambiarEstado();
			}
			return true;
		}
		return false;
	}

	public Turno liberar(Recurso recurso) {
		if (recurso == null) {
			return null;
		}
		recurso.liberar();
		return asignaciones.remove(recurso);
	}

	public Turno liberar(String idRecurso) {
		for (Recurso r : recursos) {
			if (r.getId().equals(idRecurso)) {
				return liberar(r);
			}
		}
		return null;
	}

	public List<Recurso> getRecursos() {
		return Collections.unmodifiableList(recursos);
	}

	public Map<Recurso, Turno> getAsignaciones() {
		return Collections.unmodifiableMap(asignaciones);
	}

	public EstrategiaDespacho getEstrategia() {
		return estrategia;
	}
}
