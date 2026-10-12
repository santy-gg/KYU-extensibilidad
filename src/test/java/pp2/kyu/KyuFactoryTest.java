package pp2.kyu;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests de aceptación de US 0: "Quiero extender la aplicación con una nueva
 * estrategia de despacho".
 *
 * Los fixtures (src/test/resources/fixtures) son carpetas con .class compilados
 * por las tareas de Gradle compilarFixture*. Se buscan subiendo desde el directorio
 * de trabajo (y desde donde están compiladas las clases de test), así que no
 * importa desde dónde ejecute el IDE los tests.
 */
class KyuFactoryTest {

	static Path fixtures;

	@TempDir
	Path tmp;

	@BeforeAll
	static void ubicarFixtures() throws Exception {
		Path[] inicios = {
			Paths.get("").toAbsolutePath(),
			Paths.get(KyuFactoryTest.class.getProtectionDomain()
				.getCodeSource().getLocation().toURI())
		};
		for (Path inicio : inicios) {
			for (Path p = inicio; p != null; p = p.getParent()) {
				Path candidatoTest = p.resolve("fixtures");
				if (Files.isDirectory(candidatoTest) && Files.exists(candidatoTest.resolve("estrategia_simple/EstrategiaFIFO.class"))) {
					fixtures = candidatoTest;
					return;
				}
				Path candidatoSrc = p.resolve("src/test/resources/fixtures");
				if (Files.isDirectory(candidatoSrc) && Files.exists(candidatoSrc.resolve("estrategia_simple/EstrategiaFIFO.class"))) {
					fixtures = candidatoSrc;
					return;
				}
			}
		}
		fail("No se encontró el directorio de fixtures");
	}

	String f(String nombre) { return fixtures.resolve(nombre).toString(); }

	/** Escribe tmp/config.properties; store() escapa las barras de las rutas de Windows. */
	String config(String discoveryPath, String estrategia) throws IOException {
		Properties p = new Properties();
		p.setProperty("discoveryPath", discoveryPath);
		if (estrategia != null) p.setProperty("estrategia", estrategia);
		Path archivo = tmp.resolve("config.properties");
		try (Writer w = Files.newBufferedWriter(archivo)) {
			p.store(w, null);
		}
		return archivo.toString();
	}

	String nombreDe(KYU kyu) {
		return kyu.getCoordinador().getEstrategia().getNombre();
	}

	@Test
	void CA1UbicacionInexistente() {
		assertThrows(FileNotFoundException.class,
			() -> KyuFactory.create(f("ubicacion_inexistente")));
	}

	@Test
	void CA2UbicacionInvalida() {
		assertThrows(IllegalArgumentException.class,
			() -> KyuFactory.create(f("archivo.txt")));
	}

	// CA3 a CA6: sobre el descubrimiento, lo que se descubre es la lista de estrategias.

	List<EstrategiaDespacho> descubrir(String fixture) throws Exception {
		return new EstrategiaDiscoverer().discover(f(fixture));
	}

	@Test
	void CA3UbicacionVacia() throws Exception {
		assertTrue(descubrir("ubicacion_vacia").isEmpty());
	}

	@Test
	void CA4NoEsEstrategia() throws Exception {
		// image.gif se ignora: no es error, simplemente no es una estrategia
		assertTrue(descubrir("no_es_estrategia").isEmpty());
	}

	@Test
	void CA5EstrategiaSimple() throws Exception {
		assertEquals("[FIFO]", descubrir("estrategia_simple").toString());
	}

	@Test
	void CA6EstrategiasMultiples() throws Exception {
		// image.gif se saltea
		assertEquals("[ConConfirmacion, FIFO]", descubrir("estrategias_multiples").toString());
	}

	// --- Lo que agrega KYU: elegir UNA estrategia -----------------------------------

	@Test
	void kyuSinEstrategiasFalla() {
		// La it0 admite cero plugins; una KYU necesita exactamente una estrategia
		assertThrows(IllegalStateException.class,
			() -> KyuFactory.create(f("ubicacion_vacia")));
		assertThrows(IllegalStateException.class,
			() -> KyuFactory.create(f("no_es_estrategia")));
	}

	@Test
	void kyuConEstrategiaSimple() throws Exception {
		assertEquals("FIFO", nombreDe(KyuFactory.create(f("estrategia_simple"))));
	}

	@Test
	void seleccionaPorCriterioDeLaConfiguracion() throws Exception {
		KYU kyu = KyuFactory.create(config(f("estrategias_multiples"), "ConConfirmacion"));
		assertEquals("ConConfirmacion", nombreDe(kyu));
	}

	@Test
	void sinCriterioUsaElPorDefecto() throws Exception {
		// Pasando solo el directorio no hay criterio: se usa DEFAULT_ESTRATEGIA (FIFO)
		KYU kyu = KyuFactory.create(f("estrategias_multiples"));
		assertEquals(KyuFactory.DEFAULT_ESTRATEGIA, nombreDe(kyu));
	}

	@Test
	void CA7CriterioInexistente() {
		assertThrows(IllegalArgumentException.class,
			() -> KyuFactory.create(config(f("estrategias_multiples"), "no-existe")));
	}

	// --- Configuración -----------------------------------------------------------

	@Test
	void rutaRelativaSeResuelveContraElDirectorioDelConfig() throws Exception {
		// plugins "al lado" del config, sin importar el directorio de trabajo
		Path plugins = Files.createDirectory(tmp.resolve("mis-plugins"));
		try (Stream<Path> clases = Files.list(fixtures.resolve("estrategias_multiples"))) {
			for (Path clase : clases.filter(p -> p.toString().endsWith(".class")).toList()) {
				Files.copy(clase, plugins.resolve(clase.getFileName()));
			}
		}
		KYU kyu = KyuFactory.create(config("mis-plugins", "ConConfirmacion"));
		assertEquals("ConConfirmacion", nombreDe(kyu));
	}

	@Test
	void selectorRechazaNombresDuplicados() {
		// Dos plugins con el mismo nombre: error explícito, no se pisa uno al otro
		EstrategiaDespacho a = estrategiaLlamada("X");
		EstrategiaDespacho b = estrategiaLlamada("X");
		assertThrows(IllegalStateException.class,
			() -> new SelectorEstrategia().seleccionarEstrategia("X", List.of(a, b)));
	}

	static EstrategiaDespacho estrategiaLlamada(String nombre) {
		return new EstrategiaDespacho() {
			public String getNombre() { return nombre; }
			public Recurso despacharTurno(List<Recurso> recursos, Turno turno) { return null; }
		};
	}

	// --- Comportamiento de las estrategias --------------------------------------

	@Test
	void fifoAsignaAlPrimerRecursoDisponible() throws Exception {
		KYU kyu = KyuFactory.create(f("estrategia_simple"));
		kyu.registrarRecurso("R1");
		kyu.agregarTurno("A");
		kyu.agregarTurno("B");

		List<Turno> despachados = kyu.despachar();

		assertEquals(List.of("A"), despachados.stream().map(Turno::getId).toList());
		assertEquals(List.of("B"), kyu.getTurnosEnEspera().stream().map(Turno::getId).toList());
	}

	@Test
	void conConfirmacionNoDespachaSinConfirmar() throws Exception {
		KYU kyu = KyuFactory.create(config(f("estrategias_multiples"), "ConConfirmacion"));
		kyu.registrarRecurso("R1");
		kyu.agregarTurno("A");

		assertTrue(kyu.despachar().isEmpty());
		assertEquals(1, kyu.getTurnosEnEspera().size());

		// Ahora el usuario confirma que está en la fila
		List<Turno> despachados = kyu.despachar(turno -> true);
		assertEquals(List.of("A"), despachados.stream().map(Turno::getId).toList());
	}

}
