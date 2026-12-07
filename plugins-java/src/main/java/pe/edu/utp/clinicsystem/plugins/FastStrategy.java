package pe.edu.utp.clinicsystem.plugins;

import java.util.Comparator;
import java.util.List;

import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.plugin.AbstractStrategy;
import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.StrategyPlugin;

/**
 * Plugin rápido: ordena por fecha y hora sin validar. Pensado para colas muy
 * grandes con datos confiables. Si recibe datos corruptos falla y el motor
 * adaptativo recurre al plugin seguro.
 */
@StrategyPlugin(id = "fast", language = "Java",
        description = "Orden FIFO por fecha y hora, sin validación (prioriza velocidad)")
public class FastStrategy extends AbstractStrategy<List<TurnoPaciente>, List<TurnoPaciente>> {

    public FastStrategy() {
        super("fast");
    }

    @Override
    public boolean supports(Context c) {
        return true;
    }

    @Override
    protected List<TurnoPaciente> doExecute(List<TurnoPaciente> input, List<String> avisos) {
        return input.stream()
                .sorted(Comparator.comparing(TurnoPaciente::getFecha)
                        .thenComparing(TurnoPaciente::getHora))
                .toList();
    }

    @Override
    protected String resumen(List<TurnoPaciente> salida) {
        return "Cola ordenada por llegada: " + salida.size() + " turnos";
    }
}
