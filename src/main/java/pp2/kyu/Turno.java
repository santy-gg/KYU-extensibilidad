package pp2.kyu;

import java.util.Objects;

public class Turno {

	private final String id;
	private boolean enEspera;
	private boolean confirmado;

	public Turno(String id) {
		this(id, true);
	}

	public Turno(String id, boolean enEspera) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("El id del turno no puede ser nulo ni vacío");
		}
		this.id = id;
		this.enEspera = enEspera;
		this.confirmado = false;
	}

	public String getId() {
		return id;
	}

	public boolean estaEnEspera() {
		return enEspera;
	}

	public boolean isEnEspera() {
		return estaEnEspera();
	}

	public void cambiarEstado() {
		this.enEspera = !this.enEspera;
	}

	public void confirmar() {
		this.confirmado = true;
	}

	public boolean estaConfirmado() {
		return confirmado;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Turno turno = (Turno) o;
		return Objects.equals(id, turno.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return "Turno{" + "id='" + id + '\'' + ", enEspera=" + enEspera + ", confirmado=" + confirmado + '}';
	}
}
