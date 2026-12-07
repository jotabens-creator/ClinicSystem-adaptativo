package pe.edu.utp.clinicsystem.adaptive;

import java.util.List;
import java.util.function.BooleanSupplier;

import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.model.ValidadorTurno;
import pe.edu.utp.clinicsystem.plugin.Context;

/**
 * Monitor de la cola de atención. Mide dos métricas:
 * <ol>
 *   <li>carga: cantidad de turnos en cola;</li>
 *   <li>error: proporción de turnos con datos inválidos.</li>
 * </ol>
 * El modo precisión lo decide el usuario y se consulta en cada medición.
 */
public class TurnoMonitor implements Monitor<List<TurnoPaciente>> {

    private final BooleanSupplier modoPrecision;

    public TurnoMonitor(BooleanSupplier modoPrecision) {
        this.modoPrecision = modoPrecision;
    }

    @Override
    public Context measure(List<TurnoPaciente> turnos) {
        int total = turnos.size();
        long invalidos = turnos.stream()
                .filter(t -> !ValidadorTurno.esValido(t))
                .count();
        double tasa = total == 0 ? 0.0 : (double) invalidos / total;
        return new Context(total, tasa, modoPrecision.getAsBoolean());
    }
}
