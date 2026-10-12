package pp2.kyu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class KYU {

	private final List<Turno> turnos = new ArrayList<>();
	private final CoordinadorDespacho coordinador;

	public KYU(CoordinadorDespacho coordinador) {
		this.coordinador = Objects.requireNonNull(coordinador, "El coordinador no puede ser nulo");
	}

	public void agregarTurno(String idTurno) {
		if (idTurno == null || idTurno.isBlank()) {
			throw new IllegalArgumentException("El id del turno no puede ser nulo ni vacío");
		}
		turnos.add(new Turno(idTurno));
	}

	public void agregarTurno(Turno turno) {
		Objects.requireNonNull(turno, "El turno no puede ser nulo");
		turnos.add(turno);
	}

	public void registrarRecurso(String idRecurso) {
		coordinador.registrarRecurso(idRecurso);
	}

	public void registrarRecurso(Recurso recurso) {
		coordinador.registrarRecurso(recurso);
	}

	public List<Turno> getTurnosEnEspera() {
		return turnos.stream().filter(Turno::estaEnEspera).toList();
	}

	public List<Turno> despachar() {
		List<Turno> despachados = new ArrayList<>();
		for (Turno turno : getTurnosEnEspera()) {
			if (coordinador.asignar(turno)) {
				despachados.add(turno);
			}
		}
		return Collections.unmodifiableList(despachados);
	}

	public List<Turno> despachar(Predicate<Turno> confirmador) {
		List<Turno> despachados = new ArrayList<>();
		for (Turno turno : getTurnosEnEspera()) {
			if (confirmador != null && confirmador.test(turno)) {
				turno.confirmar();
			}
			if (coordinador.asignar(turno)) {
				despachados.add(turno);
			}
		}
		return Collections.unmodifiableList(despachados);
	}

	public CoordinadorDespacho getCoordinador() {
		return coordinador;
	}

	public List<Turno> getTurnos() {
		return Collections.unmodifiableList(turnos);
	}
}
