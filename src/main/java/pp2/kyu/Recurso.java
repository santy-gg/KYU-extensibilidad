package pp2.kyu;

import java.util.Objects;

public class Recurso {

	private final String id;
	private boolean disponible;

	public Recurso(String id) {
		this(id, true);
	}

	public Recurso(String id, boolean disponible) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("El id del recurso no puede ser nulo ni vacío");
		}
		this.id = id;
		this.disponible = disponible;
	}

	public String getId() {
		return id;
	}

	public boolean estaDisponible() {
		return disponible;
	}

	public boolean isDisponible() {
		return estaDisponible();
	}

	public void ocupar() {
		this.disponible = false;
	}

	public void liberar() {
		this.disponible = true;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Recurso recurso = (Recurso) o;
		return Objects.equals(id, recurso.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public String toString() {
		return "Recurso{" + "id='" + id + '\'' + ", disponible=" + disponible + '}';
	}
}
