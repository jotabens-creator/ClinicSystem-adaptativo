package pe.edu.utp.clinicsystem.plugins;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.model.ValidadorTurno;
import pe.edu.utp.clinicsystem.plugin.AbstractStrategy;
import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.StrategyPlugin;

/**
 * Plugin seguro: valida cada turno, descarta inválidos y duplicados, y ordena
 * por fecha, hora e id. Informa lo descartado como advertencias.
 */
@StrategyPlugin(id = "safe", language = "Java",
        description = "Valida, elimina duplicados y ordena por fecha y hora (prioriza seguridad)")
public class SafeStrategy extends AbstractStrategy<List<TurnoPaciente>, List<TurnoPaciente>> {

    public SafeStrategy() {
        super("safe");
    }

    @Override
    public boolean supports(Context c) {
        return true;
    }

    @Override
    protected List<TurnoPaciente> doExecute(List<TurnoPaciente> input, List<String> avisos) {
        Map<Integer, TurnoPaciente> unicos = new LinkedHashMap<>();
        int invalidos = 0;
        int duplicados = 0;

        for (TurnoPaciente turno : input) {
            if (!ValidadorTurno.esValido(turno)) {
                invalidos++;
            } else if (unicos.putIfAbsent(turno.getCitaId(), turno) != null) {
                duplicados++;
            }
        }

        if (invalidos > 0) {
            avisos.add("Turnos inválidos descartados: " + invalidos);
        }
        if (duplicados > 0) {
            avisos.add("Turnos duplicados descartados: " + duplicados);
        }

        return unicos.values().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(TurnoPaciente::getFecha)
                        .thenComparing(TurnoPaciente::getHora)
                        .thenComparingInt(TurnoPaciente::getCitaId))
                .toList();
    }

    @Override
    protected String resumen(List<TurnoPaciente> salida) {
        return "Cola validada: " + salida.size() + " turnos";
    }
}
