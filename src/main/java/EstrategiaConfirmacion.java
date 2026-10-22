import model.Recurso;
import model.Turno;
import model.TurnoRechazadoException;
import model.EstrategiaDespacho;

import javax.swing.JOptionPane;
import java.util.List;

public class EstrategiaConfirmacion implements EstrategiaDespacho {

    public static final String NOMBRE = "CONFIRMACION";

    @Override
    public Recurso despacharTurno(List<Recurso> recursos, Turno turno) throws TurnoRechazadoException {
        if (recursos == null || turno == null) {
            return null;
        }

        boolean hayRecursoLibre = recursos.stream().anyMatch(Recurso::estaDisponible);
        if (!hayRecursoLibre) {
            return null;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                null,
                "Turno " + turno.getId() + ": ¿Confirmar presencia?",
                "Confirmación de Turno",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
        	throw new TurnoRechazadoException("El turno " + turno.getId() + " no confirmó asistencia.");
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