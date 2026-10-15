
import model.Recurso;
import model.Turno;
import model.EstrategiaDespacho;
import java.util.List;

/**
 * Estrategia por defecto: asigna al primer recurso que se encuentre disponible.
 */
public class EstrategiaDirecta implements EstrategiaDespacho {

    public static final String NOMBRE = "DIRECTA";

    @Override
    public Recurso despacharTurno(List<Recurso> recursos, Turno turno) {
        if (recursos == null || turno == null) {
            return null;
        }
        for (Recurso recurso : recursos) {
            if (recurso.estaDisponible()) {
                return recurso;
            }
        }
        return null;
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}