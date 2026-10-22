import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.CoordinadorDespacho;
import model.EstrategiaDespacho;
import model.EstrategiaDiscoverer;
import model.KYU;
import model.KyuFactory;

class KYUExtensionsTest {

	private CoordinadorDespacho coordinador;
	
	@BeforeEach
    void setUp() {

        coordinador = new CoordinadorDespacho(new EstrategiaDirecta());
    }
	
	@TempDir
	Path tmp;

	@Test
	void CA1UbicacionInexistente() {
		assertThrows(FileNotFoundException.class,
				() -> new KyuFactory().createKyu(tmp.resolve("ubicacion-inexistente").toString(), coordinador));
	}

	@Test
	void CA2UbicacionInvalida() throws IOException {
		Path archivo = Files.createFile(tmp.resolve("archivo.txt"));

		assertThrows(IllegalArgumentException.class,
				() -> new KyuFactory().createKyu(archivo.toString(), coordinador));
	}

	@Test
	void CA3UbicacionVacia() throws Exception {
		Path plugins = Files.createDirectory(tmp.resolve("ubicacion_vacia"));

		assertTrue(descubrir(plugins).isEmpty());
	}

	@Test
	void CA4NoEsExtension() throws Exception {
		Path plugins = Files.createDirectory(tmp.resolve("no_es_extension"));
		Files.createFile(plugins.resolve("image.gif"));

		assertTrue(descubrir(plugins).isEmpty());
	}

	@Test
	void CA5ExtensionSimple() throws Exception {
		Path plugins = Files.createDirectory(tmp.resolve("extension_simple"));
		copiarImplementacion(EstrategiaDirecta.class, plugins);

		assertEquals("[DIRECTA]", nombres(descubrir(plugins)));
	}

	@Test
	void CA6ExtensionesMultiples() throws Exception {
		Path plugins = Files.createDirectory(tmp.resolve("extensiones_multiples"));
		copiarImplementacion(EstrategiaConfirmacion.class, plugins);
		copiarImplementacion(EstrategiaDirecta.class, plugins);
		Files.createFile(plugins.resolve("image.gif"));

		assertEquals("[CONFIRMACION, DIRECTA]", nombres(descubrir(plugins)));
	}

	private Set<EstrategiaDespacho> descubrir(Path plugins) throws FileNotFoundException {
		return new EstrategiaDiscoverer().discover(plugins.toString());
	}

	private String nombres(Set<EstrategiaDespacho> estrategias) {
		return estrategias.stream()
				.map(EstrategiaDespacho::getNombre)
				.sorted()
				.toList()
				.toString();
	}

	private void copiarImplementacion(Class<?> implementacion, Path destino)
			throws IOException, URISyntaxException {
		Path directorioClases = Path.of(
				implementacion.getProtectionDomain().getCodeSource().getLocation().toURI());
		Files.copy(directorioClases.resolve(implementacion.getSimpleName() + ".class"),
				destino.resolve(implementacion.getSimpleName() + ".class"));
	}
}
