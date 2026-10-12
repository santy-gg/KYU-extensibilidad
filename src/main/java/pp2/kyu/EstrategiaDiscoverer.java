package pp2.kyu;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Descubre las estrategias de despacho disponibles en un directorio de plugins.
 *
 * Carga por reflexión cada .class del directorio que implemente
 * {@link EstrategiaDespacho} y la instancia con su constructor sin argumentos.
 * Los archivos que no son clases (.gif, .txt, etc.) o que no son estrategias
 * se ignoran. El resultado queda ordenado por nombre de clase.
 */
public class EstrategiaDiscoverer {

	public List<EstrategiaDespacho> discover(String ruta) throws FileNotFoundException {
		File target = new File(ruta);
		if (!target.exists())
			throw new FileNotFoundException(ruta);
		if (!target.isDirectory())
			throw new IllegalArgumentException(ruta);

		URL[] cp = null;
		try {
			cp = new URL[] { target.toURI().toURL() };
		} catch (MalformedURLException e) {
			throw new RuntimeException(e);
		}
		try (URLClassLoader cl = new URLClassLoader(cp)) {
			return discover(target, cl);
		} catch (ClassNotFoundException e) {
			System.err.println("user.dir: " + System.getProperty("user.dir"));
			System.err.println("path: " + ruta);
			System.err.println("classpath: ");
			for (URL it : cp)
				System.err.println(" - " + it);
			throw new RuntimeException(e);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private List<EstrategiaDespacho> discover(File target, ClassLoader cl) throws ClassNotFoundException {
		List<EstrategiaDespacho> result = new ArrayList<>();
		for (File f : target.listFiles()) {
			if (!f.getName().endsWith(".class"))
				continue;
			Class<?> cls = null;
			try {
				cls = cl.loadClass(f.getName().replace(".class", ""));
			} catch (ClassNotFoundException e) {
				System.err.println("filename: " + f.getName());
				throw e;
			}
			if (!EstrategiaDespacho.class.isAssignableFrom(cls))
				continue;
			try {
				result.add((EstrategiaDespacho) cls.getConstructor().newInstance());
			} catch (Exception e) {
				System.err.println("No se pudo instanciar la estrategia " + cls.getName());
				e.printStackTrace();
			}
		}
		result.sort(Comparator.comparing(e -> e.getClass().getName()));
		return result;
	}
}
