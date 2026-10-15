import model.Recurso;
import model.Turno;
import model.EstrategiaDespacho;

import javax.swing.JOptionPane;
import java.util.List;

public class EstrategiaConfirmacion implements EstrategiaDespacho {

    public static final String NOMBRE = "CONFIRMACION";

    @Override
    public Recurso despacharTurno(List<Recurso> recursos, Turno turno) {
        if (recursos == null || turno == null) {
            return null;
        }

        // 1. Verifica si hay al menos un recurso libre antes de preguntar
        boolean hayRecursoLibre = recursos.stream().anyMatch(Recurso::estaDisponible);
        if (!hayRecursoLibre) {
            return null;
        }

        // 2. Interacción con el usuario: ventana emergente de confirmación
        int respuesta = JOptionPane.showConfirmDialog(
                null,
                "¿Confirma la presencia y atención para el turno " + turno.getId() + "?",
                "Confirmación de Turno",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        // Si el usuario presiona "No" o cierra la ventana, se rechaza el despacho
        if (respuesta != JOptionPane.YES_OPTION) {
            return null;
        }

        // 3. Si confirmó, asigna el primer recurso disponible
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