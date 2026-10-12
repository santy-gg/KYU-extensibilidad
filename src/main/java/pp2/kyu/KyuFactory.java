package pp2.kyu;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

public class KyuFactory {

	public static final String DEFAULT_CONFIG_PATH = "config.properties";
	public static final String DEFAULT_DISCOVERY_PATH = "plugins";
	public static final String DEFAULT_ESTRATEGIA = "FIFO";

	public static KYU create() throws IOException {
		return create(null);
	}

	public static KYU create(String rutaConfig) throws IOException {
		Properties config = loadConfig(rutaConfig);

		List<EstrategiaDespacho> estrategias =
				new EstrategiaDiscoverer().discover(config.getProperty("discoveryPath"));

		String criterio = config.getProperty("estrategia", config.getProperty("criterio", DEFAULT_ESTRATEGIA));
		EstrategiaDespacho estrategia = new SelectorEstrategia().seleccionarEstrategia(criterio, estrategias);

		return new KYU(new CoordinadorDespacho(estrategia));
	}

	static Properties loadConfig(String rutaConfig)
			throws FileNotFoundException, IllegalArgumentException {
		Properties result = new Properties();

		if (rutaConfig == null) {
			if (Files.isRegularFile(Paths.get(DEFAULT_CONFIG_PATH))) {
				rutaConfig = DEFAULT_CONFIG_PATH;
			} else {
				try (InputStream in = KyuFactory.class.getClassLoader().getResourceAsStream(DEFAULT_CONFIG_PATH)) {
					if (in != null) {
						result.load(in);
						result.putIfAbsent("discoveryPath", DEFAULT_DISCOVERY_PATH);
						return result;
					}
				} catch (IOException ignored) {
				}
				result.setProperty("discoveryPath", DEFAULT_DISCOVERY_PATH);
				result.setProperty("estrategia", DEFAULT_ESTRATEGIA);
				return result;
			}
		}

		Path path = Paths.get(rutaConfig);
		if (Files.isDirectory(path)) {
			result.setProperty("discoveryPath", rutaConfig);
			result.setProperty("estrategia", DEFAULT_ESTRATEGIA);
			return result;
		}

		if (Files.exists(path) && !rutaConfig.endsWith(".properties") && !rutaConfig.endsWith(".props")) {
			throw new IllegalArgumentException(rutaConfig);
		}

		try (FileReader reader = new FileReader(rutaConfig)) {
			result.load(reader);
		} catch (FileNotFoundException e) {
			throw e;
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		result.putIfAbsent("discoveryPath", DEFAULT_DISCOVERY_PATH);
		resolverRutaRelativa(result, path);
		return result;
	}

	/**
	 * Un discoveryPath relativo se interpreta respecto del directorio del archivo
	 * de configuración, no del directorio de trabajo del proceso.
	 */
	private static void resolverRutaRelativa(Properties config, Path archivoConfig) {
		Path destino = Paths.get(config.getProperty("discoveryPath"));
		if (destino.isAbsolute()) {
			return;
		}
		Path base = archivoConfig.toAbsolutePath().getParent();
		if (base != null) {
			config.setProperty("discoveryPath", base.resolve(destino).normalize().toString());
		}
	}
}
